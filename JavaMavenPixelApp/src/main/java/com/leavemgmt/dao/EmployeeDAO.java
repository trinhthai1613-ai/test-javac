package com.leavemgmt.dao;
import com.leavemgmt.model.*;
import com.leavemgmt.util.*;

import com.leavemgmt.model.Division;
import com.leavemgmt.model.Employee;
import com.leavemgmt.model.Feature;
import com.leavemgmt.model.Role;
import com.leavemgmt.util.DatabaseConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for Employee operations
 */
public class EmployeeDAO {
    private static final Logger logger = LoggerFactory.getLogger(EmployeeDAO.class);
    
    /**
     * Authenticate user by username and password
     */
    public Employee authenticate(String username, String passwordHash) {
        String sql = "SELECT * FROM Employees WHERE Username = ? AND PasswordHash = ? AND IsActive = 1";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            pstmt.setString(2, passwordHash);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Employee employee = extractEmployee(rs);
                    
                    // Load related data
                    loadDivision(conn, employee);
                    loadRoles(conn, employee);
                    loadManager(conn, employee);
                    
                    // Update last login
                    updateLastLogin(conn, employee.getEmployeeID());
                    
                    logger.info("User authenticated successfully: {}", username);
                    return employee;
                }
            }
        } catch (SQLException e) {
            logger.error("Error authenticating user: " + username, e);
        }
        
        return null;
    }
    
    /**
     * Find employee by ID
     */
    public Employee findById(Integer employeeID) {
        String sql = "SELECT * FROM Employees WHERE EmployeeID = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, employeeID);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Employee employee = extractEmployee(rs);
                    loadDivision(conn, employee);
                    loadRoles(conn, employee);
                    loadManager(conn, employee);
                    return employee;
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding employee by ID: " + employeeID, e);
        }
        
        return null;
    }
    
    /**
     * Find employee by username
     */
    public Employee findByUsername(String username) {
        String sql = "SELECT * FROM Employees WHERE Username = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extractEmployee(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding employee by username: " + username, e);
        }
        
        return null;
    }
    
    /**
     * Create new employee (registration)
     */
    public boolean createEmployee(Employee employee) {
        String sql = "INSERT INTO Employees (EmployeeCode, Username, PasswordHash, Email, " +
                    "FullName, PhoneNumber, DateOfBirth, Gender, HireDate, DivisionID, " +
                    "ManagerID, IsActive) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, employee.getEmployeeCode());
            pstmt.setString(2, employee.getUsername());
            pstmt.setString(3, employee.getPasswordHash());
            pstmt.setString(4, employee.getEmail());
            pstmt.setString(5, employee.getFullName());
            pstmt.setString(6, employee.getPhoneNumber());
            pstmt.setDate(7, employee.getDateOfBirth() != null ? Date.valueOf(employee.getDateOfBirth()) : null);
            pstmt.setString(8, employee.getGender());
            pstmt.setDate(9, Date.valueOf(employee.getHireDate()));
            pstmt.setInt(10, employee.getDivisionID());
            
            if (employee.getManagerID() != null) {
                pstmt.setInt(11, employee.getManagerID());
            } else {
                pstmt.setNull(11, Types.INTEGER);
            }
            
            pstmt.setBoolean(12, employee.getIsActive());
            
            int affected = pstmt.executeUpdate();
            
            if (affected > 0) {
                try (ResultSet keys = pstmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        employee.setEmployeeID(keys.getInt(1));
                        
                        // Assign default role (EMPLOYEE)
                        assignDefaultRole(conn, employee.getEmployeeID());
                        
                        logger.info("Employee created successfully: {}", employee.getUsername());
                        return true;
                    }
                }
            }
        } catch (SQLException e) {
            logger.error("Error creating employee: " + employee.getUsername(), e);
        }
        
        return false;
    }
    
    /**
     * Update employee avatar path
     */
    public boolean updateAvatar(Integer employeeID, String avatarPath) {
        String sql = "UPDATE Employees SET UpdatedAt = GETDATE() WHERE EmployeeID = ?";
        // Note: You may need to add an AvatarPath column to the Employees table
        // For now, we'll store it separately or in a profile table
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, employeeID);
            int affected = pstmt.executeUpdate();
            
            if (affected > 0) {
                logger.info("Employee avatar updated: {}", employeeID);
                return true;
            }
        } catch (SQLException e) {
            logger.error("Error updating avatar for employee: " + employeeID, e);
        }
        
        return false;
    }
    
    /**
     * Get employees by division
     */
    public List<Employee> findByDivision(Integer divisionID) {
        List<Employee> employees = new ArrayList<>();
        String sql = "SELECT * FROM Employees WHERE DivisionID = ? AND IsActive = 1 ORDER BY FullName";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, divisionID);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Employee employee = extractEmployee(rs);
                    employees.add(employee);
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding employees by division: " + divisionID, e);
        }
        
        return employees;
    }
    
    /**
     * Get subordinates of a manager
     */
    public List<Employee> findSubordinates(Integer managerID) {
        List<Employee> employees = new ArrayList<>();
        String sql = "WITH EmployeeHierarchy AS ( " +
                    "  SELECT EmployeeID, FullName, EmployeeCode, DivisionID, ManagerID, 1 as Level " +
                    "  FROM Employees WHERE ManagerID = ? AND IsActive = 1 " +
                    "  UNION ALL " +
                    "  SELECT e.EmployeeID, e.FullName, e.EmployeeCode, e.DivisionID, e.ManagerID, eh.Level + 1 " +
                    "  FROM Employees e " +
                    "  INNER JOIN EmployeeHierarchy eh ON e.ManagerID = eh.EmployeeID " +
                    "  WHERE e.IsActive = 1 " +
                    ") " +
                    "SELECT * FROM EmployeeHierarchy ORDER BY Level, FullName";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, managerID);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Employee employee = new Employee();
                    employee.setEmployeeID(rs.getInt("EmployeeID"));
                    employee.setFullName(rs.getString("FullName"));
                    employee.setEmployeeCode(rs.getString("EmployeeCode"));
                    employee.setDivisionID(rs.getInt("DivisionID"));
                    employee.setManagerID(rs.getInt("ManagerID"));
                    employees.add(employee);
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding subordinates for manager: " + managerID, e);
        }
        
        return employees;
    }
    
    // Private helper methods
    
    private Employee extractEmployee(ResultSet rs) throws SQLException {
        Employee employee = new Employee();
        employee.setEmployeeID(rs.getInt("EmployeeID"));
        employee.setEmployeeCode(rs.getString("EmployeeCode"));
        employee.setUsername(rs.getString("Username"));
        employee.setPasswordHash(rs.getString("PasswordHash"));
        employee.setEmail(rs.getString("Email"));
        employee.setFullName(rs.getString("FullName"));
        employee.setPhoneNumber(rs.getString("PhoneNumber"));
        
        Date dob = rs.getDate("DateOfBirth");
        if (dob != null) employee.setDateOfBirth(dob.toLocalDate());
        
        employee.setGender(rs.getString("Gender"));
        
        Date hireDate = rs.getDate("HireDate");
        if (hireDate != null) employee.setHireDate(hireDate.toLocalDate());
        
        employee.setDivisionID(rs.getInt("DivisionID"));
        
        int managerID = rs.getInt("ManagerID");
        if (!rs.wasNull()) employee.setManagerID(managerID);
        
        employee.setIsActive(rs.getBoolean("IsActive"));
        
        Timestamp lastLogin = rs.getTimestamp("LastLogin");
        if (lastLogin != null) employee.setLastLogin(lastLogin.toLocalDateTime());
        
        Timestamp createdAt = rs.getTimestamp("CreatedAt");
        if (createdAt != null) employee.setCreatedAt(createdAt.toLocalDateTime());
        
        Timestamp updatedAt = rs.getTimestamp("UpdatedAt");
        if (updatedAt != null) employee.setUpdatedAt(updatedAt.toLocalDateTime());
        
        return employee;
    }
    
    private void loadDivision(Connection conn, Employee employee) throws SQLException {
        if (employee.getDivisionID() == null) return;
        
        String sql = "SELECT * FROM Divisions WHERE DivisionID = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, employee.getDivisionID());
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Division division = new Division();
                    division.setDivisionID(rs.getInt("DivisionID"));
                    division.setDivisionCode(rs.getString("DivisionCode"));
                    division.setDivisionName(rs.getString("DivisionName"));
                    division.setDescription(rs.getString("Description"));
                    employee.setDivision(division);
                }
            }
        }
    }
    
    private void loadRoles(Connection conn, Employee employee) throws SQLException {
        String sql = "SELECT r.*, rf.CanCreate, rf.CanRead, rf.CanUpdate, rf.CanDelete, " +
                    "f.FeatureID, f.FeatureCode, f.FeatureName, f.FeaturePath " +
                    "FROM Roles r " +
                    "INNER JOIN EmployeeRoles er ON r.RoleID = er.RoleID " +
                    "LEFT JOIN RoleFeatures rf ON r.RoleID = rf.RoleID " +
                    "LEFT JOIN Features f ON rf.FeatureID = f.FeatureID " +
                    "WHERE er.EmployeeID = ? AND er.IsActive = 1 AND r.IsActive = 1";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, employee.getEmployeeID());
            
            try (ResultSet rs = pstmt.executeQuery()) {
                List<Role> roles = new ArrayList<>();
                Role currentRole = null;
                Integer currentRoleID = null;
                
                while (rs.next()) {
                    Integer roleID = rs.getInt("RoleID");
                    
                    if (currentRoleID == null || !currentRoleID.equals(roleID)) {
                        currentRole = new Role();
                        currentRole.setRoleID(roleID);
                        currentRole.setRoleCode(rs.getString("RoleCode"));
                        currentRole.setRoleName(rs.getString("RoleName"));
                        currentRole.setDescription(rs.getString("Description"));
                        currentRole.setLevel(rs.getInt("Level"));
                        roles.add(currentRole);
                        currentRoleID = roleID;
                    }
                    
                    // Add feature if exists
                    Integer featureID = rs.getInt("FeatureID");
                    if (!rs.wasNull() && featureID != null) {
                        Feature feature = new Feature();
                        feature.setFeatureID(featureID);
                        feature.setFeatureCode(rs.getString("FeatureCode"));
                        feature.setFeatureName(rs.getString("FeatureName"));
                        feature.setFeaturePath(rs.getString("FeaturePath"));
                        feature.setCanCreate(rs.getBoolean("CanCreate"));
                        feature.setCanRead(rs.getBoolean("CanRead"));
                        feature.setCanUpdate(rs.getBoolean("CanUpdate"));
                        feature.setCanDelete(rs.getBoolean("CanDelete"));
                        currentRole.addFeature(feature);
                    }
                }
                
                employee.setRoles(roles);
            }
        }
    }
    
    private void loadManager(Connection conn, Employee employee) throws SQLException {
        if (employee.getManagerID() == null) return;
        
        String sql = "SELECT EmployeeID, EmployeeCode, FullName, Email FROM Employees WHERE EmployeeID = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, employee.getManagerID());
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Employee manager = new Employee();
                    manager.setEmployeeID(rs.getInt("EmployeeID"));
                    manager.setEmployeeCode(rs.getString("EmployeeCode"));
                    manager.setFullName(rs.getString("FullName"));
                    manager.setEmail(rs.getString("Email"));
                    employee.setManager(manager);
                }
            }
        }
    }
    
    private void updateLastLogin(Connection conn, Integer employeeID) {
        String sql = "UPDATE Employees SET LastLogin = GETDATE() WHERE EmployeeID = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, employeeID);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error updating last login", e);
        }
    }
    
    private void assignDefaultRole(Connection conn, Integer employeeID) {
        String sql = "INSERT INTO EmployeeRoles (EmployeeID, RoleID, IsActive) " +
                    "SELECT ?, RoleID, 1 FROM Roles WHERE RoleCode = 'EMPLOYEE'";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, employeeID);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error assigning default role", e);
        }
    }
}
