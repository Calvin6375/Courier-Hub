package com.courierhub.services;

import com.courierhub.dao.ParcelDAO;
import com.courierhub.models.Parcel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.List;
import java.util.UUID;

/**
 * ParcelService - Business logic for parcel/shipment management
 */
public class ParcelService {
    private static final Logger logger = LoggerFactory.getLogger(ParcelService.class);
    private final ParcelDAO parcelDAO;
    
    // Cost per km and per kg
    private static final double COST_PER_KM = 25.0; // KES
    private static final double COST_PER_KG = 50.0; // KES
    private static final double BASE_COST = 100.0;  // KES
    
    public ParcelService() {
        this.parcelDAO = new ParcelDAO();
    }
    
    /**
     * Generate unique tracking number
     */
    private String generateTrackingNumber() {
        return "TRK" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
    }
    
    /**
     * Calculate parcel cost based on weight and distance
     */
    public double calculateParcelCost(double weightKg, int distanceKm) {
        double weightCost = weightKg * COST_PER_KG;
        double distanceCost = distanceKm * COST_PER_KM;
        return BASE_COST + weightCost + distanceCost;
    }
    
    /**
     * Create new shipment
     */
    public Parcel createShipment(int senderId, String receiverName, String receiverPhone, 
                                 String receiverEmail, String originLocation, String destinationLocation,
                                 double weightKg, String description, int distanceKm) {
        try {
            // Generate tracking number
            String trackingNumber = generateTrackingNumber();
            
            // Calculate cost
            double cost = calculateParcelCost(weightKg, distanceKm);
            
            // Create parcel
            Parcel parcel = new Parcel(trackingNumber, senderId, receiverName, receiverPhone,
                                      originLocation, destinationLocation, weightKg);
            parcel.setReceiverEmail(receiverEmail);
            parcel.setDescription(description);
            parcel.setCost(cost);
            parcel.setDistanceKm(distanceKm);
            
            // Save to database
            if (parcelDAO.createParcel(parcel)) {
                logger.info("Shipment created successfully: " + trackingNumber);
                return parcel;
            }
        } catch (Exception e) {
            logger.error("Error creating shipment", e);
        }
        return null;
    }
    
    /**
     * Get shipment by tracking number
     */
    public Parcel getShipmentByTrackingNumber(String trackingNumber) {
        return parcelDAO.getParcelByTrackingNumber(trackingNumber);
    }
    
    /**
     * Get shipment by ID
     */
    public Parcel getShipmentById(int parcelId) {
        return parcelDAO.getParcelById(parcelId);
    }
    
    /**
     * Get all shipments by sender
     */
    public List<Parcel> getUserShipments(int senderId) {
        return parcelDAO.getParcelsBySender(senderId);
    }
    
    /**
     * Get all shipments (admin)
     */
    public List<Parcel> getAllShipments() {
        return parcelDAO.getAllParcels();
    }
    
    /**
     * Update shipment status
     */
    public boolean updateShipmentStatus(int parcelId, Parcel.Status status) {
        try {
            boolean result = parcelDAO.updateParcelStatus(parcelId, status);
            if (result) {
                logger.info("Shipment status updated: " + parcelId + " -> " + status);
            }
            return result;
        } catch (Exception e) {
            logger.error("Error updating shipment status", e);
            return false;
        }
    }
    
    /**
     * Cancel shipment
     */
    public boolean cancelShipment(int parcelId) {
        try {
            Parcel parcel = parcelDAO.getParcelById(parcelId);
            if (parcel != null && parcel.getStatus() == Parcel.Status.PENDING) {
                return updateShipmentStatus(parcelId, Parcel.Status.CANCELLED);
            }
            logger.warn("Cannot cancel shipment: " + parcelId);
            return false;
        } catch (Exception e) {
            logger.error("Error cancelling shipment", e);
            return false;
        }
    }
}
