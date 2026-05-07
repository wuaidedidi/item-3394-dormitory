/**
 * 主应用逻辑 - 路由、侧边栏、用户信息
 */
let currentPage = 'home';
let pageTitle = '首页概览';

document.addEventListener('DOMContentLoaded', () => {
    if (!checkAuth()) return;
    initUserInfo();
    initNavigation();
    initDropdown();
    handleHashChange();
    window.addEventListener('hashchange', handleHashChange);
});

function initUserInfo() {
    const realName = localStorage.getItem('realName') || localStorage.getItem('username') || '用户';
    const role = localStorage.getItem('role') || 'USER';

    document.getElementById('userName').textContent = realName;
    document.getElementById('userAvatar').textContent = realName.charAt(0).toUpperCase();

    const roleText = role === 'ADMIN' ? '管理员' : '普通用户';
    const roleEl = document.getElementById('userRole');
    if (roleEl) roleEl.textContent = roleText;
}

function initNavigation() {
    document.querySelectorAll('.nav-item').forEach(item => {
        item.addEventListener('click', function () {
            const page = this.dataset.page;
            if (page) {
                window.location.hash = page;
            }
        });
    });
}

function initDropdown() {
    const btn = document.querySelector('.user-btn');
    const menu = document.querySelector('.dropdown-menu');

    btn.addEventListener('click', (e) => {
        e.stopPropagation();
        menu.classList.toggle('show');
    });

    document.addEventListener('click', () => {
        menu.classList.remove('show');
    });
}

function handleHashChange() {
    const hash = window.location.hash.slice(1) || 'home';
    navigateTo(hash);
}

function navigateTo(page) {
    currentPage = page;

    document.querySelectorAll('.nav-item').forEach(item => {
        item.classList.toggle('active', item.dataset.page === page);
    });

    document.querySelectorAll('.content-section').forEach(section => {
        section.classList.toggle('active', section.id === 'section-' + page);
    });

    const titles = {
        home: '首页概览',
        buildings: '宿舍楼管理',
        rooms: '房间管理',
        students: '学生管理',
        accommodations: '住宿管理',
        profile: '个人中心'
    };
    pageTitle = titles[page] || '首页概览';
    document.getElementById('pageTitle').textContent = pageTitle;

    switch (page) {
        case 'home': loadDashboard(); break;
        case 'buildings': loadBuildings(); break;
        case 'rooms': loadRooms(); break;
        case 'students': loadStudents(); break;
        case 'accommodations': loadAccommodations(); break;
        case 'profile': loadProfile(); break;
    }
}

async function loadDashboard() {
    try {
        const [buildingsRes, roomsRes, studentsRes, accRes] = await Promise.all([
            api.get('/buildings/all'),
            api.get('/rooms?page=1&size=1'),
            api.get('/students?page=1&size=1'),
            api.get('/accommodations?page=1&size=1&status=1')
        ]);

        const buildingCount = buildingsRes.data ? buildingsRes.data.length : 0;
        const roomCount = roomsRes.data ? roomsRes.data.total : 0;
        const studentCount = studentsRes.data ? studentsRes.data.total : 0;
        const accCount = accRes.data ? accRes.data.total : 0;

        document.getElementById('statBuildings').textContent = buildingCount;
        document.getElementById('statRooms').textContent = roomCount;
        document.getElementById('statStudents').textContent = studentCount;
        document.getElementById('statAccommodations').textContent = accCount;
    } catch (e) {
        // 拦截器已处理
    }
}

// ============ 个人中心 ============
async function loadProfile() {
    try {
        const res = await api.get('/auth/info');
        const user = res.data;

        document.getElementById('profileAvatar').textContent = (user.realName || user.username).charAt(0).toUpperCase();
        document.getElementById('profileName').textContent = user.realName || user.username;
        document.getElementById('profileRole').textContent = user.role === 'ADMIN' ? '管理员' : '普通用户';

        document.getElementById('profileRealName').value = user.realName || '';
        document.getElementById('profileEmail').value = user.email || '';
        document.getElementById('profilePhone').value = user.phone || '';
        document.getElementById('profileUsername').value = user.username;
    } catch (e) {
        // 拦截器已处理
    }
}

