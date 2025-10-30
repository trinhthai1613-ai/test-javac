package com.leavemgmt.dao;
import com.leavemgmt.util.*;

import com.leavemgmt.model.*;
import com.leavemgmt.util.DatabaseConnection;
import com.leavemgmt.util.DateUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for LeaveRequest operations
 */
public class LeaveRequestDAO {
    private static final Logger logger = LoggerFactory.getLogger(LeaveRequestDAO.class);
    
    /**
     * Create a new leave request using stored procedure
     */
    public Integer createLeaveRequest(LeaveRequest request) {
        String sql = "{CALL sp_CreateLeaveRequest(?, ?, ?, ?, ?, ?, ?)}";
        
        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement cstmt = conn.prepareCall(sql)) {
            
            cstmt.setInt(1, request.getEmployeeID());
            cstmt.setInt(2, request.getLeaveTypeID());
            cstmt.setDate(3, Date.valueOf(request.getStartDate()));
            cstmt.setDate(4, Date.valueOf(request.getEndDate()));
            
            // Handle reason template or custom reason
            if (request.getReasonTemplateID() != null) {
                cstmt.setInt(5, request.getReasonTemplateID());
            } else {
                cstmt.setNull(5, Types.INTEGER);
            }
            
            if (request.getCustomReason() != null && !request.getCustomReason().trim().isEmpty()) {
                cstmt.setString(6, request.getCustomReason());
            } else {
                cstmt.setNull(6, Types.NVARCHAR);
            }
            
            // Output parameter for RequestID
            cstmt.registerOutParameter(7, Types.INTEGER);
            
            cstmt.execute();
            
            Integer requestID = cstmt.getInt(7);
            logger.info("Leave request created successfully: RequestID = {}", requestID);
            return requestID;
            
        } catch (SQLException e) {
            logger.error("Error creating leave request", e);
        }
        
