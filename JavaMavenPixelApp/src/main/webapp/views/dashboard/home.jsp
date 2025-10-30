<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Trang Chủ - Leave Management System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/pixel-style.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/dashboard.css">
</head>
<body>
    <%@ include file="../common/navbar.jsp" %>
    
    <div class="main-container">
        <div class="content-wrapper">
            <h1 class="page-title fade-in">Xin chào, ${currentUser.fullName}!</h1>
            
            <!-- Stats Cards -->
            <div class="stats-grid slide-in">
                <div class="stat-card">
                    <div class="stat-label">Chức vụ</div>
                    <div class="stat-value">${currentUser.roles[0].roleName}</div>
                </div>
                
                <div class="stat-card">
                    <div class="stat-label">Phòng ban</div>
                    <div class="stat-value">${currentUser.division.divisionName}</div>
                </div>
                
                <div class="stat-card">
                    <div class="stat-label">Đơn gần đây</div>
                    <div class="stat-value">${recentRequests.size()}</div>
                </div>
            </div>
            
            <!-- Quick Actions -->
            <div class="pixel-card slide-in">
                <h2>Thao tác nhanh</h2>
                <div class="form-actions" style="justify-content: flex-start; margin-top: 16px;">
                    <a href="${pageContext.request.contextPath}/request/create" 
                       class="pixel-btn pixel-btn-primary">
                        ✚ Tạo đơn nghỉ phép
                    </a>
                    <a href="${pageContext.request.contextPath}/request/list" 
                       class="pixel-btn pixel-btn-secondary">
                        📋 Xem đơn của tôi
                    </a>
                </div>
            </div>
            
            <!-- Recent Requests -->
            <div class="pixel-card slide-in-right" style="margin-top: 20px;">
                <h2>Đơn xin nghỉ gần đây</h2>
                
                <c:choose>
                    <c:when test="${empty recentRequests}">
                        <div class="empty-state">
                            <div class="empty-state-icon">📭</div>
                            <div class="empty-state-text">
                                Bạn chưa có đơn xin nghỉ phép nào
                            </div>
                            <a href="${pageContext.request.contextPath}/request/create" 
                               class="pixel-btn pixel-btn-primary">
                                Tạo đơn mới
                            </a>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="request-list" style="margin-top: 16px;">
                            <c:forEach items="${recentRequests}" var="request">
                                <div class="request-item">
                                    <div class="request-header">
                                        <div class="request-title">
                                            ${request.leaveType.leaveTypeName}
                                        </div>
                                        <span class="pixel-badge ${request.statusBadgeClass}">
                                            ${request.status}
                                        </span>
                                    </div>
                                    <div class="request-body">
                                        <strong>Lý do:</strong> ${request.reason}
                                    </div>
                                    <div class="request-info">
                                        <span class="request-info-item">
                                            📅 ${request.startDate} → ${request.endDate}
                                        </span>
                                        <span class="request-info-item">
                                            ⏱️ ${request.totalDays} ngày
                                        </span>
                                        <span class="request-info-item">
                                            🕒 ${request.createdAt}
                                        </span>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                        <div style="text-align: center; margin-top: 20px;">
                            <a href="${pageContext.request.contextPath}/request/list" 
                               class="pixel-link">
                                Xem tất cả đơn →
                            </a>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
            
            <!-- Pending Requests (for managers) -->
            <c:if test="${not empty pendingRequests}">
                <div class="pixel-card slide-in" style="margin-top: 20px;">
                    <h2>Đơn chờ phê duyệt</h2>
                    <div class="request-list" style="margin-top: 16px;">
                        <c:forEach items="${pendingRequests}" var="request" end="2">
                            <div class="request-item">
                                <div class="request-header">
                                    <div class="request-title">
                                        ${request.employee.fullName} - ${request.leaveType.leaveTypeName}
                                    </div>
                                    <span class="pixel-badge badge-warning">
                                        Chờ duyệt
                                    </span>
                                </div>
                                <div class="request-body">
                                    <strong>Lý do:</strong> ${request.reason}
                                </div>
                                <div class="request-info">
                                    <span class="request-info-item">
                                        📅 ${request.startDate} → ${request.endDate}
                                    </span>
                                    <span class="request-info-item">
                                        ⏱️ ${request.totalDays} ngày
                                    </span>
                                </div>
                                <div style="margin-top: 12px;">
                                    <a href="${pageContext.request.contextPath}/request/process?id=${request.requestID}" 
                                       class="pixel-btn pixel-btn-primary pixel-btn-sm">
                                        Xét duyệt
                                    </a>
                                </div>
                            </div>
                        </c:forEach>
                    </div>
                    <div style="text-align: center; margin-top: 20px;">
                        <a href="${pageContext.request.contextPath}/request/list?view=team&status=InProgress" 
                           class="pixel-link">
                            Xem tất cả (${pendingRequests.size()}) →
                        </a>
                    </div>
                </div>
            </c:if>
        </div>
    </div>
</body>
</html>
