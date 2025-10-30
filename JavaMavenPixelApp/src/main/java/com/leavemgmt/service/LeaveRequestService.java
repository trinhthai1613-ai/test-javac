package com.leavemgmt.service;
import com.leavemgmt.dao.*;
import com.leavemgmt.util.*;

import com.leavemgmt.dao.LeaveRequestDAO;
import com.leavemgmt.dao.LeaveTypeDAO;
import com.leavemgmt.model.*;
import com.leavemgmt.util.DateUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Service layer for leave request operations
 */
public class LeaveRequestService {
    private static final Logger logger = LoggerFactory.getLogger(LeaveRequestService.class);
    
    private final LeaveRequestDAO leaveRequestDAO;
    private final LeaveTypeDAO leaveTypeDAO;
    
    public LeaveRequestService() {
        this.leaveRequestDAO = new LeaveRequestDAO();
        this.leaveTypeDAO = new LeaveTypeDAO();
    }
    
    /**
     * Create a new leave request
     */
    public Integer createLeaveRequest(Integer employeeID, Integer leaveTypeID,
                                     LocalDate startDate, LocalDate endDate,
                                     Integer reasonTemplateID, String customReason) {
        // Validate dates
        if (startDate.isAfter(endDate)) {
            logger.warn("Invalid date range: start date after end date");
            return null;
        }
        
        // Calculate working days
        BigDecimal totalDays = DateUtil.calculateWorkingDays(startDate, endDate);
        
        // Create request object
        LeaveRequest request = new LeaveRequest();
        request.setEmployeeID(employeeID);
        request.setLeaveTypeID(leaveTypeID);
        request.setStartDate(startDate);
        request.setEndDate(endDate);
        request.setTotalDays(totalDays);
        request.setReasonTemplateID(reasonTemplateID);
        request.setCustomReason(customReason);
        
        // Validate: Must have either template or custom reason
        if (reasonTemplateID == null && (customReason == null || customReason.trim().isEmpty())) {
            logger.warn("Leave request must have either template or custom reason");
            return null;
        }
        
        // Check if leave type allows custom reason
        LeaveType leaveType = leaveTypeDAO.findById(leaveTypeID);
        if (leaveType != null && !leaveType.getAllowCustomReason() && 
            reasonTemplateID == null) {
            logger.warn("This leave type does not allow custom reasons");
            return null;
        }
        
        Integer requestID = leaveRequestDAO.createLeaveRequest(request);
        
        if (requestID != null) {
            logger.info("Leave request created successfully: RequestID = {}", requestID);
        }
        
        return requestID;
    }
    
    /**
     * Process (approve/reject) a leave request
     */
    public boolean processLeaveRequest(Integer requestID, Integer processedBy,
                                      String action, String processedNote) {
        // Validate action
        if (!"APPROVE".equals(action) && !"REJECT".equals(action)) {
            logger.warn("Invalid action: {}", action);
            return false;
        }
        
        boolean success = leaveRequestDAO.processLeaveRequest(
            requestID, processedBy, action, processedNote
        );
        
        if (success) {
            logger.info("Leave request {} by user {}", action, processedBy);
        }
        
        return success;
    }
    
    /**
     * Get leave requests for an employee
     */
    public List<LeaveRequest> getMyLeaveRequests(Integer employeeID, String status) {
        return leaveRequestDAO.getLeaveRequests(employeeID, status, null, null);
    }
    
    /**
     * Get leave requests for employee and subordinates (for managers)
     */
    public List<LeaveRequest> getTeamLeaveRequests(Integer managerID, String status) {
        return leaveRequestDAO.getRequestsForTeam(managerID, status);
    }
    
    /**
     * Get pending leave requests for approval
     */
    public List<LeaveRequest> getPendingRequests(Integer managerID) {
        return getTeamLeaveRequests(managerID, LeaveRequest.STATUS_IN_PROGRESS);
    }
    
    /**
     * Get leave request details
     */
    public LeaveRequest getLeaveRequestDetails(Integer requestID) {
        return leaveRequestDAO.findById(requestID);
    }
    
    /**
     * Cancel a leave request
     */
    public boolean cancelLeaveRequest(Integer requestID, Integer employeeID) {
        return leaveRequestDAO.cancelRequest(requestID, employeeID);
    }
    
    /**
     * Get division agenda
     */
    public List<AgendaItem> getDivisionAgenda(Integer divisionID, 
                                             LocalDate startDate, LocalDate endDate) {
        return leaveRequestDAO.getDivisionAgenda(divisionID, startDate, endDate);
    }
    
    /**
     * Get all leave types
     */
    public List<LeaveType> getAllLeaveTypes() {
        return leaveTypeDAO.getAllActiveLeaveTypes();
    }
    
    /**
     * Get reason templates for a leave type
     */
    public List<LeaveReasonTemplate> getReasonTemplates(Integer leaveTypeID) {
        return leaveTypeDAO.getReasonTemplates(leaveTypeID);
    }
    
    /**
     * Validate if user can process a leave request
     */
    public boolean canProcessRequest(Employee processor, LeaveRequest request) {
        if (processor == null || request == null) {
            return false;
        }
        
        // User cannot process their own request
        if (processor.getEmployeeID().equals(request.getEmployeeID())) {
            return false;
        }
        
        // Request must be in InProgress status
        if (!request.isPending()) {
            return false;
        }
        
        // Check if processor is the manager of the requester
        // Or has appropriate role permissions
        return processor.hasRole("MANAGER") || 
               processor.hasRole("DIVISION_LEADER") ||
               processor.hasRole("CEO");
    }
    
    /**
     * Validate leave request data
     */
    public String validateLeaveRequest(Integer leaveTypeID, LocalDate startDate, 
                                      LocalDate endDate, Integer reasonTemplateID, 
                                      String customReason) {
        if (leaveTypeID == null) {
            return "Vui lòng chọn loại nghỉ phép";
        }
        
        if (startDate == null || endDate == null) {
            return "Vui lòng chọn ngày bắt đầu và kết thúc";
        }
        
        if (startDate.isAfter(endDate)) {
            return "Ngày bắt đầu không thể sau ngày kết thúc";
        }
        
        if (startDate.isBefore(LocalDate.now())) {
            return "Ngày bắt đầu không thể trong quá khứ";
        }
        
        if (reasonTemplateID == null && (customReason == null || customReason.trim().isEmpty())) {
            return "Vui lòng chọn lý do hoặc nhập lý do tùy chỉnh";
        }
        
        LeaveType leaveType = leaveTypeDAO.findById(leaveTypeID);
        if (leaveType != null && !leaveType.getAllowCustomReason() && 
            (customReason != null && !customReason.trim().isEmpty()) && reasonTemplateID == null) {
            return "Loại nghỉ phép này không cho phép lý do tùy chỉnh";
        }
        
        return null; // No error
    }
}
