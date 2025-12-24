// 供应商管理页面 JavaScript

// 全局变量
let suppliers = []; // 供应商列表
let filteredSuppliers = []; // 筛选后的供应商列表
let currentPage = 1; // 当前页码
let pageSize = 10; // 每页显示数量
let totalPages = 1; // 总页数
let currentEditId = null; // 当前编辑的供应商ID

// API 基础URL
const API_BASE = '/api'; // 根据实际后端配置调整

// 页面加载完成后初始化
document.addEventListener('DOMContentLoaded', function() {
    initPage();
});

// 初始化页面
function initPage() {
    loadCurrentUser();
    loadSuppliers();
    bindEvents();
}

// 加载当前用户信息
function loadCurrentUser() {
    const user = localStorage.getItem('currentUser') || '管理员';
    document.getElementById('currentUser').textContent = user;
}

// 绑定事件
function bindEvents() {
    // 新增供应商按钮
    document.getElementById('addSupplierBtn').addEventListener('click', showAddSupplierModal);

    // 刷新按钮
    document.getElementById('refreshBtn').addEventListener('click', refreshSuppliers);

    // 搜索功能
    document.getElementById('searchBtn').addEventListener('click', searchSuppliers);
    document.getElementById('searchInput').addEventListener('keyup', function(e) {
        if (e.key === 'Enter') {
            searchSuppliers();
        }
    });

    // 导入导出按钮
    document.getElementById('exportBtn').addEventListener('click', exportSuppliers);
    document.getElementById('importBtn').addEventListener('click', importSuppliers);

    // 表单提交
    document.getElementById('supplierForm').addEventListener('submit', saveSupplier);

    // 表单取消按钮
    document.getElementById('cancelBtn').addEventListener('click', closeSupplierModal);

    // 删除确认对话框
    document.getElementById('confirmDelete').addEventListener('click', confirmDeleteSupplier);
    document.getElementById('cancelDelete').addEventListener('click', closeDeleteModal);

    // 供应商详情
    document.getElementById('closeDetailBtn').addEventListener('click', closeDetailModal);
    document.getElementById('editSupplierBtn').addEventListener('click', editFromDetail);

    // 分页按钮
    document.getElementById('prevPage').addEventListener('click', previousPage);
    document.getElementById('nextPage').addEventListener('click', nextPage);

    // 模态框关闭按钮
    document.querySelectorAll('.close').forEach(btn => {
        btn.addEventListener('click', function() {
            const modal = this.closest('.modal');
            modal.style.display = 'none';
        });
    });

    // 退出登录
    document.getElementById('logoutBtn').addEventListener('click', logout);
}

// 加载供应商列表
async function loadSuppliers() {
    try {
        showLoading(true);

        // 这里应该调用后端接口获取供应商列表
        // const response = await axios.get(`${API_BASE}/supplier/list`);
        // suppliers = response.data;

        // 模拟供应商数据
        const mockSuppliers = [
            {
                id: 'S001',
                companyName: 'ABC原材料有限公司',
                contactName: '张经理',
                address: '北京市朝阳区建国路88号',
                phone: '010-12345678',
                fax: '010-12345679',
                email: 'zhang@abc-materials.com',
                description: '专业钢材供应商，合作5年',
                creditLimit: 500000.00,
                paymentTerms: 'NET30',
                bankAccount: '工商银行',
                accountNumber: '6222020100012345678',
                createTime: '2024-01-15',
                status: 'active'
            },
            {
                id: 'S002',
                companyName: 'XYZ电子科技有限公司',
                contactName: '李总',
                address: '上海市浦东新区张江高科技园区',
                phone: '021-87654321',
                fax: '021-87654322',
                email: 'li@xyz-electronics.com',
                description: '电子元器件供应商',
                creditLimit: 300000.00,
                paymentTerms: 'NET15',
                bankAccount: '建设银行',
                accountNumber: '6227000123456789012',
                createTime: '2024-01-10',
                status: 'active'
            },
            {
                id: 'S003',
                companyName: 'DEF包装材料厂',
                contactName: '王主任',
                address: '广州市白云区工业大道',
                phone: '020-11223344',
                fax: '020-11223345',
                email: 'wang@def-packaging.com',
                description: '包装材料供应商',
                creditLimit: 100000.00,
                paymentTerms: 'COD',
                bankAccount: '农业银行',
                accountNumber: '6228480123456789012',
                createTime: '2023-12-20',
                status: 'active'
            }
        ];

        suppliers = mockSuppliers;
        filteredSuppliers = [...suppliers];

        renderSuppliers();
        updateStatistics();

    } catch (error) {
        console.error('加载供应商列表失败:', error);
        showMessage('加载供应商列表失败', 'error');
    } finally {
        showLoading(false);
    }
}

