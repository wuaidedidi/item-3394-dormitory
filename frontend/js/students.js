/**
 * 学生管理模块
 */
let studentSearchKeyword = '';

async function loadStudents(page = 1) {
    const tbody = document.getElementById('studentsTableBody');
    tbody.innerHTML = '<tr><td colspan="9"><div class="loading-spinner"><i class="fas fa-spinner fa-spin"></i> 加载中...</div></td></tr>';

    try {
        let params = `?page=${page}&size=10`;
        if (studentSearchKeyword) params += `&keyword=${encodeURIComponent(studentSearchKeyword)}`;

        const res = await api.get('/students' + params);
        const { records, total, current, pages, size } = res.data;

        if (!records || records.length === 0) {
            tbody.innerHTML = '<tr><td colspan="9"><div class="empty-state"><i class="fas fa-user-graduate"></i><p>暂无学生数据</p></div></td></tr>';
            document.getElementById('studentsPagination').innerHTML = '';
            return;
        }

        tbody.innerHTML = records.map((s, idx) => `
            <tr>
                <td>${(current - 1) * size + idx + 1}</td>
                <td><strong>${escapeHtml(s.studentNo)}</strong></td>
                <td>${escapeHtml(s.name)}</td>
                <td>${escapeHtml(s.gender)}</td>
                <td>${escapeHtml(s.major || '-')}</td>
                <td>${escapeHtml(s.className || '-')}</td>
                <td>${escapeHtml(s.phone || '-')}</td>
                <td>${escapeHtml(s.email || '-')}</td>
                <td>
                    <div class="actions-cell">
                        <button class="btn btn-primary btn-sm" onclick="editStudent(${s.id})"><i class="fas fa-edit"></i> 编辑</button>
                        <button class="btn btn-danger btn-sm" onclick="deleteStudent(${s.id}, '${escapeHtml(s.name)}')"><i class="fas fa-trash"></i> 删除</button>
                    </div>
                </td>
            </tr>
        `).join('');

        renderPagination('studentsPagination', { current, pages, total, size }, 'loadStudents');
    } catch (e) {
        tbody.innerHTML = '<tr><td colspan="9"><div class="empty-state"><i class="fas fa-exclamation-circle"></i><p>加载失败</p></div></td></tr>';
    }
}

function searchStudents() {
    studentSearchKeyword = document.getElementById('studentSearch').value.trim();
    loadStudents(1);
}

function showAddStudentModal() {
    document.getElementById('studentModalTitle').textContent = '新增学生';
    document.getElementById('studentForm').reset();
    document.getElementById('studentId').value = '';
    document.getElementById('studentGender').value = '男';
    document.getElementById('studentModal').style.display = 'flex';
}

async function editStudent(id) {
    try {
        const res = await api.get('/students/' + id);
        const s = res.data;
        document.getElementById('studentModalTitle').textContent = '编辑学生';
        document.getElementById('studentId').value = s.id;
        document.getElementById('studentNo').value = s.studentNo;
        document.getElementById('studentName').value = s.name;
        document.getElementById('studentGender').value = s.gender;
        document.getElementById('studentMajor').value = s.major || '';
        document.getElementById('studentClass').value = s.className || '';
        document.getElementById('studentPhone').value = s.phone || '';
        document.getElementById('studentEmail').value = s.email || '';
        document.getElementById('studentModal').style.display = 'flex';
    } catch (e) {
        // 拦截器已处理
    }
}

function closeStudentModal() {
    document.getElementById('studentModal').style.display = 'none';
}

async function saveStudent() {
    const id = document.getElementById('studentId').value;
    const studentNo = document.getElementById('studentNo').value.trim();
    const name = document.getElementById('studentName').value.trim();
    const gender = document.getElementById('studentGender').value;
    const major = document.getElementById('studentMajor').value.trim();
    const className = document.getElementById('studentClass').value.trim();
    const phone = document.getElementById('studentPhone').value.trim();
    const email = document.getElementById('studentEmail').value.trim();

    if (!studentNo) { showToast('请输入学号'); return; }
    if (!name) { showToast('请输入姓名'); return; }

    if (email && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
        showToast('邮箱格式不正确');
        return;
    }
    if (phone && !/^1[3-9]\d{9}$/.test(phone)) {
        showToast('手机号格式不正确');
        return;
    }

    const data = { studentNo, name, gender, major, className, phone: phone || null, email: email || null };

    try {
        if (id) {
            await api.put('/students/' + id, data);
            showToast('更新成功', 'success');
        } else {
            await api.post('/students', data);
            showToast('创建成功', 'success');
        }
        closeStudentModal();
        loadStudents();
    } catch (e) {
        // 拦截器已处理
    }
}

function deleteStudent(id, name) {
    showConfirm('删除确认', `确定要删除学生"${name}"吗？`, async () => {
        try {
            await api.delete('/students/' + id);
            showToast('删除成功', 'success');
            loadStudents();
        } catch (e) {
            // 拦截器已处理
        }
    });
}
