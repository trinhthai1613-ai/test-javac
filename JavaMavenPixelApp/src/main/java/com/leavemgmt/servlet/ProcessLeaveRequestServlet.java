package com.leavemgmt.servlet;
import com.leavemgmt.model.*;
import com.leavemgmt.service.*;
import com.leavemgmt.dao.*;
import com.leavemgmt.util.*;

import com.leavemgmt.model.Employee;
import com.leavemgmt.model.LeaveRequest;
import com.leavemgmt.service.LeaveRequestService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/**
 * Servlet for processing (approve/reject) leave requests
 */
@WebServlet("/request/process")
public class ProcessLeaveRequestServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(ProcessLeaveRequestServlet.class);
    private LeaveRequestService leaveRequestService;
    
    @Override
    public void init() throws ServletException {
        leaveRequestService = new LeaveRequestService();
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String requestIdStr = request.getParameter("id");
        
        if (requestIdStr == null) {
            response.sendRedirect(request.getContextPath() + "/request/list?view=team");
            return;
        }
        
        try {
            Integer requestID = Integer.parseInt(requestIdStr);
            LeaveRequest leaveRequest = leaveRequestService.getLeaveRequestDetails(requestID);
            
            if (leaveRequest == null) {
                response.sendRedirect(request.getContextPath() + "/request/list?view=team&error=notfound");
                return;
            }
            
            request.setAttribute("leaveRequest", leaveRequest);
            request.getRequestDispatcher("/views/request/process.jsp").forward(request, response);
            
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/request/list?view=team");
        }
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
            String requestIdStr = request.getParameter("requestId");
            String action = request.getParameter("action"); // "approve" or "reject"
            String processedNote = request.getParameter("processedNote");
            
            if (requestIdStr == null || action == null) {
                response.sendRedirect(request.getContextPath() + "/request/list?view=team&error=invalid");
                return;
            }
            
            Integer requestID = Integer.parseInt(requestIdStr);
            
            // Validate permission
            LeaveRequest leaveRequest = leaveRequestService.getLeaveRequestDetails(requestID);
            if (leaveRequest == null) {
                response.sendRedirect(request.getContextPath() + "/request/list?view=team&error=notfound");
                return;
            }
            
            if (!leaveRequestService.canProcessRequest(currentUser, leaveRequest)) {
                response.sendRedirect(request.getContextPath() + "/request/list?view=team&error=permission");
                return;
            }
            
            // Process the request
            String dbAction = "approve".equalsIgnoreCase(action) ? "APPROVE" : "REJECT";
            boolean success = leaveRequestService.processLeaveRequest(
                requestID,
                currentUser.getEmployeeID(),
                dbAction,
                processedNote
            );
            
            if (success) {
                logger.info("Leave request {} by user {}", dbAction, currentUser.getUsername());
                response.sendRedirect(request.getContextPath() + 
                    "/request/list?view=team&success=processed");
            } else {
                response.sendRedirect(request.getContextPath() + 
                    "/request/list?view=team&error=processing");
            }
            
        } catch (Exception e) {
            logger.error("Error processing leave request", e);
            response.sendRedirect(request.getContextPath() + 
                "/request/list?view=team&error=exception");
        }
    }
}
