/* ==========================================
   AUTHENTICATION PAGE JAVASCRIPT
   Smooth Animations and Form Management
   ========================================== */

// Wait for DOM to be fully loaded
document.addEventListener('DOMContentLoaded', function() {
    // Show initial buttons after a short delay
    setTimeout(() => {
        const initialButtons = document.getElementById('initial-buttons');
        if (initialButtons) {
            initialButtons.classList.add('visible');
        }
    }, 500);
    
    // If there's an error or success message, show the appropriate form automatically
    const loginContainer = document.getElementById('login-container');
    if (loginContainer) {
        const hasError = loginContainer.querySelector('.pixel-alert-danger');
        const hasSuccess = loginContainer.querySelector('.pixel-alert-success');
        
        if (hasError || hasSuccess) {
            showLoginForm();
        }
    }
});

/**
 * Show login form with smooth animation
 */
function showLoginForm() {
    // Hide initial buttons
    const initialButtons = document.getElementById('initial-buttons');
    if (initialButtons) {
        initialButtons.classList.remove('visible');
    }
    
    // Hide register container if visible
    const registerContainer = document.getElementById('register-container');
    if (registerContainer) {
        registerContainer.classList.remove('visible');
    }
    
    // Show login container with delay for smooth transition
    setTimeout(() => {
        const loginContainer = document.getElementById('login-container');
        if (loginContainer) {
            loginContainer.classList.add('visible');
            
            // Focus on username field
            const usernameField = document.getElementById('username');
            if (usernameField) {
                setTimeout(() => usernameField.focus(), 300);
            }
        }
    }, 300);
}

/**
 * Show register redirect with smooth animation
 */
function showRegisterRedirect() {
    // Hide initial buttons
    const initialButtons = document.getElementById('initial-buttons');
    if (initialButtons) {
        initialButtons.classList.remove('visible');
    }
    
    // Hide login container if visible
    const loginContainer = document.getElementById('login-container');
    if (loginContainer) {
        loginContainer.classList.remove('visible');
    }
    
    // Show register container with delay for smooth transition
    setTimeout(() => {
        const registerContainer = document.getElementById('register-container');
        if (registerContainer) {
            registerContainer.classList.add('visible');
        }
    }, 300);
}

/**
 * Hide all forms and show initial buttons
 */
function hideForm() {
    // Hide all containers
    const loginContainer = document.getElementById('login-container');
    const registerContainer = document.getElementById('register-container');
    
    if (loginContainer) {
        loginContainer.classList.remove('visible');
    }
    
    if (registerContainer) {
        registerContainer.classList.remove('visible');
    }
    
    // Show initial buttons with delay
    setTimeout(() => {
        const initialButtons = document.getElementById('initial-buttons');
        if (initialButtons) {
            initialButtons.classList.add('visible');
        }
    }, 300);
}

/**
 * Go to register page (prevent default link behavior)
 */
function goToRegister(event) {
    if (event) {
        event.preventDefault();
    }
    
    // Get the context path
    const contextPath = window.location.pathname.substring(0, window.location.pathname.indexOf('/', 1));
    
    // Redirect to register page
    window.location.href = contextPath + '/auth/register';
}

/**
 * Validate login form before submission
 */
function validateLoginForm(form) {
    const username = form.username.value.trim();
    const password = form.password.value.trim();
    
    if (!username) {
        showError('Vui lòng nhập tên đăng nhập');
        return false;
    }
    
    if (!password) {
        showError('Vui lòng nhập mật khẩu');
        return false;
    }
    
    return true;
}

/**
 * Show error message
 */
function showError(message) {
    // Create alert if doesn't exist
    const form = document.querySelector('.auth-form');
    if (form) {
        let alert = form.querySelector('.pixel-alert-danger');
        if (!alert) {
            alert = document.createElement('div');
            alert.className = 'pixel-alert pixel-alert-danger';
            form.insertBefore(alert, form.firstChild);
        }
        alert.textContent = message;
        alert.style.animation = 'none';
        setTimeout(() => {
            alert.style.animation = 'bounceIn 0.5s ease';
        }, 10);
    }
}

/**
 * Add loading state to form
 */
function addLoadingState(form) {
    form.classList.add('loading');
}

/**
 * Remove loading state from form
 */
function removeLoadingState(form) {
    form.classList.remove('loading');
}

// Add form submission handler
const authForms = document.querySelectorAll('.auth-form');
authForms.forEach(form => {
    form.addEventListener('submit', function(e) {
        // Add loading state
        addLoadingState(form);
        
        // Form will submit normally
        // Loading state will be visible until page reloads
    });
});

// Smooth scroll behavior
document.querySelectorAll('a[href^="#"]').forEach(anchor => {
    anchor.addEventListener('click', function (e) {
        e.preventDefault();
        const target = document.querySelector(this.getAttribute('href'));
        if (target) {
            target.scrollIntoView({
                behavior: 'smooth',
                block: 'start'
            });
        }
    });
});

// Add ripple effect to buttons
document.querySelectorAll('.pixel-btn').forEach(button => {
    button.addEventListener('click', function(e) {
        const ripple = document.createElement('span');
        ripple.classList.add('ripple');
        this.appendChild(ripple);
        
        const rect = this.getBoundingClientRect();
        const size = Math.max(rect.width, rect.height);
        const x = e.clientX - rect.left - size / 2;
        const y = e.clientY - rect.top - size / 2;
        
        ripple.style.width = ripple.style.height = size + 'px';
        ripple.style.left = x + 'px';
        ripple.style.top = y + 'px';
        
        setTimeout(() => {
            ripple.remove();
        }, 600);
    });
});

// Add input focus effects
document.querySelectorAll('.pixel-input, .pixel-select, .pixel-textarea').forEach(input => {
    input.addEventListener('focus', function() {
        this.parentElement.classList.add('focused');
    });
    
    input.addEventListener('blur', function() {
        this.parentElement.classList.remove('focused');
    });
});
