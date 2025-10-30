package com.leavemgmt.model;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * LeaveReasonTemplate entity for predefined leave reasons
 */
public class LeaveReasonTemplate implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private Integer templateID;
    private Integer leaveTypeID;
    private String reasonText;
    private String description;
    private Boolean isActive;
    private Integer usageCount;
    private LocalDateTime createdAt;
    
    // Related object
    private LeaveType leaveType;
    
    public LeaveReasonTemplate() {
        this.isActive = true;
        this.usageCount = 0;
    }
    
    // Getters and Setters
    public Integer getTemplateID() {
        return templateID;
    }
    
    public void setTemplateID(Integer templateID) {
        this.templateID = templateID;
    }
    
    public Integer getLeaveTypeID() {
        return leaveTypeID;
    }
    
    public void setLeaveTypeID(Integer leaveTypeID) {
        this.leaveTypeID = leaveTypeID;
    }
    
    public String getReasonText() {
        return reasonText;
    }
    
    public void setReasonText(String reasonText) {
        this.reasonText = reasonText;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
    
    public Integer getUsageCount() {
        return usageCount;
    }
    
    public void setUsageCount(Integer usageCount) {
        this.usageCount = usageCount;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LeaveType getLeaveType() {
        return leaveType;
    }
    
    public void setLeaveType(LeaveType leaveType) {
        this.leaveType = leaveType;
    }
    
    @Override
    public String toString() {
        return "LeaveReasonTemplate{" +
                "templateID=" + templateID +
                ", reasonText='" + reasonText + '\'' +
                '}';
    }
}
