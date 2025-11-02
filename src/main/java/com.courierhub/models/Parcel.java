package com.courierhub.models;

import java.time.LocalDateTime;

/**
 * Parcel model class representing a shipment in the system
 */
public class Parcel {
    public enum Status {
        PENDING("Pending"),
        IN_TRANSIT("In Transit"),
        DELIVERED("Delivered"),
        CANCELLED("Cancelled");
        
        private final String displayName;
        Status(String displayName) { this.displayName = displayName; }
        public String getDisplayName() { return displayName; }
    }
    
    private int parcelId;
    private String trackingNumber;
    private int senderId;
    private String receiverName;
    private String receiverPhone;
    private String receiverEmail;
    private String originLocation;
    private String destinationLocation;
    private double weightKg;
    private String description;
    private double cost;
    private Status status;
    private int distanceKm;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Constructors
    public Parcel() {}
    
    public Parcel(String trackingNumber, int senderId, String receiverName, 
                  String receiverPhone, String originLocation, String destinationLocation, double weightKg) {
        this.trackingNumber = trackingNumber;
        this.senderId = senderId;
        this.receiverName = receiverName;
        this.receiverPhone = receiverPhone;
        this.originLocation = originLocation;
        this.destinationLocation = destinationLocation;
        this.weightKg = weightKg;
        this.status = Status.PENDING;
    }
    
    // Getters and Setters
    public int getParcelId() { return parcelId; }
    public void setParcelId(int parcelId) { this.parcelId = parcelId; }
    
    public String getTrackingNumber() { return trackingNumber; }
    public void setTrackingNumber(String trackingNumber) { this.trackingNumber = trackingNumber; }
    
    public int getSenderId() { return senderId; }
    public void setSenderId(int senderId) { this.senderId = senderId; }
    
    public String getReceiverName() { return receiverName; }
    public void setReceiverName(String receiverName) { this.receiverName = receiverName; }
    
    public String getReceiverPhone() { return receiverPhone; }
    public void setReceiverPhone(String receiverPhone) { this.receiverPhone = receiverPhone; }
    
    public String getReceiverEmail() { return receiverEmail; }
    public void setReceiverEmail(String receiverEmail) { this.receiverEmail = receiverEmail; }
    
    public String getOriginLocation() { return originLocation; }
    public void setOriginLocation(String originLocation) { this.originLocation = originLocation; }
    
    public String getDestinationLocation() { return destinationLocation; }
    public void setDestinationLocation(String destinationLocation) { this.destinationLocation = destinationLocation; }
    
    public double getWeightKg() { return weightKg; }
    public void setWeightKg(double weightKg) { this.weightKg = weightKg; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public double getCost() { return cost; }
    public void setCost(double cost) { this.cost = cost; }
    
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    
    public int getDistanceKm() { return distanceKm; }
    public void setDistanceKm(int distanceKm) { this.distanceKm = distanceKm; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    
    @Override
    public String toString() {
        return "Parcel{" +
                "parcelId=" + parcelId +
                ", trackingNumber='" + trackingNumber + '\'' +
                ", receiverName='" + receiverName + '\'' +
                ", status=" + status +
                ", cost=" + cost +
                '}';
    }
}