        return null;
    }
    
    /**
     * Process leave request (approve/reject) using stored procedure
     */
    public boolean processLeaveRequest(Integer requestID, Integer processedBy, 
                                     String action, String processedNote) {
        String sql = "{CALL sp_ProcessLeaveRequest(?, ?, ?, ?)}";
        
        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement cstmt = conn.prepareCall(sql)) {
            
            cstmt.setInt(1, requestID);
            cstmt.setInt(2, processedBy);
            cstmt.setString(3, action); // 'APPROVE' or 'REJECT'
            
            if (processedNote != null && !processedNote.trim().isEmpty()) {
                cstmt.setString(4, processedNote);
            } else {
                cstmt.setNull(4, Types.NVARCHAR);
            }
            
            cstmt.execute();
            
            logger.info("Leave request processed: RequestID = {}, Action = {}", requestID, action);
            return true;
            
        } catch (SQLException e) {
            logger.error("Error processing leave request", e);
        }
        
        return false;
    }
    
    /**
     * Get leave requests with filters
     */
    public List<LeaveRequest> getLeaveRequests(Integer employeeID, String status, 
                                               LocalDate startDate, LocalDate endDate) {
        List<LeaveRequest> requests = new ArrayList<>();
        
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT lr.*, ");
        sql.append("e.FullName as EmployeeName, e.EmployeeCode, ");
        sql.append("lt.LeaveTypeName, lt.LeaveTypeCode, ");
        sql.append("p.FullName as ProcessorName ");
        sql.append("FROM LeaveRequests lr ");
        sql.append("INNER JOIN Employees e ON lr.EmployeeID = e.EmployeeID ");
        sql.append("INNER JOIN LeaveTypes lt ON lr.LeaveTypeID = lt.LeaveTypeID ");
        sql.append("LEFT JOIN Employees p ON lr.ProcessedBy = p.EmployeeID ");
        sql.append("WHERE 1=1 ");
        
        if (employeeID != null) {
            sql.append("AND lr.EmployeeID = ? ");
        }
        
        if (status != null && !status.isEmpty()) {
            sql.append("AND lr.Status = ? ");
        }
        
        if (startDate != null) {
            sql.append("AND lr.StartDate >= ? ");
        }
        
        if (endDate != null) {
            sql.append("AND lr.EndDate <= ? ");
        }
        
        sql.append("ORDER BY lr.CreatedAt DESC");
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
            
            int paramIndex = 1;
            
            if (employeeID != null) {
                pstmt.setInt(paramIndex++, employeeID);
            }
            
            if (status != null && !status.isEmpty()) {
                pstmt.setString(paramIndex++, status);
            }
            
            if (startDate != null) {
                pstmt.setDate(paramIndex++, Date.valueOf(startDate));
            }
            
            if (endDate != null) {
                pstmt.setDate(paramIndex++, Date.valueOf(endDate));
            }
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    LeaveRequest request = extractLeaveRequest(rs);
                    requests.add(request);
                }
            }
            
        } catch (SQLException e) {
            logger.error("Error getting leave requests", e);
        }
        
        return requests;
    }
    
    /**
     * Get leave requests for employee and subordinates
     */
    public List<LeaveRequest> getRequestsForTeam(Integer managerID, String status) {
        List<LeaveRequest> requests = new ArrayList<>();
        
        String sql = "SELECT lr.*, " +
                    "e.FullName as EmployeeName, e.EmployeeCode, e.ManagerID, " +
                    "lt.LeaveTypeName, lt.LeaveTypeCode, " +
                    "p.FullName as ProcessorName " +
                    "FROM LeaveRequests lr " +
                    "INNER JOIN Employees e ON lr.EmployeeID = e.EmployeeID " +
                    "INNER JOIN LeaveTypes lt ON lr.LeaveTypeID = lt.LeaveTypeID " +
                    "LEFT JOIN Employees p ON lr.ProcessedBy = p.EmployeeID " +
                    "WHERE (e.EmployeeID = ? OR e.ManagerID = ?) ";
        
        if (status != null && !status.isEmpty()) {
            sql += "AND lr.Status = ? ";
        }
        
        sql += "ORDER BY lr.CreatedAt DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, managerID);
            pstmt.setInt(2, managerID);
            
            if (status != null && !status.isEmpty()) {
                pstmt.setString(3, status);
            }
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    LeaveRequest request = extractLeaveRequest(rs);
                    requests.add(request);
                }
            }
            
        } catch (SQLException e) {
            logger.error("Error getting team requests", e);
        }
        
        return requests;
    }
    
    /**
     * Get leave request by ID
     */
    public LeaveRequest findById(Integer requestID) {
        String sql = "SELECT lr.*, " +
                    "e.FullName as EmployeeName, e.EmployeeCode, " +
                    "lt.LeaveTypeName, lt.LeaveTypeCode, lt.AllowCustomReason, " +
                    "p.FullName as ProcessorName, " +
                    "lrt.ReasonText as TemplateReason " +
                    "FROM LeaveRequests lr " +
                    "INNER JOIN Employees e ON lr.EmployeeID = e.EmployeeID " +
                    "INNER JOIN LeaveTypes lt ON lr.LeaveTypeID = lt.LeaveTypeID " +
                    "LEFT JOIN Employees p ON lr.ProcessedBy = p.EmployeeID " +
                    "LEFT JOIN LeaveReasonTemplates lrt ON lr.ReasonTemplateID = lrt.TemplateID " +
                    "WHERE lr.RequestID = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, requestID);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extractLeaveRequest(rs);
                }
            }
            
        } catch (SQLException e) {
            logger.error("Error finding leave request by ID: " + requestID, e);
        }
        
        return null;
    }
    
    /**
     * Get division agenda for a date range
     */
    public List<AgendaItem> getDivisionAgenda(Integer divisionID, 
                                              LocalDate startDate, LocalDate endDate) {
        List<AgendaItem> agenda = new ArrayList<>();
        
        String sql = "{CALL sp_GetDivisionAgenda(?, ?, ?)}";
        
        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement cstmt = conn.prepareCall(sql)) {
            
            cstmt.setInt(1, divisionID);
            cstmt.setDate(2, Date.valueOf(startDate));
            cstmt.setDate(3, Date.valueOf(endDate));
            
            try (ResultSet rs = cstmt.executeQuery()) {
                while (rs.next()) {
                    AgendaItem item = new AgendaItem();
                    item.setEmployeeID(rs.getInt("EmployeeID"));
                    item.setEmployeeName(rs.getString("EmployeeName"));
                    item.setEmployeeCode(rs.getString("EmployeeCode"));
                    
                    Date dateValue = rs.getDate("Date");
                    if (dateValue != null) {
                        item.setDate(dateValue.toLocalDate());
                    }
                    
                    item.setOnLeave(rs.getBoolean("IsOnLeave"));
                    item.setLeaveTypeName(rs.getString("LeaveTypeName"));
                    
                    Integer reqID = rs.getInt("RequestID");
                    if (!rs.wasNull()) {
                        item.setRequestID(reqID);
                    }
                    
                    item.setReason(rs.getString("Reason"));
                    
                    agenda.add(item);
                }
            }
            
        } catch (SQLException e) {
            logger.error("Error getting division agenda", e);
        }
        
        return agenda;
    }
    
    /**
     * Cancel leave request
     */
    public boolean cancelRequest(Integer requestID, Integer employeeID) {
        String sql = "UPDATE LeaveRequests SET Status = 'Cancelled', UpdatedAt = GETDATE() " +
                    "WHERE RequestID = ? AND EmployeeID = ? AND Status = 'InProgress'";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, requestID);
            pstmt.setInt(2, employeeID);
            
            int affected = pstmt.executeUpdate();
            
            if (affected > 0) {
                // Log status change
                logStatusChange(conn, requestID, "InProgress", "Cancelled", employeeID);
                logger.info("Leave request cancelled: RequestID = {}", requestID);
                return true;
            }
            
        } catch (SQLException e) {
            logger.error("Error cancelling leave request", e);
        }
        
        return false;
    }
    
    // Private helper methods
    
    private LeaveRequest extractLeaveRequest(ResultSet rs) throws SQLException {
        LeaveRequest request = new LeaveRequest();
        
        request.setRequestID(rs.getInt("RequestID"));
        request.setRequestCode(rs.getString("RequestCode"));
        request.setEmployeeID(rs.getInt("EmployeeID"));
        request.setLeaveTypeID(rs.getInt("LeaveTypeID"));
        
        Date startDate = rs.getDate("StartDate");
        if (startDate != null) request.setStartDate(startDate.toLocalDate());
        
        Date endDate = rs.getDate("EndDate");
        if (endDate != null) request.setEndDate(endDate.toLocalDate());
        
        request.setTotalDays(rs.getBigDecimal("TotalDays"));
        
        int templateID = rs.getInt("ReasonTemplateID");
        if (!rs.wasNull()) request.setReasonTemplateID(templateID);
        
        request.setCustomReason(rs.getString("CustomReason"));
        request.setReason(rs.getString("Reason"));
        request.setStatus(rs.getString("Status"));
        
        int processedBy = rs.getInt("ProcessedBy");
        if (!rs.wasNull()) request.setProcessedBy(processedBy);
        
        Timestamp processedDate = rs.getTimestamp("ProcessedDate");
        if (processedDate != null) request.setProcessedDate(processedDate.toLocalDateTime());
        
        request.setProcessedNote(rs.getString("ProcessedNote"));
        request.setAttachmentPath(rs.getString("AttachmentPath"));
        
        Timestamp createdAt = rs.getTimestamp("CreatedAt");
        if (createdAt != null) request.setCreatedAt(createdAt.toLocalDateTime());
        
        Timestamp updatedAt = rs.getTimestamp("UpdatedAt");
        if (updatedAt != null) request.setUpdatedAt(updatedAt.toLocalDateTime());
        
        // Related objects
        Employee employee = new Employee();
        employee.setEmployeeID(request.getEmployeeID());
        employee.setFullName(rs.getString("EmployeeName"));
        employee.setEmployeeCode(rs.getString("EmployeeCode"));
        request.setEmployee(employee);
        
        LeaveType leaveType = new LeaveType();
        leaveType.setLeaveTypeID(request.getLeaveTypeID());
        leaveType.setLeaveTypeName(rs.getString("LeaveTypeName"));
        leaveType.setLeaveTypeCode(rs.getString("LeaveTypeCode"));
        request.setLeaveType(leaveType);
        
        String processorName = rs.getString("ProcessorName");
        if (processorName != null && request.getProcessedBy() != null) {
            Employee processor = new Employee();
            processor.setEmployeeID(request.getProcessedBy());
            processor.setFullName(processorName);
            request.setProcessor(processor);
        }
        
        return request;
    }
    
    private void logStatusChange(Connection conn, Integer requestID, 
                                 String fromStatus, String toStatus, Integer changedBy) {
        String sql = "INSERT INTO RequestStatusHistory (RequestID, FromStatus, ToStatus, ChangedBy) " +
                    "VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, requestID);
            pstmt.setString(2, fromStatus);
            pstmt.setString(3, toStatus);
            pstmt.setInt(4, changedBy);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error logging status change", e);
        }
    }
}