async function saveProfile() {
    const realName = document.getElementById('profileRealName').value.trim();
    const email = document.getElementById('profileEmail').value.trim();
    const phone = document.getElementById('profilePhone').value.trim();

    if (email && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
        showToast('邮箱格式不正确');
        return;
    }
    if (phone && !/^1[3-9]\d{9}$/.test(phone)) {
        showToast('手机号格式不正确');
        return;
    }

    try {
        const res = await api.put('/auth/profile', { realName, email, phone });
        showToast('个人信息更新成功', 'success');

        // 同步更新页面显示
        const newName = realName || localStorage.getItem('username');
        localStorage.setItem('realName', newName);
        document.getElementById('userName').textContent = newName;
        document.getElementById('userAvatar').textContent = newName.charAt(0).toUpperCase();
        document.getElementById('profileAvatar').textContent = newName.charAt(0).toUpperCase();
        document.getElementById('profileName').textContent = newName;
    } catch (e) {
        // 拦截器已处理
    }
}

async function changePassword() {
    const oldPassword = document.getElementById('oldPassword').value;
    const newPassword = document.getElementById('newPassword').value;
    const confirmPassword = document.getElementById('confirmNewPassword').value;

    if (!oldPassword || !newPassword || !confirmPassword) {
        showToast('请填写所有密码字段');
        return;
    }
    if (newPassword.length < 6) {
        showToast('新密码长度至少为6位');
        return;
    }
    if (newPassword !== confirmPassword) {
        showToast('两次输入的新密码不一致');
        return;
    }

    try {
        await api.put('/auth/password', { oldPassword, newPassword });
        showToast('密码修改成功，请重新登录', 'success');
        document.getElementById('oldPassword').value = '';
        document.getElementById('newPassword').value = '';
        document.getElementById('confirmNewPassword').value = '';
        setTimeout(() => logout(), 2000);
    } catch (e) {
        // 拦截器已处理
    }
}

// ============ 通用确认弹窗 ============
let confirmCallback = null;

function showConfirm(title, message, callback) {
    document.getElementById('confirmTitle').textContent = title;
    document.getElementById('confirmMessage').textContent = message;
    confirmCallback = callback;
    document.getElementById('confirmModal').style.display = 'flex';
}

function closeConfirm() {
    document.getElementById('confirmModal').style.display = 'none';
    confirmCallback = null;
}

function doConfirm() {
    if (confirmCallback) confirmCallback();
    closeConfirm();
}

// ============ 通用分页渲染 ============
function renderPagination(containerId, pageData, loadFunction) {
    const container = document.getElementById(containerId);
    if (!container || !pageData) return;

    const { current, pages, total, size } = pageData;
    const start = (current - 1) * size + 1;
    const end = Math.min(current * size, total);

    let html = `<div class="pagination-info">共 ${total} 条记录，第 ${current}/${pages} 页</div>`;
    html += '<div class="pagination-btns">';
    html += `<button class="page-btn" ${current <= 1 ? 'disabled' : ''} onclick="${loadFunction}(${current - 1})"><i class="fas fa-chevron-left"></i></button>`;

    let startPage = Math.max(1, current - 2);
    let endPage = Math.min(pages, startPage + 4);
    if (endPage - startPage < 4) startPage = Math.max(1, endPage - 4);

    for (let i = startPage; i <= endPage; i++) {
        html += `<button class="page-btn ${i === current ? 'active' : ''}" onclick="${loadFunction}(${i})">${i}</button>`;
    }

    html += `<button class="page-btn" ${current >= pages ? 'disabled' : ''} onclick="${loadFunction}(${current + 1})"><i class="fas fa-chevron-right"></i></button>`;
    html += '</div>';

    container.innerHTML = html;
}
