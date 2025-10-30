package com.leavemgmt.model;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Feature entity representing a feature/function in the system
 */
public class Feature implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private Integer featureID;
    private String featureCode;
    private String featureName;
    private String featurePath;
    private String description;
    private Boolean isActive;
    private LocalDateTime createdAt;
    
    // Permissions
    private Boolean canCreate;
    private Boolean canRead;
    private Boolean canUpdate;
    private Boolean canDelete;
    
    public Feature() {
        this.isActive = true;
        this.canCreate = false;
        this.canRead = false;
        this.canUpdate = false;
        this.canDelete = false;
    }
    
    // Getters and Setters
    public Integer getFeatureID() {
        return featureID;
    }
    
    public void setFeatureID(Integer featureID) {
        this.featureID = featureID;
    }
    
    public String getFeatureCode() {
        return featureCode;
    }
    
    public void setFeatureCode(String featureCode) {
        this.featureCode = featureCode;
    }
    
    public String getFeatureName() {
        return featureName;
    }
    
    public void setFeatureName(String featureName) {
        this.featureName = featureName;
    }
    
    public String getFeaturePath() {
        return featurePath;
    }
    
    public void setFeaturePath(String featurePath) {
        this.featurePath = featurePath;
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
    
    public Boolean getCanCreate() {
        return canCreate;
    }
    
    public void setCanCreate(Boolean canCreate) {
        this.canCreate = canCreate;
    }
    
    public Boolean getCanRead() {
        return canRead;
    }
    
    public void setCanRead(Boolean canRead) {
        this.canRead = canRead;
    }
    
    public Boolean getCanUpdate() {
        return canUpdate;
    }
    
    public void setCanUpdate(Boolean canUpdate) {
        this.canUpdate = canUpdate;
    }
    
    public Boolean getCanDelete() {
        return canDelete;
    }
    
    public void setCanDelete(Boolean canDelete) {
        this.canDelete = canDelete;
    }
    
    @Override
    public String toString() {
        return "Feature{" +
                "featureID=" + featureID +
                ", featureCode='" + featureCode + '\'' +
                ", featureName='" + featureName + '\'' +
                '}';
    }
}
