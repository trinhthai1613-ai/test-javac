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

import java.io.IOException;
import java.util.List;

/**
 * Servlet for listing leave requests
 */
@WebServlet("/request/list")
public class LeaveRequestListServlet extends HttpServlet {
    private LeaveRequestService leaveRequestService;
    
    @Override
    public void init() throws ServletException {
        leaveRequestService = new LeaveRequestService();
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        HttpSession session = request.getSession();
        Employee currentUser = (Employee) session.getAttribute("currentUser");
        
        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return;
        }
        
        String status = request.getParameter("status");
        String view = request.getParameter("view"); // "my" or "team"
        
        List<LeaveRequest> requests;
        
        // Check if user wants to see team requests (if they're a manager)
        if ("team".equals(view) && (currentUser.hasRole("MANAGER") || 
            currentUser.hasRole("DIVISION_LEADER") || currentUser.hasRole("CEO"))) {
            requests = leaveRequestService.getTeamLeaveRequests(
                currentUser.getEmployeeID(), status
            );
            request.setAttribute("viewMode", "team");
        } else {
            // Show only user's own requests
            requests = leaveRequestService.getMyLeaveRequests(
                currentUser.getEmployeeID(), status
            );
            request.setAttribute("viewMode", "my");
        }
        
        request.setAttribute("requests", requests);
        request.setAttribute("selectedStatus", status);
        
        request.getRequestDispatcher("/views/request/list.jsp").forward(request, response);
    }
}
