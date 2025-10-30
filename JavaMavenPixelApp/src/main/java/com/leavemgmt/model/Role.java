package com.leavemgmt.model;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Role entity representing a role/permission in the RBAC system
 */
public class Role implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private Integer roleID;
    private String roleCode;
    private String roleName;
    private String description;
    private Integer level;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Related objects
    private List<Feature> features;
    
    public Role() {
        this.features = new ArrayList<>();
        this.isActive = true;
    }
    
    // Getters and Setters
    public Integer getRoleID() {
        return roleID;
    }
    
    public void setRoleID(Integer roleID) {
        this.roleID = roleID;
    }
    
    public String getRoleCode() {
        return roleCode;
    }
    
    public void setRoleCode(String roleCode) {
        this.roleCode = roleCode;
    }
    
    public String getRoleName() {
        return roleName;
    }
    
    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Integer getLevel() {
        return level;
    }
    
    public void setLevel(Integer level) {
        this.level = level;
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
    
    public List<Feature> getFeatures() {
        return features;
    }
    
    public void setFeatures(List<Feature> features) {
        this.features = features;
    }
    
    public void addFeature(Feature feature) {
        if (this.features == null) {
            this.features = new ArrayList<>();
        }
        this.features.add(feature);
    }
    
    /**
     * Check if this role has access to a specific feature
     */
    public boolean hasFeature(String featureCode) {
        if (features == null) return false;
        return features.stream()
                .anyMatch(f -> f.getFeatureCode().equalsIgnoreCase(featureCode));
    }
    
    @Override
    public String toString() {
        return "Role{" +
                "roleID=" + roleID +
                ", roleCode='" + roleCode + '\'' +
                ", roleName='" + roleName + '\'' +
                ", level=" + level +
                '}';
    }
}
