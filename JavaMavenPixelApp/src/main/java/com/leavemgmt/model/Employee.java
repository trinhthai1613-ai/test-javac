package com.leavemgmt.model;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Employee entity representing an employee in the system
 */
public class Employee implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private Integer employeeID;
    private String employeeCode;
    private String username;
    private String passwordHash;
    private String email;
    private String fullName;
    private String phoneNumber;
    private LocalDate dateOfBirth;
    private String gender;
    private LocalDate hireDate;
    private Integer divisionID;
    private Integer managerID;
    private Boolean isActive;
    private LocalDateTime lastLogin;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Related objects
    private Division division;
    private Employee manager;
    private List<Role> roles;
    private String avatarPath;
    
    public Employee() {
        this.roles = new ArrayList<>();
        this.isActive = true;
    }
    
    // Getters and Setters
    public Integer getEmployeeID() {
        return employeeID;
    }
    
    public void setEmployeeID(Integer employeeID) {
        this.employeeID = employeeID;
    }
    
    public String getEmployeeCode() {
        return employeeCode;
    }
    
    public void setEmployeeCode(String employeeCode) {
        this.employeeCode = employeeCode;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getPasswordHash() {
        return passwordHash;
    }
    
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getFullName() {
        return fullName;
    }
    
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
    
    public String getPhoneNumber() {
        return phoneNumber;
    }
    
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
    
    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }
    
    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }
    
    public String getGender() {
        return gender;
    }
    
    public void setGender(String gender) {
        this.gender = gender;
    }
    
    public LocalDate getHireDate() {
        return hireDate;
    }
    
    public void setHireDate(LocalDate hireDate) {
        this.hireDate = hireDate;
    }
    
    public Integer getDivisionID() {
        return divisionID;
    }
    
    public void setDivisionID(Integer divisionID) {
        this.divisionID = divisionID;
    }
    
    public Integer getManagerID() {
        return managerID;
    }
    
    public void setManagerID(Integer managerID) {
        this.managerID = managerID;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
    
    public LocalDateTime getLastLogin() {
        return lastLogin;
    }
    
    public void setLastLogin(LocalDateTime lastLogin) {
        this.lastLogin = lastLogin;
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
    
    public Division getDivision() {
        return division;
    }
    
    public void setDivision(Division division) {
        this.division = division;
    }
    
    public Employee getManager() {
        return manager;
    }
    
    public void setManager(Employee manager) {
        this.manager = manager;
    }
    
    public List<Role> getRoles() {
        return roles;
    }
    
    public void setRoles(List<Role> roles) {
        this.roles = roles;
    }
    
    public void addRole(Role role) {
        if (this.roles == null) {
            this.roles = new ArrayList<>();
        }
        this.roles.add(role);
    }
    
    public String getAvatarPath() {
        return avatarPath;
    }
    
    public void setAvatarPath(String avatarPath) {
        this.avatarPath = avatarPath;
    }
    
    /**
     * Check if employee has a specific role
     */
    public boolean hasRole(String roleCode) {
        if (roles == null) return false;
        return roles.stream()
                .anyMatch(role -> role.getRoleCode().equalsIgnoreCase(roleCode));
    }
    
    /**
     * Check if employee has permission for a feature
     */
    public boolean hasFeatureAccess(String featureCode) {
        if (roles == null) return false;
        return roles.stream()
                .anyMatch(role -> role.hasFeature(featureCode));
    }
    
    /**
     * Get highest role level (lower number = higher authority)
     */
    public int getHighestRoleLevel() {
        if (roles == null || roles.isEmpty()) return Integer.MAX_VALUE;
        return roles.stream()
                .mapToInt(Role::getLevel)
                .min()
                .orElse(Integer.MAX_VALUE);
    }
    
    @Override
    public String toString() {
        return "Employee{" +
                "employeeID=" + employeeID +
                ", employeeCode='" + employeeCode + '\'' +
                ", username='" + username + '\'' +
                ", fullName='" + fullName + '\'' +
                ", email='" + email + '\'' +
                '}';
    }
}
