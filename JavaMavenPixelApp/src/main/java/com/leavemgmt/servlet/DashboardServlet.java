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
 * Servlet for dashboard/home page
 */
@WebServlet("/dashboard/home")
public class DashboardServlet extends HttpServlet {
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
        
        // Get recent leave requests for current user
        List<LeaveRequest> myRequests = leaveRequestService.getMyLeaveRequests(
            currentUser.getEmployeeID(), null
        );
        
        // Limit to 5 most recent
        if (myRequests.size() > 5) {
            myRequests = myRequests.subList(0, 5);
        }
        
        request.setAttribute("recentRequests", myRequests);
        
        // If user is a manager, get pending requests to approve
        if (currentUser.hasRole("MANAGER") || currentUser.hasRole("DIVISION_LEADER") || 
            currentUser.hasRole("CEO")) {
            List<LeaveRequest> pendingRequests = leaveRequestService.getPendingRequests(
                currentUser.getEmployeeID()
            );
            request.setAttribute("pendingRequests", pendingRequests);
        }
        
        request.getRequestDispatcher("/views/dashboard/home.jsp").forward(request, response);
    }
}
