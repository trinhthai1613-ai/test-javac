package com.leavemgmt.servlet;
import com.leavemgmt.model.*;
import com.leavemgmt.service.*;
import com.leavemgmt.dao.*;
import com.leavemgmt.util.*;

import com.leavemgmt.model.LeaveReasonTemplate;
import com.leavemgmt.service.LeaveRequestService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

/**
 * API Servlet for leave type operations (AJAX)
 */
@WebServlet("/api/leavetype/*")
public class LeaveTypeAPIServlet extends HttpServlet {
    private LeaveRequestService leaveRequestService;
    
    @Override
    public void init() throws ServletException {
        leaveRequestService = new LeaveRequestService();
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        String pathInfo = request.getPathInfo();
        
        if (pathInfo != null && pathInfo.startsWith("/templates/")) {
            // Get reason templates for a leave type
            String leaveTypeIdStr = pathInfo.substring("/templates/".length());
            
            try {
                Integer leaveTypeID = Integer.parseInt(leaveTypeIdStr);
                List<LeaveReasonTemplate> templates = 
                    leaveRequestService.getReasonTemplates(leaveTypeID);
                
                JSONArray jsonArray = new JSONArray();
                for (LeaveReasonTemplate template : templates) {
                    JSONObject jsonObj = new JSONObject();
                    jsonObj.put("id", template.getTemplateID());
                    jsonObj.put("text", template.getReasonText());
                    jsonObj.put("description", template.getDescription());
                    jsonArray.put(jsonObj);
                }
                
                PrintWriter out = response.getWriter();
                out.print(jsonArray.toString());
                out.flush();
                
            } catch (NumberFormatException e) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                PrintWriter out = response.getWriter();
                out.print("{\"error\": \"Invalid leave type ID\"}");
                out.flush();
            }
        } else {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            PrintWriter out = response.getWriter();
            out.print("{\"error\": \"Endpoint not found\"}");
            out.flush();
        }
    }
}
