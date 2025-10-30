package com.leavemgmt.servlet;
import com.leavemgmt.model.*;
import com.leavemgmt.service.*;
import com.leavemgmt.dao.*;
import com.leavemgmt.util.*;

import com.leavemgmt.model.AgendaItem;
import com.leavemgmt.model.Employee;
import com.leavemgmt.service.LeaveRequestService;
import com.leavemgmt.util.DateUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Servlet for division agenda (calendar view of employee leaves)
 */
@WebServlet("/agenda/view")
public class AgendaServlet extends HttpServlet {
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
        
        // Check if user has permission to view agenda
        if (!currentUser.hasRole("DIVISION_LEADER") && !currentUser.hasRole("CEO") && 
            !currentUser.hasRole("MANAGER")) {
            response.sendRedirect(request.getContextPath() + "/dashboard/home?error=permission");
            return;
        }
        
        // Get date range parameters (default to current month)
        String startDateStr = request.getParameter("startDate");
        String endDateStr = request.getParameter("endDate");
        
        LocalDate startDate;
        LocalDate endDate;
        
        if (startDateStr != null && endDateStr != null) {
            startDate = DateUtil.parseDate(startDateStr);
            endDate = DateUtil.parseDate(endDateStr);
        } else {
            // Default to current month
            YearMonth currentMonth = YearMonth.now();
            startDate = currentMonth.atDay(1);
            endDate = currentMonth.atEndOfMonth();
        }
        
        // Get agenda data
        Integer divisionID = currentUser.getDivisionID();
        List<AgendaItem> agendaItems = leaveRequestService.getDivisionAgenda(
            divisionID, startDate, endDate
        );
        
        // Organize data for display
        // Group by employee
        Map<Integer, List<AgendaItem>> agendaByEmployee = agendaItems.stream()
            .collect(Collectors.groupingBy(AgendaItem::getEmployeeID));
        
        // Get unique employees
        Set<String> employees = new LinkedHashSet<>();
        for (AgendaItem item : agendaItems) {
            employees.add(item.getEmployeeName());
        }
        
        // Generate date range for table headers
        List<LocalDate> dateRange = new ArrayList<>();
        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            dateRange.add(current);
            current = current.plusDays(1);
        }
        
        request.setAttribute("agendaItems", agendaItems);
        request.setAttribute("agendaByEmployee", agendaByEmployee);
        request.setAttribute("employees", employees);
        request.setAttribute("dateRange", dateRange);
        request.setAttribute("startDate", startDate);
        request.setAttribute("endDate", endDate);
        
        request.getRequestDispatcher("/views/agenda/view.jsp").forward(request, response);
    }
}
