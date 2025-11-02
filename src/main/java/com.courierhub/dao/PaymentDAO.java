package com.courierhub.dao;

import com.courierhub.models.Payment;
import com.courierhub.utils.DatabaseConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * PaymentDAO - Data Access Object for Payment CRUD operations
 */
public class PaymentDAO {
    private static final Logger logger = LoggerFactory.getLogger(PaymentDAO.class);
    
    /**
     * Create new payment
     */
    public boolean createPayment(Payment payment) {
        String sql = "INSERT INTO payments (parcel_id, amount, payment_method, phone_number, status) " +
                     "VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, payment.getParcelId());
            pstmt.setDouble(2, payment.getAmount());
            pstmt.setString(3, payment.getPaymentMethod().name());
            pstmt.setString(4, payment.getPhoneNumber());
            pstmt.setString(5, payment.getStatus().name());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error creating payment for parcel: " + payment.getParcelId(), e);
            return false;
        }
    }
    
    /**
     * Get payment by ID
     */
    public Payment getPaymentById(int paymentId) {
        String sql = "SELECT * FROM payments WHERE payment_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, paymentId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToPayment(rs);
            }
        } catch (SQLException e) {
            logger.error("Error getting payment by ID: " + paymentId, e);
        }
        return null;
    }
    
    /**
     * Get payment by parcel ID
     */
    public Payment getPaymentByParcelId(int parcelId) {
        String sql = "SELECT * FROM payments WHERE parcel_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, parcelId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToPayment(rs);
            }
        } catch (SQLException e) {
            logger.error("Error getting payment by parcel ID: " + parcelId, e);
        }
        return null;
    }
    
    /**
     * Get all payments
     */
    public List<Payment> getAllPayments() {
        List<Payment> payments = new ArrayList<>();
        String sql = "SELECT * FROM payments ORDER BY created_at DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                payments.add(mapResultSetToPayment(rs));
            }
        } catch (SQLException e) {
            logger.error("Error getting all payments", e);
        }
        return payments;
    }
    
    /**
     * Update payment status
     */
    public boolean updatePaymentStatus(int paymentId, Payment.PaymentStatus status) {
        String sql = "UPDATE payments SET status = ? WHERE payment_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, status.name());
            pstmt.setInt(2, paymentId);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating payment status: " + paymentId, e);
            return false;
        }
    }
    
    /**
     * Update payment with M-Pesa receipt
     */
    public boolean updatePaymentWithMpesaReceipt(int paymentId, String receipt, String transactionRef) {
        String sql = "UPDATE payments SET mpesa_receipt_number = ?, transaction_ref = ?, status = ? WHERE payment_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, receipt);
            pstmt.setString(2, transactionRef);
            pstmt.setString(3, Payment.PaymentStatus.COMPLETED.name());
            pstmt.setInt(4, paymentId);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating payment with M-Pesa receipt: " + paymentId, e);
            return false;
        }
    }
    
    /**
     * Delete payment
     */
    public boolean deletePayment(int paymentId) {
        String sql = "DELETE FROM payments WHERE payment_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, paymentId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error deleting payment: " + paymentId, e);
            return false;
        }
    }
    
    /**
     * Helper method to map ResultSet to Payment object
     */
    private Payment mapResultSetToPayment(ResultSet rs) throws SQLException {
        Payment payment = new Payment();
        payment.setPaymentId(rs.getInt("payment_id"));
        payment.setParcelId(rs.getInt("parcel_id"));
        payment.setAmount(rs.getDouble("amount"));
        payment.setPaymentMethod(Payment.PaymentMethod.valueOf(rs.getString("payment_method")));
        payment.setTransactionRef(rs.getString("transaction_ref"));
        payment.setPhoneNumber(rs.getString("phone_number"));
        payment.setStatus(Payment.PaymentStatus.valueOf(rs.getString("status")));
        payment.setMpesaReceiptNumber(rs.getString("mpesa_receipt_number"));
        return payment;
    }
}
