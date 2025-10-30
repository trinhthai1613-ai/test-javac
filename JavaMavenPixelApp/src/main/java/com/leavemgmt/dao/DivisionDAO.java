package com.leavemgmt.dao;
import com.leavemgmt.model.*;
import com.leavemgmt.util.*;

import com.leavemgmt.model.Division;
import com.leavemgmt.util.DatabaseConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for Division operations
 */
public class DivisionDAO {
    private static final Logger logger = LoggerFactory.getLogger(DivisionDAO.class);
    
    /**
     * Get all active divisions
     */
    public List<Division> getAllActiveDivisions() {
        List<Division> divisions = new ArrayList<>();
        String sql = "SELECT * FROM Divisions WHERE IsActive = 1 ORDER BY DivisionName";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                divisions.add(extractDivision(rs));
            }
            
        } catch (SQLException e) {
            logger.error("Error getting all divisions", e);
        }
        
        return divisions;
    }
    
    /**
     * Find division by ID
     */
    public Division findById(Integer divisionID) {
        String sql = "SELECT * FROM Divisions WHERE DivisionID = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, divisionID);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extractDivision(rs);
                }
            }
            
        } catch (SQLException e) {
            logger.error("Error finding division by ID: " + divisionID, e);
        }
        
        return null;
    }
    
    private Division extractDivision(ResultSet rs) throws SQLException {
        Division division = new Division();
        division.setDivisionID(rs.getInt("DivisionID"));
        division.setDivisionCode(rs.getString("DivisionCode"));
        division.setDivisionName(rs.getString("DivisionName"));
        division.setDescription(rs.getString("Description"));
        division.setIsActive(rs.getBoolean("IsActive"));
        
        Timestamp createdAt = rs.getTimestamp("CreatedAt");
        if (createdAt != null) division.setCreatedAt(createdAt.toLocalDateTime());
        
        Timestamp updatedAt = rs.getTimestamp("UpdatedAt");
        if (updatedAt != null) division.setUpdatedAt(updatedAt.toLocalDateTime());
        
        return division;
    }
}
