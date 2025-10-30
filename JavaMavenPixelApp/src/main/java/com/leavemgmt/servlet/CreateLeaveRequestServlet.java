package com.leavemgmt.servlet;
import com.leavemgmt.model.*;
import com.leavemgmt.service.*;
import com.leavemgmt.dao.*;
import com.leavemgmt.util.*;

import com.leavemgmt.model.Employee;
import com.leavemgmt.model.LeaveReasonTemplate;
import com.leavemgmt.model.LeaveType;
import com.leavemgmt.service.LeaveRequestService;
import com.leavemgmt.util.DateUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

/**
 * Servlet for creating leave requests
 */
@WebServlet("/request/create")
public class CreateLeaveRequestServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(CreateLeaveRequestServlet.class);
    private LeaveRequestService leaveRequestService;
    
    @Override
    public void init() throws ServletException {
        leaveRequestService = new LeaveRequestService();
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // Load leave types for the form
        List<LeaveType> leaveTypes = leaveRequestService.getAllLeaveTypes();
        request.setAttribute("leaveTypes", leaveTypes);
        
        request.getRequestDispatcher("/views/request/create.jsp").forward(request, response);
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        HttpSession session = request.getSession();
        Employee currentUser = (Employee) session.getAttribute("currentUser");
        
        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return;
        }
        
        try {
            // Get form parameters
            String leaveTypeIdStr = request.getParameter("leaveTypeId");
            String startDateStr = request.getParameter("startDate");
            String endDateStr = request.getParameter("endDate");
            String reasonTemplateIdStr = request.getParameter("reasonTemplateId");
            String customReason = request.getParameter("customReason");
            
            // Parse parameters
            Integer leaveTypeID = null;
            if (leaveTypeIdStr != null && !leaveTypeIdStr.trim().isEmpty()) {
                leaveTypeID = Integer.parseInt(leaveTypeIdStr);
            }
            
            LocalDate startDate = DateUtil.parseDate(startDateStr);
            LocalDate endDate = DateUtil.parseDate(endDateStr);
            
            Integer reasonTemplateID = null;
            if (reasonTemplateIdStr != null && !reasonTemplateIdStr.trim().isEmpty() 
                && !"other".equals(reasonTemplateIdStr)) {
                try {
                    reasonTemplateID = Integer.parseInt(reasonTemplateIdStr);
                } catch (NumberFormatException e) {
                    // If "other" or invalid, leave as null
                }
            }
            
            // Validate
            String validationError = leaveRequestService.validateLeaveRequest(
                leaveTypeID, startDate, endDate, reasonTemplateID, customReason
            );
            
            if (validationError != null) {
                request.setAttribute("error", validationError);
                request.setAttribute("leaveTypes", leaveRequestService.getAllLeaveTypes());
                request.getRequestDispatcher("/views/request/create.jsp").forward(request, response);
                return;
            }
            
            // Create leave request
            Integer requestID = leaveRequestService.createLeaveRequest(
                currentUser.getEmployeeID(),
                leaveTypeID,
                startDate,
                endDate,
                reasonTemplateID,
                customReason
            );
            
            if (requestID != null) {
                logger.info("Leave request created: RequestID = {}", requestID);
                response.sendRedirect(request.getContextPath() + "/request/list?success=true");
            } else {
                request.setAttribute("error", "Không thể tạo đơn nghỉ phép. Vui lòng thử lại.");
                request.setAttribute("leaveTypes", leaveRequestService.getAllLeaveTypes());
                request.getRequestDispatcher("/views/request/create.jsp").forward(request, response);
            }
            
        } catch (Exception e) {
            logger.error("Error creating leave request", e);
            request.setAttribute("error", "Có lỗi xảy ra. Vui lòng thử lại.");
            request.setAttribute("leaveTypes", leaveRequestService.getAllLeaveTypes());
            request.getRequestDispatcher("/views/request/create.jsp").forward(request, response);
        }
    }
}
