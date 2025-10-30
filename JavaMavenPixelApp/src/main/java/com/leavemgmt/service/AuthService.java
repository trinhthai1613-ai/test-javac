package com.leavemgmt.service;
import com.leavemgmt.model.*;
import com.leavemgmt.dao.*;
import com.leavemgmt.util.*;

import com.leavemgmt.dao.DivisionDAO;
import com.leavemgmt.dao.EmployeeDAO;
import com.leavemgmt.model.Division;
import com.leavemgmt.model.Employee;
import com.leavemgmt.util.PasswordUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.List;

/**
 * Service layer for authentication and user management
 */
public class AuthService {
    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);
    
    private final EmployeeDAO employeeDAO;
    private final DivisionDAO divisionDAO;
    
    public AuthService() {
        this.employeeDAO = new EmployeeDAO();
        this.divisionDAO = new DivisionDAO();
    }
    
    /**
     * Authenticate user
     * @param username Username
     * @param password Plain text password
     * @return Employee object if authentication successful, null otherwise
     */
    public Employee login(String username, String password) {
        if (username == null || username.trim().isEmpty() || 
            password == null || password.trim().isEmpty()) {
            return null;
        }
        
        String hashedPassword = PasswordUtil.hashPassword(password);
        Employee employee = employeeDAO.authenticate(username, hashedPassword);
        
        if (employee != null) {
            logger.info("User logged in successfully: {}", username);
        } else {
            logger.warn("Failed login attempt for username: {}", username);
        }
        
        return employee;
    }
    
    /**
     * Register new employee
     * @param employee Employee data
     * @param password Plain text password
     * @return true if registration successful
     */
    public boolean register(Employee employee, String password) {
        // Validate input
        if (employee == null || password == null || password.trim().isEmpty()) {
            return false;
        }
        
        // Check if username or email already exists
        if (employeeDAO.findByUsername(employee.getUsername()) != null) {
            logger.warn("Registration failed: Username already exists - {}", employee.getUsername());
            return false;
        }
        
        // Generate employee code if not provided
        if (employee.getEmployeeCode() == null || employee.getEmployeeCode().trim().isEmpty()) {
            employee.setEmployeeCode(generateEmployeeCode());
        }
        
        // Hash password
        String hashedPassword = PasswordUtil.hashPassword(password);
        employee.setPasswordHash(hashedPassword);
        
        // Set defaults
        if (employee.getHireDate() == null) {
            employee.setHireDate(LocalDate.now());
        }
        
        employee.setIsActive(true);
        
        boolean success = employeeDAO.createEmployee(employee);
        
        if (success) {
            logger.info("New employee registered: {}", employee.getUsername());
        }
        
        return success;
    }
    
    /**
     * Get employee by ID
     */
    public Employee getEmployeeById(Integer employeeID) {
        return employeeDAO.findById(employeeID);
    }
    
    /**
     * Get all divisions for registration
     */
    public List<Division> getAllDivisions() {
        return divisionDAO.getAllActiveDivisions();
    }
    
    /**
     * Update employee avatar
     */
    public boolean updateAvatar(Integer employeeID, String avatarPath) {
        return employeeDAO.updateAvatar(employeeID, avatarPath);
    }
    
    /**
     * Generate unique employee code
     */
    private String generateEmployeeCode() {
        return "EMP" + System.currentTimeMillis();
    }
    
    /**
     * Validate registration data
     */
    public boolean validateRegistrationData(Employee employee, String password, 
                                           String confirmPassword) {
        if (employee == null) return false;
        
        // Validate username
        if (employee.getUsername() == null || employee.getUsername().trim().length() < 3) {
            return false;
        }
        
        // Validate email
        if (employee.getEmail() == null || !employee.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            return false;
        }
        
        // Validate password
        if (password == null || password.length() < 6) {
            return false;
        }
        
        // Validate password confirmation
        if (!password.equals(confirmPassword)) {
            return false;
        }
        
        // Validate full name
        if (employee.getFullName() == null || employee.getFullName().trim().isEmpty()) {
            return false;
        }
        
        // Validate division
        if (employee.getDivisionID() == null) {
            return false;
        }
        
        return true;
    }
}
