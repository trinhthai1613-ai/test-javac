package com.leavemgmt.dao;
import com.leavemgmt.model.*;
import com.leavemgmt.util.*;

import com.leavemgmt.model.LeaveReasonTemplate;
import com.leavemgmt.model.LeaveType;
import com.leavemgmt.util.DatabaseConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for LeaveType operations
 */
public class LeaveTypeDAO {
    private static final Logger logger = LoggerFactory.getLogger(LeaveTypeDAO.class);
    
    /**
     * Get all active leave types
     */
    public List<LeaveType> getAllActiveLeaveTypes() {
        List<LeaveType> leaveTypes = new ArrayList<>();
        String sql = "SELECT * FROM LeaveTypes WHERE IsActive = 1 ORDER BY LeaveTypeName";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                leaveTypes.add(extractLeaveType(rs));
            }
            
        } catch (SQLException e) {
            logger.error("Error getting all leave types", e);
        }
        
        return leaveTypes;
    }
    
    /**
     * Find leave type by ID
     */
    public LeaveType findById(Integer leaveTypeID) {
        String sql = "SELECT * FROM LeaveTypes WHERE LeaveTypeID = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, leaveTypeID);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extractLeaveType(rs);
                }
            }
            
        } catch (SQLException e) {
            logger.error("Error finding leave type by ID: " + leaveTypeID, e);
        }
        
        return null;
    }
    
    /**
     * Get reason templates for a leave type
     */
    public List<LeaveReasonTemplate> getReasonTemplates(Integer leaveTypeID) {
        List<LeaveReasonTemplate> templates = new ArrayList<>();
        String sql = "{CALL sp_GetLeaveReasonTemplates(?)}";
        
        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement cstmt = conn.prepareCall(sql)) {
            
            cstmt.setInt(1, leaveTypeID);
            
            try (ResultSet rs = cstmt.executeQuery()) {
                while (rs.next()) {
                    LeaveReasonTemplate template = new LeaveReasonTemplate();
                    template.setTemplateID(rs.getInt("TemplateID"));
                    template.setLeaveTypeID(rs.getInt("LeaveTypeID"));
                    template.setReasonText(rs.getString("ReasonText"));
                    template.setDescription(rs.getString("Description"));
                    template.setUsageCount(rs.getInt("UsageCount"));
                    template.setIsActive(rs.getBoolean("IsActive"));
                    templates.add(template);
                }
            }
            
        } catch (SQLException e) {
            logger.error("Error getting reason templates", e);
        }
        
        return templates;
    }
    
    private LeaveType extractLeaveType(ResultSet rs) throws SQLException {
        LeaveType leaveType = new LeaveType();
        leaveType.setLeaveTypeID(rs.getInt("LeaveTypeID"));
        leaveType.setLeaveTypeCode(rs.getString("LeaveTypeCode"));
        leaveType.setLeaveTypeName(rs.getString("LeaveTypeName"));
        leaveType.setDescription(rs.getString("Description"));
        leaveType.setDefaultDaysPerYear(rs.getInt("DefaultDaysPerYear"));
        leaveType.setRequiresApproval(rs.getBoolean("RequiresApproval"));
        leaveType.setIsPaid(rs.getBoolean("IsPaid"));
        leaveType.setAllowCustomReason(rs.getBoolean("AllowCustomReason"));
        leaveType.setIsActive(rs.getBoolean("IsActive"));
        
        Timestamp createdAt = rs.getTimestamp("CreatedAt");
        if (createdAt != null) leaveType.setCreatedAt(createdAt.toLocalDateTime());
        
        return leaveType;
    }
}
