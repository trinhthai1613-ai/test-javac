package com.leavemgmt.model;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * LeaveQuota entity representing an employee's leave quota/balance
 */
public class LeaveQuota implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private Integer quotaID;
    private Integer employeeID;
    private Integer leaveTypeID;
    private Integer year;
    private BigDecimal totalDays;
    private BigDecimal usedDays;
    private BigDecimal remainingDays;
    private BigDecimal carryOverDays;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Related objects
    private Employee employee;
    private LeaveType leaveType;
    
    public LeaveQuota() {
        this.totalDays = BigDecimal.ZERO;
        this.usedDays = BigDecimal.ZERO;
        this.remainingDays = BigDecimal.ZERO;
        this.carryOverDays = BigDecimal.ZERO;
    }
    
    // Getters and Setters
    public Integer getQuotaID() {
        return quotaID;
    }
    
    public void setQuotaID(Integer quotaID) {
        this.quotaID = quotaID;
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
    
    public Integer getYear() {
        return year;
    }
    
    public void setYear(Integer year) {
        this.year = year;
    }
    
    public BigDecimal getTotalDays() {
        return totalDays;
    }
    
    public void setTotalDays(BigDecimal totalDays) {
        this.totalDays = totalDays;
    }
    
    public BigDecimal getUsedDays() {
        return usedDays;
    }
    
    public void setUsedDays(BigDecimal usedDays) {
        this.usedDays = usedDays;
    }
    
    public BigDecimal getRemainingDays() {
        return remainingDays;
    }
    
    public void setRemainingDays(BigDecimal remainingDays) {
        this.remainingDays = remainingDays;
    }
    
    public BigDecimal getCarryOverDays() {
        return carryOverDays;
    }
    
    public void setCarryOverDays(BigDecimal carryOverDays) {
        this.carryOverDays = carryOverDays;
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
    
    /**
     * Calculate usage percentage
     */
    public double getUsagePercentage() {
        if (totalDays == null || totalDays.compareTo(BigDecimal.ZERO) == 0) {
            return 0.0;
        }
        return usedDays.divide(totalDays, 4, BigDecimal.ROUND_HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .doubleValue();
    }
    
    /**
     * Check if quota is running low (< 20%)
     */
    public boolean isLow() {
        if (totalDays == null || totalDays.compareTo(BigDecimal.ZERO) == 0) {
            return false;
        }
        BigDecimal threshold = totalDays.multiply(BigDecimal.valueOf(0.2));
        return remainingDays.compareTo(threshold) < 0;
    }
    
    @Override
    public String toString() {
        return "LeaveQuota{" +
                "quotaID=" + quotaID +
                ", year=" + year +
                ", totalDays=" + totalDays +
                ", usedDays=" + usedDays +
                ", remainingDays=" + remainingDays +
                '}';
    }
}
