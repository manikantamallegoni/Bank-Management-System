/**
 * Core Application Logic & API Helpers
 */

const API_BASE_URL = 'http://localhost:8080/api';

const App = {
    // API Helpers
    fetch: async (endpoint, options = {}) => {
        const url = `${API_BASE_URL}${endpoint}`;
        const token = localStorage.getItem('token');
        
        const defaultOptions = {
            headers: {
                'Content-Type': 'application/json',
                ...(token ? { 'Authorization': `Bearer ${token}` } : {})
            },
        };

        try {
            const response = await fetch(url, { ...defaultOptions, ...options });
            
            if (response.status === 401) {
                // Unauthorized - clear token and redirect to login
                localStorage.removeItem('token');
                window.location.href = 'login.html';
                return;
            }

            if (!response.ok) {
                const error = await response.json();
                throw new Error(error.message || 'Something went wrong');
            }
            // Some endpoints might return empty body (like 204)
            const contentType = response.headers.get('content-type');
            if (contentType && contentType.includes('application/json')) {
                return await response.json();
            }
            return null;
        } catch (error) {
            App.showToast(error.message, 'error');
            throw error;
        }
    },

    // UI Helpers
    showToast: (message, type = 'info') => {
        const container = document.getElementById('toast-container') || App.createToastContainer();
        const toast = document.createElement('div');
        toast.className = `toast toast-${type}`;
        
        const icon = type === 'success' ? 'check-circle' : type === 'error' ? 'alert-circle' : 'info';
        
        toast.innerHTML = `
            <i data-lucide="${icon}" class="w-5 h-5 mr-3"></i>
            <span class="font-medium">${message}</span>
        `;
        
        container.appendChild(toast);
        lucide.createIcons();

        setTimeout(() => {
            toast.style.opacity = '0';
            toast.style.transform = 'translateY(10px)';
            toast.style.transition = 'all 0.3s ease-out';
            setTimeout(() => toast.remove(), 300);
        }, 4000);
    },

    createToastContainer: () => {
        const container = document.createElement('div');
        container.id = 'toast-container';
        document.body.appendChild(container);
        return container;
    },

    formatCurrency: (amount) => {
        return new Intl.NumberFormat('en-US', {
            style: 'currency',
            currency: 'USD',
        }).format(amount);
    },

    formatDate: (dateString) => {
        const options = { year: 'numeric', month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit' };
        return new Date(dateString).toLocaleDateString(undefined, options);
    },

    setLoading: (elementId, isLoading) => {
        const el = document.getElementById(elementId);
        if (!el) return;
        if (isLoading) {
            el.dataset.oldContent = el.innerHTML;
            el.innerHTML = `<div class="animate-spin rounded-full h-5 w-5 border-b-2 border-white mx-auto"></div>`;
            el.disabled = true;
        } else {
            el.innerHTML = el.dataset.oldContent;
            el.disabled = false;
        }
    },

    // Auth Helpers
    logout: () => {
        localStorage.removeItem('token');
        localStorage.removeItem('user');
        window.location.href = 'login.html';
    },

    checkAuth: () => {
        const token = localStorage.getItem('token');
        const isAuthPage = window.location.pathname.includes('login.html') || 
                          window.location.pathname.includes('register.html') ||
                          window.location.pathname.includes('admin-login.html');
        
        if (!token && !isAuthPage) {
            window.location.href = 'login.html';
        } else if (token && isAuthPage) {
            window.location.href = 'index.html';
        }
    },

    populateUserInfo: () => {
        const userStr = localStorage.getItem('user');
        if (userStr) {
            const user = JSON.parse(userStr);
            const nameEls = document.querySelectorAll('.user-name');
            nameEls.forEach(el => {
                if (el.tagName === 'H1') {
                    el.textContent = `Welcome back, ${user.name || 'User'}!`;
                } else {
                    el.textContent = user.name || user.email;
                }
            });
            
            const emailEls = document.querySelectorAll('.user-email');
            emailEls.forEach(el => el.textContent = user.email);
        }
    }
};

// Immediate auth check
App.checkAuth();

// Initialize common UI elements
document.addEventListener('DOMContentLoaded', () => {
    lucide.createIcons();
    App.populateUserInfo();
    
    // Mobile menu toggle
    const mobileMenuBtn = document.getElementById('mobile-menu-btn');
    const sidebar = document.getElementById('sidebar');
    if (mobileMenuBtn && sidebar) {
        mobileMenuBtn.addEventListener('click', () => {
            sidebar.classList.toggle('-translate-x-full');
        });
    }
});
