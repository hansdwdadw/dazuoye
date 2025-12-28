// 智能图书管理系统 - 主JavaScript文件

// 页面加载完成后执行
document.addEventListener('DOMContentLoaded', function() {
    // 初始化轮播图
    initCarousel();
    
    // 初始化表单验证
    initFormValidation();
    
    // 初始化搜索功能
    initSearch();
    
    // 初始化工具提示
    initTooltips();
});

// 初始化轮播图
function initCarousel() {
    const carousel = document.querySelector('#mainCarousel');
    if (carousel) {
        // Bootstrap轮播图自动初始化
        const carouselElement = new bootstrap.Carousel(carousel, {
            interval: 3000,
            wrap: true
        });
    }
}

// 初始化表单验证
function initFormValidation() {
    const forms = document.querySelectorAll('.needs-validation');
    
    Array.from(forms).forEach(form => {
        form.addEventListener('submit', function(event) {
            if (!form.checkValidity()) {
                event.preventDefault();
                event.stopPropagation();
            }
            form.classList.add('was-validated');
        }, false);
    });
}

// 初始化搜索功能
function initSearch() {
    const searchForm = document.querySelector('#searchForm');
    if (searchForm) {
        searchForm.addEventListener('submit', function(e) {
            e.preventDefault();
            const keyword = document.querySelector('#searchKeyword').value.trim();
            if (keyword) {
                // 跳转到图书列表页并传递搜索关键词
                window.location.href = `pages/book/bookList.html?keyword=${encodeURIComponent(keyword)}`;
            }
        });
    }
}

// 初始化工具提示
function initTooltips() {
    const tooltipTriggerList = [].slice.call(document.querySelectorAll('[data-bs-toggle="tooltip"]'));
    tooltipTriggerList.map(function (tooltipTriggerEl) {
        return new bootstrap.Tooltip(tooltipTriggerEl);
    });
}

// 显示提示消息
function showAlert(message, type = 'info') {
    const alertDiv = document.createElement('div');
    alertDiv.className = `alert alert-${type} alert-dismissible fade show`;
    alertDiv.innerHTML = `
        ${message}
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    `;
    
    const container = document.querySelector('.main-content') || document.body;
    container.insertBefore(alertDiv, container.firstChild);
    
    // 3秒后自动关闭
    setTimeout(() => {
        alertDiv.remove();
    }, 3000);
}

// 确认对话框
function confirmAction(message, callback) {
    if (confirm(message)) {
        callback();
    }
}

// 格式化日期
function formatDate(dateString) {
    if (!dateString) return '';
    const date = new Date(dateString);
    return date.toLocaleDateString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit'
    });
}

// 格式化日期时间
function formatDateTime(dateString) {
    if (!dateString) return '';
    const date = new Date(dateString);
    return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
    });
}

// 计算剩余天数
function getRemainingDays(dueDate) {
    if (!dueDate) return 0;
    const today = new Date();
    const due = new Date(dueDate);
    const diffTime = due - today;
    const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24));
    return diffDays;
}

// 获取状态颜色类
function getStatusClass(status) {
    const statusMap = {
        'borrowed': 'status-borrowed',
        'returned': 'status-returned',
        'overdue': 'status-overdue'
    };
    return statusMap[status] || 'status-borrowed';
}

// 获取状态文本
function getStatusText(status) {
    const statusMap = {
        'borrowed': '借阅中',
        'returned': '已归还',
        'overdue': '已逾期'
    };
    return statusMap[status] || status;
}

// AJAX请求封装
function ajaxRequest(url, method = 'GET', data = null) {
    return new Promise((resolve, reject) => {
        const xhr = new XMLHttpRequest();
        xhr.open(method, url, true);
        xhr.setRequestHeader('Content-Type', 'application/json');
        
        xhr.onload = function() {
            if (xhr.status >= 200 && xhr.status < 300) {
                try {
                    const response = JSON.parse(xhr.responseText);
                    resolve(response);
                } catch (e) {
                    resolve(xhr.responseText);
                }
            } else {
                reject(new Error('请求失败: ' + xhr.status));
            }
        };
        
        xhr.onerror = function() {
            reject(new Error('网络错误'));
        };
        
        if (data) {
            xhr.send(JSON.stringify(data));
        } else {
            xhr.send();
        }
    });
}

