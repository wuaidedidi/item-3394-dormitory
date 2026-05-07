/**
 * 房间管理模块
 */
let roomSearchKeyword = '';
let roomFilterBuilding = '';

async function loadRooms(page = 1) {
    const tbody = document.getElementById('roomsTableBody');
    tbody.innerHTML = '<tr><td colspan="9"><div class="loading-spinner"><i class="fas fa-spinner fa-spin"></i> 加载中...</div></td></tr>';

    try {
        let params = `?page=${page}&size=10`;
        if (roomFilterBuilding) params += `&buildingId=${roomFilterBuilding}`;
        if (roomSearchKeyword) params += `&keyword=${encodeURIComponent(roomSearchKeyword)}`;

        const res = await api.get('/rooms' + params);
        const { records, total, current, pages, size } = res.data;

        if (!records || records.length === 0) {
            tbody.innerHTML = '<tr><td colspan="9"><div class="empty-state"><i class="fas fa-door-open"></i><p>暂无房间数据</p></div></td></tr>';
            document.getElementById('roomsPagination').innerHTML = '';
            return;
        }

        tbody.innerHTML = records.map((r, idx) => {
            const statusMap = { 1: { text: '可用', cls: 'badge-success' }, 0: { text: '已满', cls: 'badge-danger' }, 2: { text: '维修中', cls: 'badge-warning' } };
            const status = statusMap[r.status] || statusMap[1];
            return `
                <tr>
                    <td>${(current - 1) * size + idx + 1}</td>
                    <td>${escapeHtml(r.buildingName || '-')}</td>
                    <td><strong>${escapeHtml(r.roomNumber)}</strong></td>
                    <td>${r.floor} 层</td>
                    <td>${r.capacity} 人</td>
                    <td>${r.currentCount} 人</td>
                    <td><span class="badge ${status.cls}">${status.text}</span></td>
                    <td>${formatDate(r.createdAt)}</td>
                    <td>
                        <div class="actions-cell">
                            <button class="btn btn-primary btn-sm" onclick="editRoom(${r.id})"><i class="fas fa-edit"></i> 编辑</button>
                            <button class="btn btn-danger btn-sm" onclick="deleteRoom(${r.id}, '${escapeHtml(r.roomNumber)}')"><i class="fas fa-trash"></i> 删除</button>
                        </div>
                    </td>
                </tr>
            `;
        }).join('');

        renderPagination('roomsPagination', { current, pages, total, size }, 'loadRooms');
    } catch (e) {
        tbody.innerHTML = '<tr><td colspan="9"><div class="empty-state"><i class="fas fa-exclamation-circle"></i><p>加载失败</p></div></td></tr>';
    }

    loadBuildingOptions();
}

async function loadBuildingOptions() {
    try {
        const res = await api.get('/buildings/all');
        const buildings = res.data || [];

        // 筛选下拉框
        const filterSelect = document.getElementById('roomBuildingFilter');
        if (filterSelect && filterSelect.options.length <= 1) {
            buildings.forEach(b => {
                const option = document.createElement('option');
                option.value = b.id;
                option.textContent = b.name;
                filterSelect.appendChild(option);
            });
        }

        // 表单下拉框
        const formSelect = document.getElementById('roomBuildingId');
        if (formSelect) {
            formSelect.innerHTML = '<option value="">请选择楼栋</option>';
            buildings.forEach(b => {
                const option = document.createElement('option');
                option.value = b.id;
                option.textContent = b.name;
                formSelect.appendChild(option);
            });
        }
    } catch (e) {
        // 静默处理
    }
}

function searchRooms() {
    roomSearchKeyword = document.getElementById('roomSearch').value.trim();
    loadRooms(1);
}

function filterRoomsByBuilding() {
    roomFilterBuilding = document.getElementById('roomBuildingFilter').value;
    loadRooms(1);
}

function showAddRoomModal() {
    document.getElementById('roomModalTitle').textContent = '新增房间';
    document.getElementById('roomForm').reset();
    document.getElementById('roomId').value = '';
    document.getElementById('roomStatus').value = '1';
    loadBuildingOptions();
    document.getElementById('roomModal').style.display = 'flex';
}

async function editRoom(id) {
    try {
        await loadBuildingOptions();
        const res = await api.get('/rooms/' + id);
        const r = res.data;
        document.getElementById('roomModalTitle').textContent = '编辑房间';
        document.getElementById('roomId').value = r.id;
        document.getElementById('roomBuildingId').value = r.buildingId;
        document.getElementById('roomNumber').value = r.roomNumber;
        document.getElementById('roomFloor').value = r.floor;
        document.getElementById('roomCapacity').value = r.capacity;
        document.getElementById('roomStatus').value = r.status;
        document.getElementById('roomModal').style.display = 'flex';
    } catch (e) {
        // 拦截器已处理
    }
}

function closeRoomModal() {
    document.getElementById('roomModal').style.display = 'none';
}

async function saveRoom() {
    const id = document.getElementById('roomId').value;
    const buildingId = document.getElementById('roomBuildingId').value;
    const roomNumber = document.getElementById('roomNumber').value.trim();
    const floor = parseInt(document.getElementById('roomFloor').value);
    const capacity = parseInt(document.getElementById('roomCapacity').value);
    const status = parseInt(document.getElementById('roomStatus').value);

    if (!buildingId) { showToast('请选择所属楼栋'); return; }
    if (!roomNumber) { showToast('请输入房间号'); return; }
    if (!floor || floor < 1) { showToast('楼层至少为1'); return; }
    if (!capacity || capacity < 1) { showToast('容纳人数至少为1'); return; }

    const data = { buildingId: parseInt(buildingId), roomNumber, floor, capacity, status };

    try {
        if (id) {
            await api.put('/rooms/' + id, data);
            showToast('更新成功', 'success');
        } else {
            await api.post('/rooms', data);
            showToast('创建成功', 'success');
        }
        closeRoomModal();
        loadRooms();
    } catch (e) {
        // 拦截器已处理
    }
}

function deleteRoom(id, roomNumber) {
    showConfirm('删除确认', `确定要删除房间"${roomNumber}"吗？`, async () => {
        try {
            await api.delete('/rooms/' + id);
            showToast('删除成功', 'success');
            loadRooms();
        } catch (e) {
            // 拦截器已处理
        }
    });
}
