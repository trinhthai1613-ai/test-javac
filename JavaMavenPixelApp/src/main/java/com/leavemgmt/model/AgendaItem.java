package com.leavemgmt.model;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * AgendaItem represents an employee's status on a specific date for agenda view
 */
public class AgendaItem implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private Integer employeeID;
    private String employeeName;
    private String employeeCode;
    private LocalDate date;
    private boolean isOnLeave;
    private String leaveTypeName;
    private Integer requestID;
    private String reason;
    
    public AgendaItem() {
    }
    
    public AgendaItem(Integer employeeID, String employeeName, String employeeCode, LocalDate date) {
        this.employeeID = employeeID;
        this.employeeName = employeeName;
        this.employeeCode = employeeCode;
        this.date = date;
        this.isOnLeave = false;
    }
    
    // Getters and Setters
    public Integer getEmployeeID() {
        return employeeID;
    }
    
    public void setEmployeeID(Integer employeeID) {
        this.employeeID = employeeID;
    }
    
    public String getEmployeeName() {
        return employeeName;
    }
    
    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }
    
    public String getEmployeeCode() {
        return employeeCode;
    }
    
    public void setEmployeeCode(String employeeCode) {
        this.employeeCode = employeeCode;
    }
    
    public LocalDate getDate() {
        return date;
    }
    
    public void setDate(LocalDate date) {
        this.date = date;
    }
    
    public boolean isOnLeave() {
        return isOnLeave;
    }
    
    public void setOnLeave(boolean onLeave) {
        isOnLeave = onLeave;
    }
    
    public String getLeaveTypeName() {
        return leaveTypeName;
    }
    
    public void setLeaveTypeName(String leaveTypeName) {
        this.leaveTypeName = leaveTypeName;
    }
    
    public Integer getRequestID() {
        return requestID;
    }
    
    public void setRequestID(Integer requestID) {
        this.requestID = requestID;
    }
    
    public String getReason() {
        return reason;
    }
    
    public void setReason(String reason) {
        this.reason = reason;
    }
    
    /**
     * Get CSS class for agenda cell
     */
    public String getCellClass() {
        if (isOnLeave) {
            return "leave-day";
        }
        // Check if weekend
        if (date != null) {
            int dayOfWeek = date.getDayOfWeek().getValue();
            if (dayOfWeek == 6 || dayOfWeek == 7) { // Saturday or Sunday
                return "weekend-day";
            }
        }
        return "working-day";
    }
    
    @Override
    public String toString() {
        return "AgendaItem{" +
                "employeeName='" + employeeName + '\'' +
                ", date=" + date +
                ", isOnLeave=" + isOnLeave +
                '}';
    }
}
