/**
 * API 客户端 - 统一封装HTTP请求与错误处理
 */
const API_BASE = '/api';

const recentMessages = new Set();

function showToast(message, type = 'error') {
    if (recentMessages.has(message)) return;
    recentMessages.add(message);
    setTimeout(() => recentMessages.delete(message), 2000);

    const container = document.getElementById('toast-container');
    if (!container) return;

    const toast = document.createElement('div');
    toast.className = 'toast toast-' + type;
    const iconMap = {
        success: 'fa-check-circle',
        error: 'fa-exclamation-circle',
        warning: 'fa-exclamation-triangle'
    };
    toast.innerHTML = `<i class="fas ${iconMap[type] || iconMap.error}"></i><span>${message}</span>`;
    container.appendChild(toast);
    requestAnimationFrame(() => toast.classList.add('toast-show'));
    setTimeout(() => {
        toast.classList.remove('toast-show');
        toast.classList.add('toast-hide');
        setTimeout(() => toast.remove(), 300);
    }, 3000);
}

function getToken() {
    return localStorage.getItem('token');
}

function checkAuth() {
    if (!getToken()) {
        window.location.href = '/index.html';
        return false;
    }
    return true;
}

function logout() {
    localStorage.clear();
    window.location.href = '/index.html';
}

async function request(url, options = {}) {
    const token = getToken();
    const headers = {
        'Content-Type': 'application/json',
        ...options.headers
    };
    if (token) {
        headers['Authorization'] = `Bearer ${token}`;
    }

    try {
        const response = await fetch(`${API_BASE}${url}`, {
            ...options,
            headers
        });

        if (response.status === 401 || response.status === 403) {
            showToast('登录已过期，请重新登录');
            setTimeout(() => logout(), 1500);
            const error = new Error('登录已过期');
            error._isBusinessError = true;
            throw error;
        }

        const data = await response.json();

        if (data.code !== 200) {
            showToast(data.message || '操作失败');
            const error = new Error(data.message);
            error._isBusinessError = true;
            throw error;
        }

        return data;
    } catch (err) {
        if (err._isBusinessError) {
            throw err;
        }
        if (err.name === 'TypeError' && err.message === 'Failed to fetch') {
            showToast('服务器连接失败，请稍后重试');
        }
        throw err;
    }
}

const api = {
    get: (url) => request(url, { method: 'GET' }),
    post: (url, data) => request(url, { method: 'POST', body: JSON.stringify(data) }),
    put: (url, data) => request(url, { method: 'PUT', body: JSON.stringify(data) }),
    delete: (url) => request(url, { method: 'DELETE' })
};