// 渲染供应商列表
function renderSuppliers() {
    const tbody = document.getElementById('supplierTableBody');
    tbody.innerHTML = '';

    if (filteredSuppliers.length === 0) {
        document.getElementById('emptyState').style.display = 'block';
        document.getElementById('supplierTable').style.display = 'none';
        document.getElementById('pagination').style.display = 'none';
        return;
    }

    document.getElementById('emptyState').style.display = 'none';
    document.getElementById('supplierTable').style.display = 'table';

    // 计算分页数据
    const startIndex = (currentPage - 1) * pageSize;
    const endIndex = Math.min(startIndex + pageSize, filteredSuppliers.length);
    const pageData = filteredSuppliers.slice(startIndex, endIndex);

    pageData.forEach(supplier => {
        const row = document.createElement('tr');
        row.innerHTML = `
            <td class="supplier-id">${supplier.id}</td>
            <td class="supplier-name">${supplier.companyName}</td>
            <td class="supplier-contact">${supplier.contactName}</td>
            <td class="supplier-address" title="${supplier.address}">${supplier.address}</td>
            <td class="supplier-phone">${supplier.phone}</td>
            <td class="supplier-email" onclick="sendEmail('${supplier.email}')" title="${supplier.email}">${supplier.email}</td>
            <td class="actions">
                <div class="btn-group">
                    <button class="btn btn-sm btn-info" onclick="viewSupplier('${supplier.id}')" title="查看详情">
                        <i class="fas fa-eye"></i>
                    </button>
                    <button class="btn btn-sm btn-warning" onclick="editSupplier('${supplier.id}')" title="编辑">
                        <i class="fas fa-edit"></i>
                    </button>
                    <button class="btn btn-sm btn-danger" onclick="deleteSupplier('${supplier.id}')" title="删除">
                        <i class="fas fa-trash"></i>
                    </button>
                </div>
            </td>
        `;
        tbody.appendChild(row);
    });

    // 更新分页信息
    totalPages = Math.ceil(filteredSuppliers.length / pageSize);
    updatePagination();
}

// 更新统计信息
function updateStatistics() {
    const totalSuppliers = suppliers.length;
    const activeSuppliers = suppliers.filter(s => s.status === 'active').length;

    // 计算本月新增供应商
    const currentMonth = new Date().getMonth();
    const currentYear = new Date().getFullYear();
    const newSuppliers = suppliers.filter(s => {
        const createTime = new Date(s.createTime);
        return createTime.getMonth() === currentMonth && createTime.getFullYear() === currentYear;
    }).length;

    // 计算待完善信息的供应商数量（这里以缺少邮箱为例）
    const pendingSuppliers = suppliers.filter(s => !s.email || s.email.trim() === '').length;

    document.getElementById('totalSuppliers').textContent = totalSuppliers;
    document.getElementById('activeSuppliers').textContent = activeSuppliers;
    document.getElementById('newSuppliers').textContent = newSuppliers;
    document.getElementById('pendingSuppliers').textContent = pendingSuppliers;
}

