package com.leavemgmt.model;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * LeaveRequest entity representing an employee's leave request
 */
public class LeaveRequest implements Serializable {
    private static final long serialVersionUID = 1L;
    
    // Status constants
    public static final String STATUS_IN_PROGRESS = "InProgress";
    public static final String STATUS_APPROVED = "Approved";
    public static final String STATUS_REJECTED = "Rejected";
    public static final String STATUS_CANCELLED = "Cancelled";
    
    private Integer requestID;
    private String requestCode;
    private Integer employeeID;
    private Integer leaveTypeID;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal totalDays;
    private Integer reasonTemplateID;
    private String customReason;
    private String reason;
    private String status;
    private Integer processedBy;
    private LocalDateTime processedDate;
    private String processedNote;
    private String attachmentPath;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Related objects
    private Employee employee;
    private LeaveType leaveType;
    private LeaveReasonTemplate reasonTemplate;
    private Employee processor;
    
    public LeaveRequest() {
        this.status = STATUS_IN_PROGRESS;
        this.totalDays = BigDecimal.ZERO;
    }
    
    // Getters and Setters
    public Integer getRequestID() {
        return requestID;
    }
    
    public void setRequestID(Integer requestID) {
        this.requestID = requestID;
    }
    
    public String getRequestCode() {
        return requestCode;
    }
    
    public void setRequestCode(String requestCode) {
        this.requestCode = requestCode;
    }
    
    public Integer getEmployeeID() {
        return employeeID;
    }
    
    public void setEmployeeID(Integer employeeID) {
        this.employeeID = employeeID;
    }
    
    public Integer getLeaveTypeID() {
        return leaveTypeID;
    }
    
    public void setLeaveTypeID(Integer leaveTypeID) {
        this.leaveTypeID = leaveTypeID;
    }
    
    public LocalDate getStartDate() {
        return startDate;
    }
    
    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }
    
    public LocalDate getEndDate() {
        return endDate;
    }
    
    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
    
    public BigDecimal getTotalDays() {
        return totalDays;
    }
    
    public void setTotalDays(BigDecimal totalDays) {
        this.totalDays = totalDays;
    }
    
    public Integer getReasonTemplateID() {
        return reasonTemplateID;
    }
    
    public void setReasonTemplateID(Integer reasonTemplateID) {
        this.reasonTemplateID = reasonTemplateID;
    }
    
    public String getCustomReason() {
        return customReason;
    }
    
    public void setCustomReason(String customReason) {
        this.customReason = customReason;
    }
    
    public String getReason() {
        return reason;
    }
    
    public void setReason(String reason) {
        this.reason = reason;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public Integer getProcessedBy() {
        return processedBy;
    }
    
    public void setProcessedBy(Integer processedBy) {
        this.processedBy = processedBy;
    }
    
    public LocalDateTime getProcessedDate() {
        return processedDate;
    }
    
    public void setProcessedDate(LocalDateTime processedDate) {
        this.processedDate = processedDate;
    }
    
    public String getProcessedNote() {
        return processedNote;
    }
    
    public void setProcessedNote(String processedNote) {
        this.processedNote = processedNote;
    }
    
    public String getAttachmentPath() {
        return attachmentPath;
    }
    
    public void setAttachmentPath(String attachmentPath) {
        this.attachmentPath = attachmentPath;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public Employee getEmployee() {
        return employee;
    }
    
    public void setEmployee(Employee employee) {
        this.employee = employee;
    }
    
    public LeaveType getLeaveType() {
        return leaveType;
    }
    
    public void setLeaveType(LeaveType leaveType) {
        this.leaveType = leaveType;
    }
    
    public LeaveReasonTemplate getReasonTemplate() {
        return reasonTemplate;
    }
    
    public void setReasonTemplate(LeaveReasonTemplate reasonTemplate) {
        this.reasonTemplate = reasonTemplate;
    }
    
    public Employee getProcessor() {
        return processor;
    }
    
    public void setProcessor(Employee processor) {
        this.processor = processor;
    }
    
    /**
     * Check if request is pending
     */
    public boolean isPending() {
        return STATUS_IN_PROGRESS.equals(this.status);
    }
    
    /**
     * Check if request is approved
     */
    public boolean isApproved() {
        return STATUS_APPROVED.equals(this.status);
    }
    
    /**
     * Check if request is rejected
     */
    public boolean isRejected() {
        return STATUS_REJECTED.equals(this.status);
    }
    
    /**
     * Get status badge color for UI
     */
    public String getStatusBadgeClass() {
        switch (this.status) {
            case STATUS_APPROVED:
                return "badge-success";
            case STATUS_REJECTED:
                return "badge-danger";
            case STATUS_CANCELLED:
                return "badge-secondary";
            case STATUS_IN_PROGRESS:
            default:
                return "badge-warning";
        }
    }
    
    @Override
    public String toString() {
        return "LeaveRequest{" +
                "requestID=" + requestID +
                ", requestCode='" + requestCode + '\'' +
                ", status='" + status + '\'' +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                '}';
    }
}
