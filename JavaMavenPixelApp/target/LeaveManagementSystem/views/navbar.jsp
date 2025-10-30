<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<nav class="pixel-navbar">
    <div class="navbar-container">
        <div class="navbar-brand">
            <a href="${pageContext.request.contextPath}/dashboard/home">
                🎮 Leave Mgmt System
            </a>
        </div>
        
        <div class="navbar-menu">
            <a href="${pageContext.request.contextPath}/dashboard/home" 
               class="nav-item ${pageContext.request.requestURI.contains('/dashboard/') ? 'active' : ''}">
                Trang chủ
            </a>
            
            <a href="${pageContext.request.contextPath}/request/create" 
               class="nav-item ${pageContext.request.requestURI.contains('/request/create') ? 'active' : ''}">
                Tạo đơn
            </a>
            
            <a href="${pageContext.request.contextPath}/request/list" 
               class="nav-item ${pageContext.request.requestURI.contains('/request/list') ? 'active' : ''}">
                Đơn của tôi
            </a>
            
            <c:if test="${currentUser.hasRole('MANAGER') or currentUser.hasRole('DIVISION_LEADER') or currentUser.hasRole('CEO')}">
                <a href="${pageContext.request.contextPath}/request/list?view=team" 
                   class="nav-item">
                    Phê duyệt
                </a>
                
                <a href="${pageContext.request.contextPath}/agenda/view" 
                   class="nav-item ${pageContext.request.requestURI.contains('/agenda/') ? 'active' : ''}">
                    Lịch phòng ban
                </a>
            </c:if>
        </div>
        
        <div class="navbar-user">
            <span class="user-name">👤 ${currentUser.fullName}</span>
            <a href="${pageContext.request.contextPath}/auth/logout" 
               class="pixel-btn pixel-btn-danger pixel-btn-sm">
                Đăng xuất
            </a>
        </div>
    </div>
</nav>

<style>
.pixel-navbar {
    background: var(--pixel-dark);
    border-bottom: 4px solid var(--pixel-primary);
    padding: 16px 0;
    position: sticky;
    top: 0;
    z-index: 1000;
}

.navbar-container {
    max-width: 1200px;
    margin: 0 auto;
    padding: 0 20px;
    display: flex;
    align-items: center;
    justify-content: space-between;
    flex-wrap: wrap;
    gap: 16px;
}

.navbar-brand a {
    font-size: 14px;
    color: var(--pixel-primary);
    text-decoration: none;
    font-weight: bold;
}

.navbar-menu {
    display: flex;
    gap: 16px;
    flex: 1;
    justify-content: center;
}

.nav-item {
    color: var(--pixel-light);
    text-decoration: none;
    padding: 8px 16px;
    border: 2px solid transparent;
    transition: all 0.3s ease;
    font-size: 10px;
}

.nav-item:hover,
.nav-item.active {
    border-color: var(--pixel-primary);
    color: var(--pixel-primary);
}

.navbar-user {
    display: flex;
    align-items: center;
    gap: 12px;
}

.user-name {
    color: var(--pixel-light);
    font-size: 9px;
}

.pixel-btn-sm {
    padding: 6px 12px;
    font-size: 8px;
}

@media (max-width: 768px) {
    .navbar-container {
        flex-direction: column;
    }
    
    .navbar-menu {
        width: 100%;
        flex-direction: column;
        align-items: center;
    }
    
    .navbar-user {
        width: 100%;
        justify-content: center;
    }
}
</style>
