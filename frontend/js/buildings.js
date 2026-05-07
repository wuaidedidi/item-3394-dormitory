/**
 * 宿舍楼管理模块
 */
let buildingSearchKeyword = '';

async function loadBuildings(page = 1) {
    const tbody = document.getElementById('buildingsTableBody');
    tbody.innerHTML = '<tr><td colspan="6"><div class="loading-spinner"><i class="fas fa-spinner fa-spin"></i> 加载中...</div></td></tr>';

    try {
        const params = `?page=${page}&size=10${buildingSearchKeyword ? '&keyword=' + encodeURIComponent(buildingSearchKeyword) : ''}`;
        const res = await api.get('/buildings' + params);
        const { records, total, current, pages, size } = res.data;

        if (!records || records.length === 0) {
            tbody.innerHTML = '<tr><td colspan="6"><div class="empty-state"><i class="fas fa-building"></i><p>暂无宿舍楼数据</p></div></td></tr>';
            document.getElementById('buildingsPagination').innerHTML = '';
            return;
        }

        tbody.innerHTML = records.map((b, idx) => `
            <tr>
                <td>${(current - 1) * size + idx + 1}</td>
                <td><strong>${escapeHtml(b.name)}</strong></td>
                <td>${b.totalFloors} 层</td>
                <td>${escapeHtml(b.description || '-')}</td>
                <td>${formatDate(b.createdAt)}</td>
                <td>
                    <div class="actions-cell">
                        <button class="btn btn-primary btn-sm" onclick="editBuilding(${b.id})"><i class="fas fa-edit"></i> 编辑</button>
                        <button class="btn btn-danger btn-sm" onclick="deleteBuilding(${b.id}, '${escapeHtml(b.name)}')"><i class="fas fa-trash"></i> 删除</button>
                    </div>
                </td>
            </tr>
        `).join('');

        renderPagination('buildingsPagination', { current, pages, total, size }, 'loadBuildings');
    } catch (e) {
        tbody.innerHTML = '<tr><td colspan="6"><div class="empty-state"><i class="fas fa-exclamation-circle"></i><p>加载失败</p></div></td></tr>';
    }
}

function searchBuildings() {
    buildingSearchKeyword = document.getElementById('buildingSearch').value.trim();
    loadBuildings(1);
}

function showAddBuildingModal() {
    document.getElementById('buildingModalTitle').textContent = '新增宿舍楼';
    document.getElementById('buildingForm').reset();
    document.getElementById('buildingId').value = '';
    document.getElementById('buildingModal').style.display = 'flex';
}

async function editBuilding(id) {
    try {
        const res = await api.get('/buildings/' + id);
        const b = res.data;
        document.getElementById('buildingModalTitle').textContent = '编辑宿舍楼';
        document.getElementById('buildingId').value = b.id;
        document.getElementById('buildingName').value = b.name;
        document.getElementById('buildingFloors').value = b.totalFloors;
        document.getElementById('buildingDesc').value = b.description || '';
        document.getElementById('buildingModal').style.display = 'flex';
    } catch (e) {
        // 拦截器已处理
    }
}

function closeBuildingModal() {
    document.getElementById('buildingModal').style.display = 'none';
}

async function saveBuilding() {
    const id = document.getElementById('buildingId').value;
    const name = document.getElementById('buildingName').value.trim();
    const totalFloors = parseInt(document.getElementById('buildingFloors').value);
    const description = document.getElementById('buildingDesc').value.trim();

    if (!name) { showToast('请输入楼栋名称'); return; }
    if (!totalFloors || totalFloors < 1) { showToast('楼层数至少为1'); return; }

    const data = { name, totalFloors, description };

    try {
        if (id) {
            await api.put('/buildings/' + id, data);
            showToast('更新成功', 'success');
        } else {
            await api.post('/buildings', data);
            showToast('创建成功', 'success');
        }
        closeBuildingModal();
        loadBuildings();
    } catch (e) {
        // 拦截器已处理
    }
}

function deleteBuilding(id, name) {
    showConfirm('删除确认', `确定要删除宿舍楼"${name}"吗？`, async () => {
        try {
            await api.delete('/buildings/' + id);
            showToast('删除成功', 'success');
            loadBuildings();
        } catch (e) {
            // 拦截器已处理
        }
    });
}

// 工具函数
function escapeHtml(str) {
    if (!str) return '';
    const div = document.createElement('div');
    div.textContent = str;
    return div.innerHTML;
}

function formatDate(dateStr) {
    if (!dateStr) return '-';
    const d = new Date(dateStr);
    return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
}