// 显示新增供应商模态框
function showAddSupplierModal() {
    currentEditId = null;
    document.getElementById('modalTitle').innerHTML = '<i class="fas fa-building"></i> 新增供应商';
    document.getElementById('supplierForm').reset();
    document.getElementById('supplierId').value = '';
    document.getElementById('supplierModal').style.display = 'block';
}

// 编辑供应商
function editSupplier(id) {
    currentEditId = id;
    const supplier = suppliers.find(s => s.id === id);

    if (!supplier) {
        showMessage('未找到供应商信息', 'error');
        return;
    }

    document.getElementById('modalTitle').innerHTML = '<i class="fas fa-edit"></i> 编辑供应商';

    // 填充表单数据
    document.getElementById('supplierId').value = supplier.id;
    document.getElementById('companyName').value = supplier.companyName;
    document.getElementById('contactName').value = supplier.contactName;
    document.getElementById('address').value = supplier.address;
    document.getElementById('phone').value = supplier.phone;
    document.getElementById('fax').value = supplier.fax || '';
    document.getElementById('email').value = supplier.email || '';
    document.getElementById('description').value = supplier.description || '';
    document.getElementById('creditLimit').value = supplier.creditLimit || '';
    document.getElementById('paymentTerms').value = supplier.paymentTerms || '';
    document.getElementById('bankAccount').value = supplier.bankAccount || '';
    document.getElementById('accountNumber').value = supplier.accountNumber || '';

    document.getElementById('supplierModal').style.display = 'block';
}

// 保存供应商
async function saveSupplier(e) {
    e.preventDefault();

    try {
        const formData = new FormData(e.target);
        const supplierData = Object.fromEntries(formData.entries());

        // 验证必填字段
        if (!supplierData.companyName || !supplierData.contactName || !supplierData.phone) {
            showMessage('请填写必填字段', 'warning');
            return;
        }

        // 检查重复（新增时）
        if (!currentEditId) {
            const exists = suppliers.some(s =>
                s.companyName === supplierData.companyName.trim() ||
                s.phone === supplierData.phone.trim()
            );

            if (exists) {
                showMessage('供应商名称或电话已存在，请检查后重新输入', 'error');
                return;
            }

            // 生成新的供应商ID
            supplierData.id = generateSupplierId();
            supplierData.createTime = new Date().toISOString().split('T')[0];
            supplierData.status = 'active';
        } else {
            supplierData.id = currentEditId;
        }

        // 调用后端接口保存供应商
        // const response = await axios.post(`${API_BASE}/supplier/save`, supplierData);

        // 模拟保存成功
        await new Promise(resolve => setTimeout(resolve, 1000));

        if (currentEditId) {
            // 更新现有供应商
            const index = suppliers.findIndex(s => s.id === currentEditId);
            if (index !== -1) {
                suppliers[index] = { ...suppliers[index], ...supplierData };
            }
            showMessage('供应商信息更新成功', 'success');
        } else {
            // 添加新供应商
            suppliers.push(supplierData);
            showMessage('供应商添加成功', 'success');
        }

        // 重新加载列表
        filteredSuppliers = [...suppliers];
        renderSuppliers();
        updateStatistics();
        closeSupplierModal();

    } catch (error) {
        console.error('保存供应商失败:', error);
        showMessage('保存供应商失败：' + (error.response?.data?.message || error.message), 'error');
    }
}

// 生成供应商ID
function generateSupplierId() {
    const prefix = 'S';
    const maxId = suppliers.reduce((max, supplier) => {
        const num = parseInt(supplier.id.replace(prefix, ''));
        return isNaN(num) ? max : Math.max(max, num);
    }, 0);
    return prefix + String(maxId + 1).padStart(3, '0');
}

