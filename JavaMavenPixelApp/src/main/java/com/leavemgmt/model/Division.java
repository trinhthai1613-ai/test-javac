package com.leavemgmt.model;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Division entity representing a department/division in the company
 */
public class Division implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private Integer divisionID;
    private String divisionCode;
    private String divisionName;
    private String description;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public Division() {
        this.isActive = true;
    }
    
    // Getters and Setters
    public Integer getDivisionID() {
        return divisionID;
    }
    
    public void setDivisionID(Integer divisionID) {
        this.divisionID = divisionID;
    }
    
    public String getDivisionCode() {
        return divisionCode;
    }
    
    public void setDivisionCode(String divisionCode) {
        this.divisionCode = divisionCode;
    }
    
    public String getDivisionName() {
        return divisionName;
    }
    
    public void setDivisionName(String divisionName) {
        this.divisionName = divisionName;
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
    
    @Override
    public String toString() {
        return "Division{" +
                "divisionID=" + divisionID +
                ", divisionCode='" + divisionCode + '\'' +
                ", divisionName='" + divisionName + '\'' +
                '}';
    }
}
