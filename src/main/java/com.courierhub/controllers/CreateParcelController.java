package com.courierhub.controllers;

import com.courierhub.models.Parcel;
import com.courierhub.services.ParcelService;
import com.courierhub.services.PaymentService;
import com.courierhub.utils.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextField;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * CreateParcelController - Handles creation of new parcels/shipments
 */
public class CreateParcelController {
    private static final Logger logger = LoggerFactory.getLogger(CreateParcelController.class);
    private final ParcelService parcelService = new ParcelService();
    private final PaymentService paymentService = new PaymentService();
    
    @FXML
    private TextField receiverNameField;
    @FXML
    private TextField receiverPhoneField;
    @FXML
    private TextField receiverEmailField;
    @FXML
    private TextField originField;
    @FXML
    private TextField destinationField;
    @FXML
    private Spinner<Double> weightSpinner;
    @FXML
    private Spinner<Integer> distanceSpinner;
    @FXML
    private TextField descriptionField;
    
    @FXML
    public void initialize() {
        // Initialize weight spinner (0.5 to 100 kg)
        SpinnerValueFactory<Double> weightFactory = new SpinnerValueFactory.DoubleSpinnerValueFactory(
                0.5, 100.0, 1.0, 0.5);
        weightSpinner.setValueFactory(weightFactory);
        
        // Initialize distance spinner (1 to 500 km)
        SpinnerValueFactory<Integer> distanceFactory = new SpinnerValueFactory.IntegerSpinnerValueFactory(
                1, 500, 10, 1);
        distanceSpinner.setValueFactory(distanceFactory);
    }
    
    /**
     * Handle parcel creation
     */
    @FXML
    private void handleCreateParcel() {
        // Get input values
        String receiverName = receiverNameField.getText().trim();
        String receiverPhone = receiverPhoneField.getText().trim();
        String receiverEmail = receiverEmailField.getText().trim();
        String origin = originField.getText().trim();
        String destination = destinationField.getText().trim();
        Double weight = weightSpinner.getValue();
        Integer distance = distanceSpinner.getValue();
        String description = descriptionField.getText().trim();
        
        // Validation
        if (receiverName.isEmpty() || receiverPhone.isEmpty() || origin.isEmpty() || destination.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", "Please fill all required fields");
            return;
        }
        
        // Create parcel
        Parcel parcel = parcelService.createShipment(
                SessionManager.getInstance().getCurrentUser().getUserId(),
                receiverName, receiverPhone, receiverEmail,
                origin, destination, weight, description, distance
        );
        
        if (parcel != null) {
            double cost = parcelService.calculateParcelCost(weight, distance);
            showAlert(Alert.AlertType.INFORMATION, "Success", 
                     "Parcel created successfully!\n\n" +
                     "Tracking Number: " + parcel.getTrackingNumber() + "\n" +
                     "Cost: KES " + String.format("%.2f", cost));
            
            logger.info("Parcel created: " + parcel.getTrackingNumber());
            
            // Offer to proceed to payment
            handleProceedToPayment(parcel);
            
            // Clear form
            clearForm();
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to create parcel");
        }
    }
    
    /**
     * Proceed to payment
     */
    private void handleProceedToPayment(Parcel parcel) {
        // Create payment record
        paymentService.createPayment(parcel.getParcelId(), parcel.getCost(), 
                                     SessionManager.getInstance().getCurrentUser().getPhoneNumber());
        logger.info("Payment record created for parcel: " + parcel.getParcelId());
    }
    
    /**
     * Clear form fields
     */
    private void clearForm() {
        receiverNameField.clear();
        receiverPhoneField.clear();
        receiverEmailField.clear();
        originField.clear();
        destinationField.clear();
        descriptionField.clear();
        weightSpinner.getValueFactory().setValue(1.0);
        distanceSpinner.getValueFactory().setValue(10);
    }
    
    /**
     * Show alert dialog
     */
    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