// 检查用户名是否可用
function checkUsername(username) {
    if (!username || username.length < 4) {
        return Promise.resolve({ available: false, message: '用户名至少4个字符' });
    }
    
    // 这里应该调用后端API
    // return ajaxRequest(`/user/checkUsername?username=${username}`);
    
    // 模拟检查
    return Promise.resolve({ available: true });
}

// 验证表单字段
function validateField(field, rules) {
    const value = field.value.trim();
    const errors = [];
    
    if (rules.required && !value) {
        errors.push('此字段为必填项');
    }
    
    if (rules.minLength && value.length < rules.minLength) {
        errors.push(`至少需要${rules.minLength}个字符`);
    }
    
    if (rules.maxLength && value.length > rules.maxLength) {
        errors.push(`最多${rules.maxLength}个字符`);
    }
    
    if (rules.pattern && !rules.pattern.test(value)) {
        errors.push(rules.message || '格式不正确');
    }
    
    return errors;
}

// 显示字段错误
function showFieldError(field, errors) {
    const feedback = field.parentElement.querySelector('.invalid-feedback');
    if (feedback) {
        feedback.textContent = errors.join(', ');
    }
    field.classList.add('is-invalid');
}

// 清除字段错误
function clearFieldError(field) {
    field.classList.remove('is-invalid');
}

// 图书相关函数
const BookUtils = {
    // 获取图书封面（如果没有则使用默认图片）
    getBookCover: function(coverImage) {
        return coverImage || 'images/default-book-cover.svg';
    },
    
    // 获取库存状态
    getStockStatus: function(availableCount) {
        return availableCount > 0 ? '可借' : '已借完';
    },
    
    // 获取库存状态类
    getStockClass: function(availableCount) {
        return availableCount > 0 ? 'stock-available' : 'stock-unavailable';
    }
};

// 用户相关函数
const UserUtils = {
    // 检查是否登录
    isLoggedIn: function() {
        // 这里应该检查session或localStorage
        return localStorage.getItem('user') !== null;
    },
    
    // 获取当前用户
    getCurrentUser: function() {
        const userStr = localStorage.getItem('user');
        return userStr ? JSON.parse(userStr) : null;
    },
    
    // 检查是否为管理员
    isAdmin: function() {
        const user = this.getCurrentUser();
        return user && user.role === 'admin';
    },
    
    // 登出
    logout: function() {
        localStorage.removeItem('user');
        window.location.href = 'pages/user/login.html';
    }
};

// 分页相关函数
const PaginationUtils = {
    // 创建分页HTML
    createPagination: function(currentPage, totalPages, baseUrl) {
        let html = '<nav><ul class="pagination">';
        
        // 上一页
        if (currentPage > 1) {
            html += `<li class="page-item"><a class="page-link" href="${baseUrl}?page=${currentPage - 1}">上一页</a></li>`;
        }
        
        // 页码
        const startPage = Math.max(1, currentPage - 2);
        const endPage = Math.min(totalPages, currentPage + 2);
        
        if (startPage > 1) {
            html += `<li class="page-item"><a class="page-link" href="${baseUrl}?page=1">1</a></li>`;
            if (startPage > 2) {
                html += '<li class="page-item disabled"><span class="page-link">...</span></li>';
            }
        }
        
        for (let i = startPage; i <= endPage; i++) {
            if (i === currentPage) {
                html += `<li class="page-item active"><span class="page-link">${i}</span></li>`;
            } else {
                html += `<li class="page-item"><a class="page-link" href="${baseUrl}?page=${i}">${i}</a></li>`;
            }
        }
        
        if (endPage < totalPages) {
            if (endPage < totalPages - 1) {
                html += '<li class="page-item disabled"><span class="page-link">...</span></li>';
            }
            html += `<li class="page-item"><a class="page-link" href="${baseUrl}?page=${totalPages}">${totalPages}</a></li>`;
        }
        
        // 下一页
        if (currentPage < totalPages) {
            html += `<li class="page-item"><a class="page-link" href="${baseUrl}?page=${currentPage + 1}">下一页</a></li>`;
        }
        
        html += '</ul></nav>';
        return html;
    }
};