// 查看供应商详情
function viewSupplier(id) {
    const supplier = suppliers.find(s => s.id === id);

    if (!supplier) {
        showMessage('未找到供应商信息', 'error');
        return;
    }

    // 填充详情信息
    document.getElementById('detailId').textContent = supplier.id;
    document.getElementById('detailCompanyName').textContent = supplier.companyName;
    document.getElementById('detailContactName').textContent = supplier.contactName;
    document.getElementById('detailAddress').textContent = supplier.address;
    document.getElementById('detailPhone').textContent = supplier.phone;
    document.getElementById('detailFax').textContent = supplier.fax || '无';
    document.getElementById('detailEmail').textContent = supplier.email || '无';
    document.getElementById('detailDescription').textContent = supplier.description || '无';
    document.getElementById('detailCreditLimit').textContent =
        supplier.creditLimit ? `¥${supplier.creditLimit.toFixed(2)}` : '未设置';
    document.getElementById('detailPaymentTerms').textContent =
        getPaymentTermsText(supplier.paymentTerms) || '未设置';
    document.getElementById('detailBankAccount').textContent = supplier.bankAccount || '无';
    document.getElementById('detailAccountNumber').textContent = supplier.accountNumber || '无';

    // 加载业务记录（这里只是模拟）
    const businessRecords = document.querySelector('.business-records');
    businessRecords.innerHTML = `
        <div style="text-align: center; color: #666; padding: 20px;">
            <i class="fas fa-chart-line" style="font-size: 32px; margin-bottom: 10px;"></i>
            <p>业务记录功能开发中...</p>
            <p style="font-size: 12px; margin-top: 5px;">将显示与该供应商的采购订单、付款记录等</p>
        </div>
    `;

    document.getElementById('supplierDetailModal').style.display = 'block';
}

// 从详情页面编辑供应商
function editFromDetail() {
    const supplierId = document.getElementById('detailId').textContent;
    closeDetailModal();
    editSupplier(supplierId);
}

// 删除供应商
function deleteSupplier(id) {
    const supplier = suppliers.find(s => s.id === id);
    if (!supplier) return;

    document.getElementById('deleteSupplierName').textContent = supplier.companyName;
    document.getElementById('deleteConfirmModal').style.display = 'block';

    // 保存要删除的供应商ID
    document.getElementById('confirmDelete').dataset.supplierId = id;
}

// 确认删除供应商
async function confirmDeleteSupplier() {
    const supplierId = document.getElementById('confirmDelete').dataset.supplierId;

    try {
        showLoading(true);

        // 调用后端接口删除供应商
        // await axios.delete(`${API_BASE}/supplier/delete/${supplierId}`);

        // 模拟删除成功
        await new Promise(resolve => setTimeout(resolve, 1000));

        // 从列表中移除
        const index = suppliers.findIndex(s => s.id === supplierId);
        if (index !== -1) {
            suppliers.splice(index, 1);
            filteredSuppliers = filteredSuppliers.filter(s => s.id !== supplierId);
        }

        renderSuppliers();
        updateStatistics();
        closeDeleteModal();
        showMessage('供应商删除成功', 'success');

    } catch (error) {
        console.error('删除供应商失败:', error);
        showMessage('删除供应商失败：' + (error.response?.data?.message || error.message), 'error');
    } finally {
        showLoading(false);
    }
}

// 搜索供应商
function searchSuppliers() {
    const searchTerm = document.getElementById('searchInput').value.trim().toLowerCase();

    if (!searchTerm) {
        filteredSuppliers = [...suppliers];
    } else {
        filteredSuppliers = suppliers.filter(supplier =>
            supplier.companyName.toLowerCase().includes(searchTerm) ||
            supplier.contactName.toLowerCase().includes(searchTerm) ||
            supplier.phone.includes(searchTerm) ||
            (supplier.email && supplier.email.toLowerCase().includes(searchTerm))
        );
    }

    currentPage = 1; // 重置到第一页
    renderSuppliers();
}

