package com.courierhub.dao;

import com.courierhub.models.Parcel;
import com.courierhub.utils.DatabaseConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * ParcelDAO - Data Access Object for Parcel CRUD operations
 */
public class ParcelDAO {
    private static final Logger logger = LoggerFactory.getLogger(ParcelDAO.class);
    
    /**
     * Create new parcel
     */
    public boolean createParcel(Parcel parcel) {
        String sql = "INSERT INTO parcels (tracking_number, sender_id, receiver_name, receiver_phone, receiver_email, " +
                     "origin_location, destination_location, weight_kg, description, cost, distance_km) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, parcel.getTrackingNumber());
            pstmt.setInt(2, parcel.getSenderId());
            pstmt.setString(3, parcel.getReceiverName());
            pstmt.setString(4, parcel.getReceiverPhone());
            pstmt.setString(5, parcel.getReceiverEmail());
            pstmt.setString(6, parcel.getOriginLocation());
            pstmt.setString(7, parcel.getDestinationLocation());
            pstmt.setDouble(8, parcel.getWeightKg());
            pstmt.setString(9, parcel.getDescription());
            pstmt.setDouble(10, parcel.getCost());
            pstmt.setInt(11, parcel.getDistanceKm());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error creating parcel: " + parcel.getTrackingNumber(), e);
            return false;
        }
    }
    
    /**
     * Get parcel by tracking number
     */
    public Parcel getParcelByTrackingNumber(String trackingNumber) {
        String sql = "SELECT * FROM parcels WHERE tracking_number = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, trackingNumber);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToParcel(rs);
            }
        } catch (SQLException e) {
            logger.error("Error getting parcel by tracking number: " + trackingNumber, e);
        }
        return null;
    }
    
    /**
     * Get parcel by ID
     */
    public Parcel getParcelById(int parcelId) {
        String sql = "SELECT * FROM parcels WHERE parcel_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, parcelId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToParcel(rs);
            }
        } catch (SQLException e) {
            logger.error("Error getting parcel by ID: " + parcelId, e);
        }
        return null;
    }
    
    /**
     * Get all parcels by sender
     */
    public List<Parcel> getParcelsBySender(int senderId) {
        List<Parcel> parcels = new ArrayList<>();
        String sql = "SELECT * FROM parcels WHERE sender_id = ? ORDER BY created_at DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, senderId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                parcels.add(mapResultSetToParcel(rs));
            }
        } catch (SQLException e) {
            logger.error("Error getting parcels by sender: " + senderId, e);
        }
        return parcels;
    }
    
    /**
     * Get all parcels
     */
    public List<Parcel> getAllParcels() {
        List<Parcel> parcels = new ArrayList<>();
        String sql = "SELECT * FROM parcels ORDER BY created_at DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                parcels.add(mapResultSetToParcel(rs));
            }
        } catch (SQLException e) {
            logger.error("Error getting all parcels", e);
        }
        return parcels;
    }
    
    /**
     * Update parcel
     */
    public boolean updateParcel(Parcel parcel) {
        String sql = "UPDATE parcels SET receiver_name = ?, receiver_phone = ?, receiver_email = ?, " +
                     "origin_location = ?, destination_location = ?, weight_kg = ?, description = ?, " +
                     "cost = ?, status = ?, distance_km = ? WHERE parcel_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, parcel.getReceiverName());
            pstmt.setString(2, parcel.getReceiverPhone());
            pstmt.setString(3, parcel.getReceiverEmail());
            pstmt.setString(4, parcel.getOriginLocation());
            pstmt.setString(5, parcel.getDestinationLocation());
            pstmt.setDouble(6, parcel.getWeightKg());
            pstmt.setString(7, parcel.getDescription());
            pstmt.setDouble(8, parcel.getCost());
            pstmt.setString(9, parcel.getStatus().name());
            pstmt.setInt(10, parcel.getDistanceKm());
            pstmt.setInt(11, parcel.getParcelId());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating parcel: " + parcel.getParcelId(), e);
            return false;
        }
    }
    
    /**
     * Update parcel status
     */
    public boolean updateParcelStatus(int parcelId, Parcel.Status status) {
        String sql = "UPDATE parcels SET status = ? WHERE parcel_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, status.name());
            pstmt.setInt(2, parcelId);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating parcel status: " + parcelId, e);
            return false;
        }
    }
    
    /**
     * Delete parcel
     */
    public boolean deleteParcel(int parcelId) {
        String sql = "DELETE FROM parcels WHERE parcel_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, parcelId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error deleting parcel: " + parcelId, e);
            return false;
        }
    }
    
    /**
     * Helper method to map ResultSet to Parcel object
     */
    private Parcel mapResultSetToParcel(ResultSet rs) throws SQLException {
        Parcel parcel = new Parcel();
        parcel.setParcelId(rs.getInt("parcel_id"));
        parcel.setTrackingNumber(rs.getString("tracking_number"));
        parcel.setSenderId(rs.getInt("sender_id"));
        parcel.setReceiverName(rs.getString("receiver_name"));
        parcel.setReceiverPhone(rs.getString("receiver_phone"));
        parcel.setReceiverEmail(rs.getString("receiver_email"));
        parcel.setOriginLocation(rs.getString("origin_location"));
        parcel.setDestinationLocation(rs.getString("destination_location"));
        parcel.setWeightKg(rs.getDouble("weight_kg"));
        parcel.setDescription(rs.getString("description"));
        parcel.setCost(rs.getDouble("cost"));
        parcel.setStatus(Parcel.Status.valueOf(rs.getString("status")));
        parcel.setDistanceKm(rs.getInt("distance_km"));
        return parcel;
    }
}
