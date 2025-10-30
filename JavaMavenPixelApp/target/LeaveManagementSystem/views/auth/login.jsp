<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Đăng Nhập - Leave Management System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/pixel-style.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/auth.css">
</head>
<body class="auth-page">
    <!-- Pixel Art Background -->
    <div class="pixel-background">
        <img src="${pageContext.request.contextPath}/images/login-background.gif" alt="Background">
    </div>
    
    <!-- Initial Buttons (shown by default) -->
    <div id="initial-buttons" class="initial-buttons visible">
        <button type="button" class="pixel-btn pixel-btn-primary" onclick="showLoginForm()">
            Đăng nhập
        </button>
        <button type="button" class="pixel-btn pixel-btn-secondary" onclick="showRegisterRedirect()">
            Đăng ký
        </button>
    </div>
    
    <!-- Login Form Container (hidden by default) -->
    <div id="login-container" class="auth-container">
        <button type="button" class="close-btn" onclick="hideForm()">✕</button>
        
        <div class="auth-box pixel-box">
            <h1 class="pixel-title">Đăng Nhập</h1>
            
            <c:if test="${not empty error}">
                <div class="pixel-alert pixel-alert-danger fade-in">
                    ${error}
                </div>
            </c:if>
            
            <c:if test="${not empty success}">
                <div class="pixel-alert pixel-alert-success fade-in">
                    ${success}
                </div>
            </c:if>
            
            <form action="${pageContext.request.contextPath}/auth/login" method="post" class="auth-form">
                <div class="form-group">
                    <label for="username" class="pixel-label">Tên đăng nhập</label>
                    <input type="text" 
                           id="username" 
                           name="username" 
                           class="pixel-input" 
                           value="${username}"
                           required 
                           autocomplete="username"
                           placeholder="Nhập tên đăng nhập">
                </div>
                
                <div class="form-group">
                    <label for="password" class="pixel-label">Mật khẩu</label>
                    <input type="password" 
                           id="password" 
                           name="password" 
                           class="pixel-input" 
                           required 
                           autocomplete="current-password"
                           placeholder="Nhập mật khẩu">
                </div>
                
                <button type="submit" class="pixel-btn pixel-btn-primary pixel-btn-block">
                    Đăng nhập
                </button>
            </form>
            
            <div class="auth-footer">
                <p>Chưa có tài khoản? <a href="#" onclick="goToRegister(event)" class="pixel-link">Đăng ký ngay</a></p>
            </div>
        </div>
    </div>
    
    <!-- Register Redirect Container (hidden by default) -->
    <div id="register-container" class="auth-container">
        <button type="button" class="close-btn" onclick="hideForm()">✕</button>
        
        <div class="auth-box pixel-box">
            <h1 class="pixel-title">Đăng Ký</h1>
            <p class="pixel-text">Bạn sẽ được chuyển đến trang đăng ký...</p>
            <a href="${pageContext.request.contextPath}/auth/register" class="pixel-btn pixel-btn-primary pixel-btn-block">
                Đến trang đăng ký
            </a>
        </div>
    </div>
    
    <script src="${pageContext.request.contextPath}/js/auth.js"></script>
</body>
</html>
