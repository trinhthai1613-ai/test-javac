package com.leavemgmt.servlet;
import com.leavemgmt.model.*;
import com.leavemgmt.service.*;
import com.leavemgmt.dao.*;
import com.leavemgmt.util.*;

import com.leavemgmt.model.Division;
import com.leavemgmt.model.Employee;
import com.leavemgmt.service.AuthService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

/**
 * Servlet for handling user registration
 */
@WebServlet("/auth/register")
public class RegisterServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(RegisterServlet.class);
    private AuthService authService;
    
    @Override
    public void init() throws ServletException {
        authService = new AuthService();
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // Load divisions for the form
        List<Division> divisions = authService.getAllDivisions();
        request.setAttribute("divisions", divisions);
        
        // Forward to registration page
        request.getRequestDispatcher("/views/auth/register.jsp").forward(request, response);
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        try {
            // Get form parameters
            String username = request.getParameter("username");
            String password = request.getParameter("password");
            String confirmPassword = request.getParameter("confirmPassword");
            String email = request.getParameter("email");
            String fullName = request.getParameter("fullName");
            String phoneNumber = request.getParameter("phoneNumber");
            String gender = request.getParameter("gender");
            String divisionIdStr = request.getParameter("divisionId");
            
            // Create employee object
            Employee employee = new Employee();
            employee.setUsername(username != null ? username.trim() : null);
            employee.setEmail(email != null ? email.trim() : null);
            employee.setFullName(fullName != null ? fullName.trim() : null);
            employee.setPhoneNumber(phoneNumber != null ? phoneNumber.trim() : null);
            employee.setGender(gender);
            
            if (divisionIdStr != null && !divisionIdStr.trim().isEmpty()) {
                try {
                    employee.setDivisionID(Integer.parseInt(divisionIdStr));
                } catch (NumberFormatException e) {
                    logger.warn("Invalid division ID: {}", divisionIdStr);
                }
            }
            
            // Validate
            if (!authService.validateRegistrationData(employee, password, confirmPassword)) {
                request.setAttribute("error", "Dữ liệu đăng ký không hợp lệ. Vui lòng kiểm tra lại.");
                request.setAttribute("employee", employee);
                
                // Reload divisions
                List<Division> divisions = authService.getAllDivisions();
                request.setAttribute("divisions", divisions);
                
                request.getRequestDispatcher("/views/auth/register.jsp").forward(request, response);
                return;
            }
            
            // Register
            boolean success = authService.register(employee, password);
            
            if (success) {
                logger.info("New user registered: {}", username);
                request.setAttribute("success", "Đăng ký thành công! Vui lòng đăng nhập.");
                request.getRequestDispatcher("/views/auth/login.jsp").forward(request, response);
            } else {
                request.setAttribute("error", "Đăng ký thất bại. Tên đăng nhập có thể đã tồn tại.");
                request.setAttribute("employee", employee);
                
                // Reload divisions
                List<Division> divisions = authService.getAllDivisions();
                request.setAttribute("divisions", divisions);
                
                request.getRequestDispatcher("/views/auth/register.jsp").forward(request, response);
            }
            
        } catch (Exception e) {
            logger.error("Error during registration", e);
            request.setAttribute("error", "Có lỗi xảy ra. Vui lòng thử lại.");
            
            // Reload divisions
            List<Division> divisions = authService.getAllDivisions();
            request.setAttribute("divisions", divisions);
            
            request.getRequestDispatcher("/views/auth/register.jsp").forward(request, response);
        }
    }
}
