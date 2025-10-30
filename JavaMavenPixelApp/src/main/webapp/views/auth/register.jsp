<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Đăng Ký - Leave Management System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/pixel-style.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/auth.css">
</head>
<body class="auth-page">
    <div class="pixel-background">
        <img src="${pageContext.request.contextPath}/images/login-background.gif" alt="Background">
    </div>
    
    <div class="auth-container visible">
        <a href="${pageContext.request.contextPath}/auth/login" class="close-btn">← Quay lại</a>
        
        <div class="auth-box pixel-box">
            <h1 class="pixel-title">Đăng Ký Tài Khoản</h1>
            
            <c:if test="${not empty error}">
                <div class="pixel-alert pixel-alert-danger fade-in">
                    ${error}
                </div>
            </c:if>
            
            <form action="${pageContext.request.contextPath}/auth/register" method="post" class="auth-form">
                <div class="form-group">
                    <label for="username" class="pixel-label">Tên đăng nhập *</label>
                    <input type="text" id="username" name="username" class="pixel-input" 
                           value="${employee.username}" required minlength="3"
                           placeholder="Tối thiểu 3 ký tự">
                </div>
                
                <div class="form-group">
                    <label for="email" class="pixel-label">Email *</label>
                    <input type="email" id="email" name="email" class="pixel-input" 
                           value="${employee.email}" required
                           placeholder="example@company.com">
                </div>
                
                <div class="form-row">
                    <div class="form-group">
                        <label for="password" class="pixel-label">Mật khẩu *</label>
                        <input type="password" id="password" name="password" class="pixel-input" 
                               required minlength="6" placeholder="Tối thiểu 6 ký tự">
                    </div>
                    
                    <div class="form-group">
                        <label for="confirmPassword" class="pixel-label">Xác nhận MK *</label>
                        <input type="password" id="confirmPassword" name="confirmPassword" 
                               class="pixel-input" required placeholder="Nhập lại mật khẩu">
                    </div>
                </div>
                
                <div class="form-group">
                    <label for="fullName" class="pixel-label">Họ và tên *</label>
                    <input type="text" id="fullName" name="fullName" class="pixel-input" 
                           value="${employee.fullName}" required
                           placeholder="Nguyễn Văn A">
                </div>
                
                <div class="form-row">
                    <div class="form-group">
                        <label for="phoneNumber" class="pixel-label">Số điện thoại</label>
                        <input type="tel" id="phoneNumber" name="phoneNumber" class="pixel-input" 
                               value="${employee.phoneNumber}" placeholder="0123456789">
                    </div>
                    
                    <div class="form-group">
                        <label for="gender" class="pixel-label">Giới tính</label>
                        <select id="gender" name="gender" class="pixel-select">
                            <option value="">Chọn giới tính</option>
                            <option value="Nam" ${employee.gender == 'Nam' ? 'selected' : ''}>Nam</option>
                            <option value="Nữ" ${employee.gender == 'Nữ' ? 'selected' : ''}>Nữ</option>
                            <option value="Khác" ${employee.gender == 'Khác' ? 'selected' : ''}>Khác</option>
                        </select>
                    </div>
                </div>
                
                <div class="form-group">
                    <label for="divisionId" class="pixel-label">Phòng ban *</label>
                    <select id="divisionId" name="divisionId" class="pixel-select" required>
                        <option value="">Chọn phòng ban</option>
                        <c:forEach items="${divisions}" var="division">
                            <option value="${division.divisionID}" 
                                    ${employee.divisionID == division.divisionID ? 'selected' : ''}>
                                ${division.divisionName}
                            </option>
                        </c:forEach>
                    </select>
                </div>
                
                <button type="submit" class="pixel-btn pixel-btn-primary pixel-btn-block">
                    Đăng ký
                </button>
            </form>
            
            <div class="auth-footer">
                <p>Đã có tài khoản? <a href="${pageContext.request.contextPath}/auth/login" class="pixel-link">Đăng nhập ngay</a></p>
            </div>
        </div>
    </div>
    
    <script src="${pageContext.request.contextPath}/js/auth.js"></script>
    <script>
        // Password confirmation validation
        document.querySelector('.auth-form').addEventListener('submit', function(e) {
            const password = document.getElementById('password').value;
            const confirmPassword = document.getElementById('confirmPassword').value;
            
            if (password !== confirmPassword) {
                e.preventDefault();
                alert('Mật khẩu xác nhận không khớp!');
                return false;
            }
        });
    </script>
</body>
</html>
