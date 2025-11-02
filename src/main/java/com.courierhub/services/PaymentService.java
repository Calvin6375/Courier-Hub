package com.courierhub.services;

import com.courierhub.dao.PaymentDAO;
import com.courierhub.models.Payment;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import okhttp3.*;
import java.io.IOException;
import java.util.Base64;

/**
 * PaymentService - Business logic for payment processing
 * Integrates with Safaricom M-Pesa Daraja API
 */
public class PaymentService {
    private static final Logger logger = LoggerFactory.getLogger(PaymentService.class);
    private final PaymentDAO paymentDAO;
    private final OkHttpClient httpClient;
    
    // M-Pesa Daraja API Configuration (Sandbox)
    private static final String CONSUMER_KEY = "YOUR_CONSUMER_KEY";
    private static final String CONSUMER_SECRET = "YOUR_CONSUMER_SECRET";
    private static final String BUSINESS_SHORT_CODE = "174379";
    private static final String PASSKEY = "bfb279f9aa9bdbcf158e97dd1a503b6e78bc6ef86d2e7a0d3c82f5c9"; // Demo passkey
    private static final String AUTH_URL = "https://sandbox.safaricom.co.ke/oauth/v1/generate";
    private static final String STK_PUSH_URL = "https://sandbox.safaricom.co.ke/mpesa/stkpush/v1/processrequest";
    private static final String QUERY_URL = "https://sandbox.safaricom.co.ke/mpesa/stkpushquery/v1/query";
    private static final String CALLBACK_URL = "https://your-domain.com/api/mpesa/callback";
    
    public PaymentService() {
        this.paymentDAO = new PaymentDAO();
        this.httpClient = new OkHttpClient();
    }
    
    /**
     * Generate M-Pesa access token
     */
    private String generateAccessToken() throws IOException {
        String auth = CONSUMER_KEY + ":" + CONSUMER_SECRET;
        String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());
        
        Request request = new Request.Builder()
                .url(AUTH_URL + "?grant_type=client_credentials")
                .header("Authorization", "Basic " + encodedAuth)
                .get()
                .build();
        
        try (Response response = httpClient.newCall(request).execute()) {
            if (response.isSuccessful() && response.body() != null) {
                JsonObject json = JsonParser.parseString(response.body().string()).getAsJsonObject();
                return json.get("access_token").getAsString();
            }
        }
        throw new IOException("Failed to generate access token");
    }
    
    /**
     * Initiate STK Push for M-Pesa payment
     */
    public boolean initiateStkPush(int paymentId, String phoneNumber, double amount) {
        try {
            Payment payment = paymentDAO.getPaymentById(paymentId);
            if (payment == null) {
                logger.error("Payment not found: " + paymentId);
                return false;
            }
            
            // Generate access token
            String accessToken = generateAccessToken();
            
            // Prepare timestamp
            String timestamp = String.valueOf(System.currentTimeMillis());
            
            // Generate password
            String passwordString = BUSINESS_SHORT_CODE + PASSKEY + timestamp;
            String password = Base64.getEncoder().encodeToString(passwordString.getBytes());
            
            // Prepare request body
            JsonObject body = new JsonObject();
            body.addProperty("BusinessShortCode", BUSINESS_SHORT_CODE);
            body.addProperty("Password", password);
            body.addProperty("Timestamp", timestamp);
            body.addProperty("TransactionType", "CustomerPayBillOnline");
            body.addProperty("Amount", (long) amount);
            body.addProperty("PartyA", "254" + phoneNumber.substring(1)); // Convert to international format
            body.addProperty("PartyB", BUSINESS_SHORT_CODE);
            body.addProperty("PhoneNumber", "254" + phoneNumber.substring(1));
            body.addProperty("CallBackURL", CALLBACK_URL);
            body.addProperty("AccountReference", "Parcel_" + payment.getParcelId());
            body.addProperty("TransactionDesc", "Courier Hub Payment");
            
            // Make request
            RequestBody requestBody = RequestBody.create(body.toString(), MediaType.parse("application/json"));
            Request request = new Request.Builder()
                    .url(STK_PUSH_URL)
                    .header("Authorization", "Bearer " + accessToken)
                    .post(requestBody)
                    .build();
            
            try (Response response = httpClient.newCall(request).execute()) {
                if (response.isSuccessful() && response.body() != null) {
                    JsonObject responseJson = JsonParser.parseString(response.body().string()).getAsJsonObject();
                    String requestId = responseJson.get("RequestId").getAsString();
                    
                    // Store transaction reference
                    payment.setTransactionRef(requestId);
                    paymentDAO.updatePaymentStatus(paymentId, Payment.PaymentStatus.PENDING);
                    
                    logger.info("STK Push initiated: " + requestId);
                    return true;
                }
            }
        } catch (Exception e) {
            logger.error("Error initiating STK Push", e);
        }
        return false;
    }
    
    /**
     * Process M-Pesa callback (mock implementation for testing)
     */
    public boolean processMpesaCallback(String callbackData) {
        try {
            JsonObject json = JsonParser.parseString(callbackData).getAsJsonObject();
            
            // Extract payment details
            String resultCode = json.get("Result").getAsJsonObject().get("ResultCode").getAsString();
            JsonObject metadata = json.get("Result").getAsJsonObject().get("ResultParameters").getAsJsonObject();
            
            if ("0".equals(resultCode)) {
                // Payment successful
                String mpesaReceiptNumber = extractMetadata(metadata, "MpesaReceiptNumber");
                String phoneNumber = extractMetadata(metadata, "PhoneNumber");
                
                // Update payment
                // In real scenario, extract paymentId from metadata
                logger.info("M-Pesa callback processed - Receipt: " + mpesaReceiptNumber);
                return true;
            } else {
                logger.warn("M-Pesa payment failed - Code: " + resultCode);
                return false;
            }
        } catch (Exception e) {
            logger.error("Error processing M-Pesa callback", e);
            return false;
        }
    }
    
    /**
     * Helper method to extract metadata
     */
    private String extractMetadata(JsonObject metadata, String key) {
        if (metadata.has(key)) {
            return metadata.get(key).getAsString();
        }
        return null;
    }
    
    /**
     * Create payment record
     */
    public Payment createPayment(int parcelId, double amount, String phoneNumber) {
        try {
            Payment payment = new Payment(parcelId, amount, phoneNumber);
            if (paymentDAO.createPayment(payment)) {
                logger.info("Payment created: " + parcelId);
                return payment;
            }
        } catch (Exception e) {
            logger.error("Error creating payment", e);
        }
        return null;
    }
    
    /**
     * Get payment by ID
     */
    public Payment getPaymentById(int paymentId) {
        return paymentDAO.getPaymentById(paymentId);
    }
    
    /**
     * Get payment by parcel ID
     */
    public Payment getPaymentByParcelId(int parcelId) {
        return paymentDAO.getPaymentByParcelId(parcelId);
    }
}
