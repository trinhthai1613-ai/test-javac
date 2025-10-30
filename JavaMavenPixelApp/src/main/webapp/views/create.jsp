<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Tạo Đơn Nghỉ Phép - Leave Management System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/pixel-style.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/dashboard.css">
</head>
<body>
    <%@ include file="../common/navbar.jsp" %>
    
    <div class="main-container">
        <div class="content-wrapper">
            <h1 class="page-title fade-in">Tạo Đơn Xin Nghỉ Phép</h1>
            
            <c:if test="${not empty error}">
                <div class="pixel-alert pixel-alert-danger fade-in">
                    ${error}
                </div>
            </c:if>
            
            <div class="pixel-card slide-in">
                <form action="${pageContext.request.contextPath}/request/create" method="post" 
                      id="leaveRequestForm" class="leave-request-form">
                    
                    <div class="form-row">
                        <div class="form-group">
                            <label for="leaveTypeId" class="pixel-label">Loại nghỉ phép *</label>
                            <select id="leaveTypeId" name="leaveTypeId" class="pixel-select" required>
                                <option value="">Chọn loại nghỉ phép</option>
                                <c:forEach items="${leaveTypes}" var="type">
                                    <option value="${type.leaveTypeID}" 
                                            data-allow-custom="${type.allowCustomReason}">
                                        ${type.leaveTypeName}
                                    </option>
                                </c:forEach>
                            </select>
                        </div>
                    </div>
                    
                    <div class="form-row">
                        <div class="form-group">
                            <label for="startDate" class="pixel-label">Từ ngày *</label>
                            <input type="date" id="startDate" name="startDate" 
                                   class="pixel-input" required>
                        </div>
                        
                        <div class="form-group">
                            <label for="endDate" class="pixel-label">Đến ngày *</label>
                            <input type="date" id="endDate" name="endDate" 
                                   class="pixel-input" required>
                        </div>
                    </div>
                    
                    <div class="form-group">
                        <label for="reasonTemplateId" class="pixel-label">Lý do *</label>
                        <select id="reasonTemplateId" name="reasonTemplateId" class="pixel-select" required>
                            <option value="">-- Chọn loại nghỉ phép trước --</option>
                        </select>
                        <small class="pixel-text-muted">Chọn lý do từ danh sách hoặc chọn "Khác" để nhập lý do tùy chỉnh</small>
                    </div>
                    
                    <!-- Dynamic Custom Reason Field (Hidden by default) -->
                    <div id="customReasonContainer" class="form-group" style="display: none;">
                        <label for="customReason" class="pixel-label">Lý do tùy chỉnh *</label>
                        <textarea id="customReason" name="customReason" 
                                  class="pixel-textarea" rows="4"
                                  placeholder="Nhập lý do chi tiết..."></textarea>
                    </div>
                    
                    <div class="form-actions">
                        <button type="submit" class="pixel-btn pixel-btn-success">
                            Gửi đơn
                        </button>
                        <a href="${pageContext.request.contextPath}/request/list" 
                           class="pixel-btn pixel-btn-secondary">
                            Hủy
                        </a>
                    </div>
                </form>
            </div>
        </div>
    </div>
    
    <script>
        // Get context path for API calls
        const contextPath = '${pageContext.request.contextPath}';
        
        // Leave type change handler
        document.getElementById('leaveTypeId').addEventListener('change', function() {
            const leaveTypeId = this.value;
            const reasonSelect = document.getElementById('reasonTemplateId');
            const customReasonContainer = document.getElementById('customReasonContainer');
            const customReasonField = document.getElementById('customReason');
            
            // Reset reason select
            reasonSelect.innerHTML = '<option value="">Đang tải...</option>';
            customReasonContainer.style.display = 'none';
            customReasonField.value = '';
            customReasonField.required = false;
            
            if (!leaveTypeId) {
                reasonSelect.innerHTML = '<option value="">-- Chọn loại nghỉ phép trước --</option>';
                return;
            }
            
            // Get selected option's data
            const selectedOption = this.options[this.selectedIndex];
            const allowCustom = selectedOption.getAttribute('data-allow-custom') === 'true';
            
            // Fetch reason templates via AJAX
            fetch(contextPath + '/api/leavetype/templates/' + leaveTypeId)
                .then(response => response.json())
                .then(data => {
                    reasonSelect.innerHTML = '<option value="">Chọn lý do</option>';
                    
                    // Add templates
                    data.forEach(template => {
                        const option = document.createElement('option');
                        option.value = template.id;
                        option.textContent = template.text;
                        reasonSelect.appendChild(option);
                    });
                    
                    // Add "Other" option if custom reason is allowed
                    if (allowCustom) {
                        const otherOption = document.createElement('option');
                        otherOption.value = 'other';
                        otherOption.textContent = '--- Khác (Nhập lý do tùy chỉnh) ---';
                        reasonSelect.appendChild(otherOption);
                    }
                })
                .catch(error => {
                    console.error('Error loading templates:', error);
                    reasonSelect.innerHTML = '<option value="">Lỗi tải dữ liệu</option>';
                });
        });
        
        // Reason template change handler - CRITICAL FOR "OTHER" FUNCTIONALITY
        document.getElementById('reasonTemplateId').addEventListener('change', function() {
            const selectedValue = this.value;
            const customReasonContainer = document.getElementById('customReasonContainer');
            const customReasonField = document.getElementById('customReason');
            
            if (selectedValue === 'other') {
                // Show custom reason field with smooth animation
                customReasonContainer.style.display = 'block';
                customReasonContainer.classList.add('fade-in');
                customReasonField.required = true;
                
                // Focus on custom reason field after animation
                setTimeout(() => {
                    customReasonField.focus();
                }, 300);
            } else {
                // Hide custom reason field
                customReasonContainer.style.display = 'none';
                customReasonContainer.classList.remove('fade-in');
                customReasonField.required = false;
                customReasonField.value = '';
            }
        });
        
        // Form validation
        document.getElementById('leaveRequestForm').addEventListener('submit', function(e) {
            const startDate = new Date(document.getElementById('startDate').value);
            const endDate = new Date(document.getElementById('endDate').value);
            
            if (startDate > endDate) {
                e.preventDefault();
                alert('Ngày bắt đầu không thể sau ngày kết thúc!');
                return false;
            }
            
            const reasonValue = document.getElementById('reasonTemplateId').value;
            const customReason = document.getElementById('customReason').value.trim();
            
            if (reasonValue === 'other' && !customReason) {
                e.preventDefault();
                alert('Vui lòng nhập lý do tùy chỉnh!');
                return false;
            }
        });
        
        // Set minimum date to today
        const today = new Date().toISOString().split('T')[0];
        document.getElementById('startDate').setAttribute('min', today);
        document.getElementById('endDate').setAttribute('min', today);
        
        // Update end date minimum when start date changes
        document.getElementById('startDate').addEventListener('change', function() {
            document.getElementById('endDate').setAttribute('min', this.value);
        });
    </script>
</body>
</html>
