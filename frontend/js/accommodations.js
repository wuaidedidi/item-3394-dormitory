/**
 * 住宿管理模块
 */
let accSearchKeyword = '';
let accFilterStatus = '';

async function loadAccommodations(page = 1) {
    const tbody = document.getElementById('accommodationsTableBody');
    tbody.innerHTML = '<tr><td colspan="9"><div class="loading-spinner"><i class="fas fa-spinner fa-spin"></i> 加载中...</div></td></tr>';

    try {
        let params = `?page=${page}&size=10`;
        if (accSearchKeyword) params += `&keyword=${encodeURIComponent(accSearchKeyword)}`;
        if (accFilterStatus !== '') params += `&status=${accFilterStatus}`;

        const res = await api.get('/accommodations' + params);
        const { records, total, current, pages, size } = res.data;

        if (!records || records.length === 0) {
            tbody.innerHTML = '<tr><td colspan="9"><div class="empty-state"><i class="fas fa-bed"></i><p>暂无住宿记录</p></div></td></tr>';
            document.getElementById('accommodationsPagination').innerHTML = '';
            return;
        }

        tbody.innerHTML = records.map((a, idx) => {
            const statusBadge = a.status === 1
                ? '<span class="badge badge-success">在住</span>'
                : '<span class="badge badge-info">已退宿</span>';
            const actions = a.status === 1
                ? `<button class="btn btn-warning btn-sm" onclick="checkOutAccommodation(${a.id})"><i class="fas fa-sign-out-alt"></i> 退宿</button>`
                : `<button class="btn btn-danger btn-sm" onclick="deleteAccommodation(${a.id})"><i class="fas fa-trash"></i> 删除</button>`;
            return `
                <tr>
                    <td>${(current - 1) * size + idx + 1}</td>
                    <td>${escapeHtml(a.studentNo || '-')}</td>
                    <td><strong>${escapeHtml(a.studentName || '-')}</strong></td>
                    <td>${escapeHtml(a.buildingName || '-')}</td>
                    <td>${escapeHtml(a.roomNumber || '-')}</td>
                    <td>${a.checkInDate || '-'}</td>
                    <td>${a.checkOutDate || '-'}</td>
                    <td>${statusBadge}</td>
                    <td><div class="actions-cell">${actions}</div></td>
                </tr>
            `;
        }).join('');

        renderPagination('accommodationsPagination', { current, pages, total, size }, 'loadAccommodations');
    } catch (e) {
        tbody.innerHTML = '<tr><td colspan="9"><div class="empty-state"><i class="fas fa-exclamation-circle"></i><p>加载失败</p></div></td></tr>';
    }
}

function searchAccommodations() {
    accSearchKeyword = document.getElementById('accSearch').value.trim();
    loadAccommodations(1);
}

function filterAccommodationsByStatus() {
    accFilterStatus = document.getElementById('accStatusFilter').value;
    loadAccommodations(1);
}

async function showCheckInModal() {
    document.getElementById('checkInForm').reset();
    await loadCheckInOptions();
    document.getElementById('checkInModal').style.display = 'flex';
}

async function loadCheckInOptions() {
    try {
        const [studentsRes, buildingsRes] = await Promise.all([
            api.get('/students/all'),
            api.get('/buildings/all')
        ]);

        const studentSelect = document.getElementById('checkInStudent');
        studentSelect.innerHTML = '<option value="">请选择学生</option>';
        (studentsRes.data || []).forEach(s => {
            const option = document.createElement('option');
            option.value = s.id;
            option.textContent = `${s.studentNo} - ${s.name}`;
            studentSelect.appendChild(option);
        });

        const buildingSelect = document.getElementById('checkInBuilding');
        buildingSelect.innerHTML = '<option value="">请选择楼栋</option>';
        (buildingsRes.data || []).forEach(b => {
            const option = document.createElement('option');
            option.value = b.id;
            option.textContent = b.name;
            buildingSelect.appendChild(option);
        });

        document.getElementById('checkInRoom').innerHTML = '<option value="">请先选择楼栋</option>';
    } catch (e) {
        // 拦截器已处理
    }
}

async function onCheckInBuildingChange() {
    const buildingId = document.getElementById('checkInBuilding').value;
    const roomSelect = document.getElementById('checkInRoom');

    if (!buildingId) {
        roomSelect.innerHTML = '<option value="">请先选择楼栋</option>';
        return;
    }

    try {
        const res = await api.get('/rooms/available?buildingId=' + buildingId);
        const rooms = res.data || [];
        roomSelect.innerHTML = '<option value="">请选择房间</option>';
        rooms.forEach(r => {
            const option = document.createElement('option');
            option.value = r.id;
            option.textContent = `${r.roomNumber} (${r.currentCount}/${r.capacity})`;
            roomSelect.appendChild(option);
        });
        if (rooms.length === 0) {
            roomSelect.innerHTML = '<option value="">该楼栋暂无可用房间</option>';
        }
    } catch (e) {
        // 拦截器已处理
    }
}

function closeCheckInModal() {
    document.getElementById('checkInModal').style.display = 'none';
}

async function saveCheckIn() {
    const studentId = document.getElementById('checkInStudent').value;
    const roomId = document.getElementById('checkInRoom').value;
    const checkInDate = document.getElementById('checkInDate').value;

    if (!studentId) { showToast('请选择学生'); return; }
    if (!roomId) { showToast('请选择房间'); return; }
    if (!checkInDate) { showToast('请选择入住日期'); return; }

    try {
        await api.post('/accommodations', {
            studentId: parseInt(studentId),
            roomId: parseInt(roomId),
            checkInDate
        });
        showToast('入住办理成功', 'success');
        closeCheckInModal();
        loadAccommodations();
    } catch (e) {
        // 拦截器已处理
    }
}

function checkOutAccommodation(id) {
    showConfirm('退宿确认', '确定要为该学生办理退宿吗？', async () => {
        try {
            await api.put('/accommodations/' + id + '/checkout');
            showToast('退宿办理成功', 'success');
            loadAccommodations();
        } catch (e) {
            // 拦截器已处理
        }
    });
}

function deleteAccommodation(id) {
    showConfirm('删除确认', '确定要删除该住宿记录吗？', async () => {
        try {
            await api.delete('/accommodations/' + id);
            showToast('删除成功', 'success');
            loadAccommodations();
        } catch (e) {
            // 拦截器已处理
        }
    });
}
