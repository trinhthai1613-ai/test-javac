package com.leavemgmt.model;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * LeaveType entity representing types of leave (Annual, Sick, etc.)
 */
public class LeaveType implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private Integer leaveTypeID;
    private String leaveTypeCode;
    private String leaveTypeName;
    private String description;
    private Integer defaultDaysPerYear;
    private Boolean requiresApproval;
    private Boolean isPaid;
    private Boolean allowCustomReason;
    private Boolean isActive;
    private LocalDateTime createdAt;
    
    public LeaveType() {
        this.requiresApproval = true;
        this.isPaid = true;
        this.allowCustomReason = true;
        this.isActive = true;
        this.defaultDaysPerYear = 12;
    }
    
    // Getters and Setters
    public Integer getLeaveTypeID() {
        return leaveTypeID;
    }
    
    public void setLeaveTypeID(Integer leaveTypeID) {
        this.leaveTypeID = leaveTypeID;
    }
    
    public String getLeaveTypeCode() {
        return leaveTypeCode;
    }
    
    public void setLeaveTypeCode(String leaveTypeCode) {
        this.leaveTypeCode = leaveTypeCode;
    }
    
    public String getLeaveTypeName() {
        return leaveTypeName;
    }
    
    public void setLeaveTypeName(String leaveTypeName) {
        this.leaveTypeName = leaveTypeName;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Integer getDefaultDaysPerYear() {
        return defaultDaysPerYear;
    }
    
    public void setDefaultDaysPerYear(Integer defaultDaysPerYear) {
        this.defaultDaysPerYear = defaultDaysPerYear;
    }
    
    public Boolean getRequiresApproval() {
        return requiresApproval;
    }
    
    public void setRequiresApproval(Boolean requiresApproval) {
        this.requiresApproval = requiresApproval;
    }
    
    public Boolean getIsPaid() {
        return isPaid;
    }
    
    public void setIsPaid(Boolean isPaid) {
        this.isPaid = isPaid;
    }
    
    public Boolean getAllowCustomReason() {
        return allowCustomReason;
    }
    
    public void setAllowCustomReason(Boolean allowCustomReason) {
        this.allowCustomReason = allowCustomReason;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    @Override
    public String toString() {
        return "LeaveType{" +
                "leaveTypeID=" + leaveTypeID +
                ", leaveTypeCode='" + leaveTypeCode + '\'' +
                ", leaveTypeName='" + leaveTypeName + '\'' +
                '}';
    }
}