// 刷新供应商列表
function refreshSuppliers() {
    loadSuppliers();
}

// 导出供应商
function exportSuppliers() {
    try {
        if (filteredSuppliers.length === 0) {
            showMessage('没有可导出的数据', 'warning');
            return;
        }

        // 这里可以实现导出为CSV或Excel的功能
        const csvContent = generateCSV(filteredSuppliers);
        downloadFile('suppliers.csv', csvContent, 'text/csv;charset=utf-8;');

        showMessage('导出成功', 'success');
    } catch (error) {
        console.error('导出失败:', error);
        showMessage('导出失败', 'error');
    }
}

// 生成CSV内容
function generateCSV(data) {
    const headers = ['供应商ID', '公司名称', '联络人', '地址', '电话', '传真', '邮箱', '说明', '信用额度', '付款条件'];
    const csvRows = [headers.join(',')];

    data.forEach(supplier => {
        const row = [
            supplier.id,
            `"${supplier.companyName}"`,
            `"${supplier.contactName}"`,
            `"${supplier.address}"`,
            supplier.phone,
            supplier.fax || '',
            supplier.email || '',
            `"${supplier.description || ''}"`,
            supplier.creditLimit || '',
            getPaymentTermsText(supplier.paymentTerms) || ''
        ];
        csvRows.push(row.join(','));
    });

    return '\ufeff' + csvRows.join('\n'); // 添加BOM以支持中文
}

// 下载文件
function downloadFile(filename, content, mimeType) {
    const blob = new Blob([content], { type: mimeType });
    const url = window.URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = filename;
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
    window.URL.revokeObjectURL(url);
}

// 导入供应商
function importSuppliers() {
    showMessage('导入功能开发中...', 'info');
}

// 发送邮件
function sendEmail(email) {
    if (!email) return;
    window.location.href = `mailto:${email}`;
}

// 获取付款条件文本
function getPaymentTermsText(terms) {
    const termsMap = {
        'COD': '货到付款',
        'NET15': '15天',
        'NET30': '30天',
        'NET60': '60天',
        'NET90': '90天'
    };
    return termsMap[terms] || terms;
}

// 分页功能
function updatePagination() {
    document.getElementById('pageInfo').textContent = `第 ${currentPage} 页，共 ${totalPages} 页`;
    document.getElementById('prevPage').disabled = currentPage <= 1;
    document.getElementById('nextPage').disabled = currentPage >= totalPages;
}

function previousPage() {
    if (currentPage > 1) {
        currentPage--;
        renderSuppliers();
    }
}

function nextPage() {
    if (currentPage < totalPages) {
        currentPage++;
        renderSuppliers();
    }
}

// 关闭模态框
function closeSupplierModal() {
    document.getElementById('supplierModal').style.display = 'none';
    document.getElementById('supplierForm').reset();
    currentEditId = null;
}

function closeDeleteModal() {
    document.getElementById('deleteConfirmModal').style.display = 'none';
    document.getElementById('confirmDelete').dataset.supplierId = '';
}

function closeDetailModal() {
    document.getElementById('supplierDetailModal').style.display = 'none';
}

// 显示加载状态
function showLoading(show) {
    const loading = document.getElementById('loading');
    if (loading) {
        loading.style.display = show ? 'flex' : 'none';
    }
}

// 显示消息提示
function showMessage(message, type = 'success') {
    const toast = document.getElementById('toast');
    const toastMessage = document.getElementById('toast-message');

    toastMessage.textContent = message;
    toast.className = `toast ${type} show`;

    setTimeout(() => {
        toast.classList.remove('show');
    }, 3000);
}

// 格式化日期
function formatDate(date) {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
}

// 退出登录
function logout() {
    if (confirm('确定要退出登录吗？')) {
        localStorage.removeItem('currentUser');
        localStorage.removeItem('token');
        window.location.href = 'login.html';
    }
}