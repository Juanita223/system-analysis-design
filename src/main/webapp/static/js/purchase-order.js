// 采购订单页面 JavaScript

// 全局变量
let purchaseOrders = []; // 采购订单列表
let filteredOrders = []; // 筛选后的订单列表
let suppliers = []; // 供应商列表
let accounts = []; // 会计科目列表
let orderItems = []; // 订单项目列表
let currentOrderId = null; // 当前编辑的订单ID
let currentPage = 1; // 当前页码
let pageSize = 10; // 每页显示数量
let totalPages = 1; // 总页数
let itemCount = 0; // 订单项目计数器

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
    loadAccounts();
    bindEvents();

    // 设置默认采购日期为今天
    const today = new Date();
    document.getElementById('purchaseDate').value = formatDate(today);

    // 生成订单编号
    document.getElementById('purchaseOrderId').value = generateOrderId();

    // 添加第一个订单项
    addOrderItem();
}

// 加载当前用户信息
function loadCurrentUser() {
    const user = localStorage.getItem('currentUser') || '管理员';
    document.getElementById('currentUser').textContent = user;
}

// 绑定事件
function bindEvents() {
    // 表单按钮
    document.getElementById('clearFormBtn').addEventListener('click', clearForm);
    document.getElementById('saveOrderBtn').addEventListener('click', savePurchaseOrder);

    // 供应商相关
    document.getElementById('supplierSelect').addEventListener('change', onSupplierChange);
    document.getElementById('addSupplierBtn').addEventListener('click', addSupplier);

    // 订单项目管理
    document.getElementById('addOrderItemBtn').addEventListener('click', addOrderItem);

    // 列表搜索和筛选
    document.getElementById('searchBtn').addEventListener('click', searchOrders);
    document.getElementById('searchInput').addEventListener('keyup', function(e) {
        if (e.key === 'Enter') {
            searchOrders();
        }
    });
    document.getElementById('statusFilter').addEventListener('change', filterOrders);
    document.getElementById('dateFilter').addEventListener('change', filterOrders);

    // 分页按钮
    document.getElementById('prevPage').addEventListener('click', previousPage);
    document.getElementById('nextPage').addEventListener('click', nextPage);

    // 模态框
    document.querySelectorAll('.close').forEach(btn => {
        btn.addEventListener('click', function() {
            const modal = this.closest('.modal');
            modal.style.display = 'none';
        });
    });

    document.getElementById('closeDetailBtn').addEventListener('click', closeDetailModal);
    document.getElementById('editOrderBtn').addEventListener('click', editFromDetail);

    // 退出登录
    document.getElementById('logoutBtn').addEventListener('click', logout);
}

// 加载供应商列表
async function loadSuppliers() {
    try {
        // 这里应该调用后端接口获取供应商列表
        // const response = await axios.get(`${API_BASE}/supplier/list`);
        // suppliers = response.data;

        // 模拟供应商数据
        suppliers = [
            {
                id: 'S001',
                companyName: 'ABC原材料有限公司',
                contactName: '张经理',
                phone: '010-12345678',
                paymentTerms: 'NET30',
                annualPurchase: 8000000
            },
            {
                id: 'S002',
                companyName: 'XYZ电子科技有限公司',
                contactName: '李总',
                phone: '021-87654321',
                paymentTerms: 'NET60',
                annualPurchase: 12000000
            },
            {
                id: 'S003',
                companyName: 'DEF包装材料厂',
                contactName: '王主任',
                phone: '020-11223344',
                paymentTerms: 'NET15',
                annualPurchase: 500000
            }
        ];

        populateSupplierSelect();

    } catch (error) {
        console.error('加载供应商列表失败:', error);
        showMessage('加载供应商列表失败', 'error');
    }
}

// 填充供应商下拉框
function populateSupplierSelect() {
    const select = document.getElementById('supplierSelect');
    select.innerHTML = '<option value="">请选择供应商</option>';

    suppliers.forEach(supplier => {
        const option = document.createElement('option');
        option.value = supplier.id;
        option.textContent = supplier.companyName;
        option.dataset.paymentTerms = supplier.paymentTerms;
        option.dataset.annualPurchase = supplier.annualPurchase;
        select.appendChild(option);
    });
}

// 供应商选择变化处理
function onSupplierChange() {
    const select = document.getElementById('supplierSelect');
    const selectedOption = select.options[select.selectedIndex];

    if (selectedOption.value) {
        const supplier = suppliers.find(s => s.id === selectedOption.value);
        if (supplier) {
            // 显示供应商信息
            document.getElementById('supplierInfo').style.display = 'block';
            document.getElementById('supplierContact').textContent = supplier.contactName;
            document.getElementById('supplierPhone').textContent = supplier.phone;
            document.getElementById('supplierPaymentTerms').textContent = getPaymentTermsText(supplier.paymentTerms);

            // 根据年采购量自动匹配账期
            const autoPaymentTerms = supplier.annualPurchase >= 10000000 ? 'NET60' : 'NET30';
            document.getElementById('paymentTerms').value = autoPaymentTerms;
            document.getElementById('paymentTermsDisplay').textContent = getPaymentTermsText(autoPaymentTerms);
        }
    } else {
        document.getElementById('supplierInfo').style.display = 'none';
        document.getElementById('paymentTerms').value = '';
        document.getElementById('paymentTermsDisplay').textContent = '-';
    }

    updatePaymentTermsDisplay();
}

// 加载会计科目
async function loadAccounts() {
    try {
        // 这里应该调用后端接口获取会计科目列表
        // const response = await axios.get(`${API_BASE}/account/list`);
        // accounts = response.data;

        // 模拟会计科目数据（支出科目）
        accounts = [
            { id: 1, code: '1401', name: '原材料', type: 'ASSET' },
            { id: 2, code: '1403', name: '库存商品', type: 'ASSET' },
            { id: 3, code: '1405', name: '周转材料', type: 'ASSET' },
            { id: 4, code: '5001', name: '生产成本', type: 'EXPENSE' },
            { id: 5, code: '5101', name: '制造费用', type: 'EXPENSE' },
            { id: 6, code: '5602', name: '销售费用', type: 'EXPENSE' },
            { id: 7, code: '5603', name: '管理费用', type: 'EXPENSE' },
            { id: 8, code: '5604', name: '财务费用', type: 'EXPENSE' }
        ];

    } catch (error) {
        console.error('加载会计科目失败:', error);
        showMessage('加载会计科目失败', 'error');
    }
}

// 添加订单项
function addOrderItem() {
    itemCount++;
    const item = {
        id: itemCount,
        product: '',
        quantity: 1,
        unitPrice: 0,
        taxRate: 7, // 默认7%税率
        taxAmount: 0,
        totalAmount: 0,
        expenseAccount: ''
    };

    orderItems.push(item);

    const container = document.getElementById('orderItemsContainer');
    const itemElement = document.createElement('div');
    itemElement.className = 'order-item';
    itemElement.dataset.itemId = item.id;

    itemElement.innerHTML = `
        <input type="text" placeholder="产品/服务名称" value="${item.product}"
               onchange="updateOrderItem(${item.id}, 'product', this.value)">
        <input type="number" min="1" value="${item.quantity}"
               onchange="updateOrderItem(${item.id}, 'quantity', parseFloat(this.value) || 1)">
        <input type="number" min="0" step="0.01" value="${item.unitPrice}"
               onchange="updateOrderItem(${item.id}, 'unitPrice', parseFloat(this.value) || 0)">
        <select onchange="updateOrderItem(${item.id}, 'taxRate', parseFloat(this.value))">
            <option value="0" ${item.taxRate === 0 ? 'selected' : ''}>免税</option>
            <option value="3" ${item.taxRate === 3 ? 'selected' : ''}>3%</option>
            <option value="6" ${item.taxRate === 6 ? 'selected' : ''}>6%</option>
            <option value="7" ${item.taxRate === 7 ? 'selected' : ''}>7%</option>
            <option value="9" ${item.taxRate === 9 ? 'selected' : ''}>9%</option>
            <option value="13" ${item.taxRate === 13 ? 'selected' : ''}>13%</option>
            <option value="17" ${item.taxRate === 17 ? 'selected' : ''}>17%</option>
        </select>
        <input type="text" readonly class="tax-amount" value="¥${item.taxAmount.toFixed(2)}">
        <input type="text" readonly class="total-amount" value="¥${item.totalAmount.toFixed(2)}">
        <select onchange="updateOrderItem(${item.id}, 'expenseAccount', this.value)">
            <option value="">选择科目</option>
        </select>
        <div class="item-actions">
            <button class="btn btn-sm btn-danger" onclick="removeOrderItem(${item.id})">
                <i class="fas fa-trash"></i>
            </button>
        </div>
    `;

    // 填充支出科目选项
    const accountSelect = itemElement.querySelector('select:last-of-type');
    accounts.forEach(account => {
        const option = document.createElement('option');
        option.value = account.id;
        option.textContent = `${account.code} - ${account.name}`;
        accountSelect.appendChild(option);
    });

    container.appendChild(itemElement);

    // 计算汇总
    calculateOrderSummary();
}

// 更新订单项
function updateOrderItem(itemId, field, value) {
    const item = orderItems.find(i => i.id === itemId);
    if (!item) return;

    item[field] = value;

    // 计算税额和总金额
    const subtotal = item.quantity * item.unitPrice;
    item.taxAmount = subtotal * (item.taxRate / 100);
    item.totalAmount = subtotal + item.taxAmount;

    // 更新显示
    const itemElement = document.querySelector(`[data-item-id="${itemId}"]`);
    if (itemElement) {
        itemElement.querySelector('.tax-amount').value = `¥${item.taxAmount.toFixed(2)}`;
        itemElement.querySelector('.total-amount').value = `¥${item.totalAmount.toFixed(2)}`;
    }

    // 重新计算汇总
    calculateOrderSummary();
}

// 删除订单项
function removeOrderItem(itemId) {
    orderItems = orderItems.filter(item => item.id !== itemId);

    const itemElement = document.querySelector(`[data-item-id="${itemId}"]`);
    if (itemElement) {
        itemElement.remove();
    }

    calculateOrderSummary();
}

// 计算订单汇总
function calculateOrderSummary() {
    const totalAmount = orderItems.reduce((sum, item) => sum + (item.quantity * item.unitPrice), 0);
    const totalTaxAmount = orderItems.reduce((sum, item) => sum + item.taxAmount, 0);
    const totalIncludingTax = totalAmount + totalTaxAmount;

    document.getElementById('totalAmount').textContent = `¥${totalAmount.toFixed(2)}`;
    document.getElementById('totalTaxAmount').textContent = `¥${totalTaxAmount.toFixed(2)}`;
    document.getElementById('totalIncludingTax').textContent = `¥${totalIncludingTax.toFixed(2)}`;
}

// 保存采购订单
async function savePurchaseOrder() {
    try {
        // 验证表单
        if (!validateForm()) {
            return;
        }

        showLoading(true, '保存订单中...');

        const formData = new FormData(document.getElementById('purchaseOrderForm'));
        const orderData = Object.fromEntries(formData.entries());

        // 添加订单项目
        orderData.items = orderItems.map(item => ({
            product: item.product,
            quantity: item.quantity,
            unitPrice: item.unitPrice,
            taxRate: item.taxRate,
            taxAmount: item.taxAmount,
            totalAmount: item.totalAmount,
            expenseAccount: item.expenseAccount
        }));

        // 计算汇总数据
        orderData.totalAmount = orderItems.reduce((sum, item) => sum + (item.quantity * item.unitPrice), 0);
        orderData.totalTaxAmount = orderItems.reduce((sum, item) => sum + item.taxAmount, 0);
        orderData.totalIncludingTax = orderData.totalAmount + orderData.totalTaxAmount;
        orderData.status = 'pending';
        orderData.createTime = new Date().toISOString();

        // 调用后端接口保存订单
        // const response = await axios.post(`${API_BASE}/purchase/save`, orderData);

        // 模拟保存成功
        await new Promise(resolve => setTimeout(resolve, 1500));

        // 添加到订单列表
        if (currentOrderId) {
            // 更新现有订单
            const index = purchaseOrders.findIndex(o => o.id === currentOrderId);
            if (index !== -1) {
                purchaseOrders[index] = { ...purchaseOrders[index], ...orderData };
            }
            showMessage('采购订单更新成功', 'success');
        } else {
            // 添加新订单
            orderData.id = document.getElementById('purchaseOrderId').value;
            purchaseOrders.unshift(orderData);
            showMessage('采购订单保存成功', 'success');
        }

        // 重新加载列表
        filteredOrders = [...purchaseOrders];
        renderOrders();

        // 清空表单
        clearForm();

    } catch (error) {
        console.error('保存采购订单失败:', error);
        showMessage('保存采购订单失败：' + (error.response?.data?.message || error.message), 'error');
    } finally {
        showLoading(false);
    }
}

// 验证表单
function validateForm() {
    const supplierId = document.getElementById('supplierSelect').value;
    const purchaseDate = document.getElementById('purchaseDate').value;
    const paymentTerms = document.getElementById('paymentTerms').value;

    if (!supplierId) {
        showMessage('请选择供应商', 'warning');
        return false;
    }

    if (!purchaseDate) {
        showMessage('请选择采购日期', 'warning');
        return false;
    }

    if (!paymentTerms) {
        showMessage('请选择账期', 'warning');
        return false;
    }

    if (orderItems.length === 0) {
        showMessage('请添加至少一个订单项目', 'warning');
        return false;
    }

    // 验证订单项目
    for (const item of orderItems) {
        if (!item.product) {
            showMessage('请填写产品/服务名称', 'warning');
            return false;
        }
        if (item.quantity <= 0) {
            showMessage('数量必须大于0', 'warning');
            return false;
        }
        if (item.unitPrice < 0) {
            showMessage('单价不能为负数', 'warning');
            return false;
        }
        if (!item.expenseAccount) {
            showMessage('请选择支出科目', 'warning');
            return false;
        }
    }

    return true;
}

// 清空表单
function clearForm() {
    document.getElementById('purchaseOrderForm').reset();
    document.getElementById('purchaseOrderId').value = generateOrderId();
    document.getElementById('supplierInfo').style.display = 'none';
    document.getElementById('paymentTermsDisplay').textContent = '-';

    // 设置默认日期
    const today = new Date();
    document.getElementById('purchaseDate').value = formatDate(today);

    // 清空订单项目
    orderItems = [];
    itemCount = 0;
    document.getElementById('orderItemsContainer').innerHTML = '';

    // 重置汇总
    calculateOrderSummary();

    // 重置当前编辑ID
    currentOrderId = null;

    // 添加默认订单项
    addOrderItem();
}

// 生成订单编号
function generateOrderId() {
    const now = new Date();
    const year = now.getFullYear();
    const month = String(now.getMonth() + 1).padStart(2, '0');
    const day = String(now.getDate()).padStart(2, '0');
    const time = String(now.getTime()).slice(-6);
    return `PO${year}${month}${day}${time}`;
}

// 新增供应商
function addSupplier() {
    window.location.href = 'supplier-management.html';
}

// 更新付款条件显示
function updatePaymentTermsDisplay() {
    const paymentTerms = document.getElementById('paymentTerms').value;
    document.getElementById('paymentTermsDisplay').textContent = getPaymentTermsText(paymentTerms);
}

document.getElementById('paymentTerms').addEventListener('change', updatePaymentTermsDisplay);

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

// 加载采购订单列表
async function loadOrders() {
    try {
        showLoading(true);

        // 这里应该调用后端接口获取订单列表
        // const response = await axios.get(`${API_BASE}/purchase/list`);
        // purchaseOrders = response.data;

        // 模拟订单数据
        const mockOrders = [
            {
                id: 'PO20240122123456',
                supplierId: 'S001',
                supplierName: 'ABC原材料有限公司',
                purchaseDate: '2024-01-20',
                project: '生产项目A',
                paymentTerms: 'NET30',
                totalAmount: 50000.00,
                totalTaxAmount: 3500.00,
                totalIncludingTax: 53500.00,
                status: 'pending',
                description: '常规原材料采购'
            },
            {
                id: 'PO20240121112233',
                supplierId: 'S002',
                supplierName: 'XYZ电子科技有限公司',
                purchaseDate: '2024-01-19',
                project: '研发项目B',
                paymentTerms: 'NET60',
                totalAmount: 120000.00,
                totalTaxAmount: 10800.00,
                totalIncludingTax: 130800.00,
                status: 'approved',
                description: '电子元器件采购'
            },
            {
                id: 'PO20240119998877',
                supplierId: 'S003',
                supplierName: 'DEF包装材料厂',
                purchaseDate: '2024-01-18',
                project: '包装改进',
                paymentTerms: 'NET15',
                totalAmount: 8000.00,
                totalTaxAmount: 560.00,
                totalIncludingTax: 8560.00,
                status: 'completed',
                description: '包装材料采购'
            }
        ];

        purchaseOrders = mockOrders;
        filteredOrders = [...purchaseOrders];

        renderOrders();

    } catch (error) {
        console.error('加载采购订单失败:', error);
        showMessage('加载采购订单失败', 'error');
    } finally {
        showLoading(false);
    }
}

// 渲染订单列表
function renderOrders() {
    const tbody = document.getElementById('orderTableBody');
    tbody.innerHTML = '';

    if (filteredOrders.length === 0) {
        document.getElementById('emptyState').style.display = 'block';
        document.getElementById('orderTable').style.display = 'none';
        document.getElementById('pagination').style.display = 'none';
        return;
    }

    document.getElementById('emptyState').style.display = 'none';
    document.getElementById('orderTable').style.display = 'table';

    // 计算分页数据
    const startIndex = (currentPage - 1) * pageSize;
    const endIndex = Math.min(startIndex + pageSize, filteredOrders.length);
    const pageData = filteredOrders.slice(startIndex, endIndex);

    pageData.forEach(order => {
        const row = document.createElement('tr');
        row.innerHTML = `
            <td class="order-id">${order.id}</td>
            <td class="supplier-name">${order.supplierName}</td>
            <td>${order.purchaseDate}</td>
            <td>${order.project || '-'}</td>
            <td class="order-amount">¥${order.totalIncludingTax.toFixed(2)}</td>
            <td><span class="order-status status-${order.status}">${getStatusText(order.status)}</span></td>
            <td class="payment-terms">${getPaymentTermsText(order.paymentTerms)}</td>
            <td>
                <div class="btn-group">
                    <button class="btn btn-sm btn-info" onclick="viewOrder('${order.id}')" title="查看详情">
                        <i class="fas fa-eye"></i>
                    </button>
                    <button class="btn btn-sm btn-warning" onclick="editOrder('${order.id}')" title="编辑">
                        <i class="fas fa-edit"></i>
                    </button>
                </div>
            </td>
        `;
        tbody.appendChild(row);
    });

    // 更新分页信息
    totalPages = Math.ceil(filteredOrders.length / pageSize);
    updatePagination();
}

// 获取状态文本
function getStatusText(status) {
    const statusMap = {
        'pending': '待审核',
        'approved': '已审核',
        'rejected': '已拒绝',
        'completed': '已完成'
    };
    return statusMap[status] || status;
}

// 搜索订单
function searchOrders() {
    const searchTerm = document.getElementById('searchInput').value.trim().toLowerCase();

    if (!searchTerm) {
        filteredOrders = [...purchaseOrders];
    } else {
        filteredOrders = purchaseOrders.filter(order =>
            order.id.toLowerCase().includes(searchTerm) ||
            order.supplierName.toLowerCase().includes(searchTerm) ||
            (order.project && order.project.toLowerCase().includes(searchTerm))
        );
    }

    currentPage = 1; // 重置到第一页
    renderOrders();
}

// 筛选订单
function filterOrders() {
    const statusFilter = document.getElementById('statusFilter').value;
    const dateFilter = document.getElementById('dateFilter').value;

    filteredOrders = [...purchaseOrders];

    // 状态筛选
    if (statusFilter) {
        filteredOrders = filteredOrders.filter(order => order.status === statusFilter);
    }

    // 日期筛选
    if (dateFilter) {
        const today = new Date();
        const todayStr = formatDate(today);

        filteredOrders = filteredOrders.filter(order => {
            const orderDate = new Date(order.purchaseDate);

            switch (dateFilter) {
                case 'today':
                    return order.purchaseDate === todayStr;
                case 'week':
                    const weekAgo = new Date(today.getTime() - 7 * 24 * 60 * 60 * 1000);
                    return orderDate >= weekAgo;
                case 'month':
                    const monthAgo = new Date(today.getTime() - 30 * 24 * 60 * 60 * 1000);
                    return orderDate >= monthAgo;
                default:
                    return true;
            }
        });
    }

    currentPage = 1; // 重置到第一页
    renderOrders();
}

// 查看订单详情
function viewOrder(orderId) {
    const order = purchaseOrders.find(o => o.id === orderId);
    if (!order) return;

    // 生成订单详情HTML
    const detailContent = `
        <div class="order-detail-section">
            <h5><i class="fas fa-info-circle"></i> 基本信息</h5>
            <table class="detail-table">
                <tr>
                    <th>订单编号</th>
                    <td>${order.id}</td>
                </tr>
                <tr>
                    <th>供应商</th>
                    <td>${order.supplierName}</td>
                </tr>
                <tr>
                    <th>采购日期</th>
                    <td>${order.purchaseDate}</td>
                </tr>
                <tr>
                    <th>项目</th>
                    <td>${order.project || '-'}</td>
                </tr>
                <tr>
                    <th>付款条件</th>
                    <td>${getPaymentTermsText(order.paymentTerms)}</td>
                </tr>
                <tr>
                    <th>订单状态</th>
                    <td><span class="order-status status-${order.status}">${getStatusText(order.status)}</span></td>
                </tr>
                <tr>
                    <th>说明</th>
                    <td>${order.description || '-'}</td>
                </tr>
            </table>
        </div>

        <div class="order-detail-section">
            <h5><i class="fas fa-list"></i> 订单项目</h5>
            <table class="detail-items-table">
                <thead>
                    <tr>
                        <th>产品/服务</th>
                        <th>数量</th>
                        <th>单价</th>
                        <th>税率</th>
                        <th>税额</th>
                        <th>小计</th>
                    </tr>
                </thead>
                <tbody>
                    <tr>
                        <td colspan="6" style="text-align: center; color: #666; font-style: italic;">
                            订单项目详情功能开发中...
                        </td>
                    </tr>
                </tbody>
                <tfoot>
                    <tr class="total-row">
                        <th colspan="4">合计</th>
                        <th>¥${order.totalTaxAmount.toFixed(2)}</th>
                        <th>¥${order.totalIncludingTax.toFixed(2)}</th>
                    </tr>
                </tfoot>
            </table>
        </div>

        <div class="order-detail-section">
            <h5><i class="fas fa-calculator"></i> 订单汇总</h5>
            <div class="detail-summary">
                <div class="detail-summary-item">
                    <span class="label">订单金额：</span>
                    <span class="value">¥${order.totalAmount.toFixed(2)}</span>
                </div>
                <div class="detail-summary-item">
                    <span class="label">税额：</span>
                    <span class="value">¥${order.totalTaxAmount.toFixed(2)}</span>
                </div>
                <div class="detail-summary-item">
                    <span class="label">含税总额：</span>
                    <span class="value total">¥${order.totalIncludingTax.toFixed(2)}</span>
                </div>
                <div class="detail-summary-item">
                    <span class="label">创建时间：</span>
                    <span class="value">${order.createTime ? new Date(order.createTime).toLocaleString() : '-'}</span>
                </div>
            </div>
        </div>
    `;

    document.getElementById('orderDetailContent').innerHTML = detailContent;
    document.getElementById('editOrderBtn').dataset.orderId = orderId;
    document.getElementById('orderDetailModal').style.display = 'block';
}

// 编辑订单
function editOrder(orderId) {
    const order = purchaseOrders.find(o => o.id === orderId);
    if (!order) {
        showMessage('未找到订单信息', 'error');
        return;
    }

    currentOrderId = orderId;

    // 填充表单数据
    document.getElementById('purchaseOrderId').value = order.id;
    document.getElementById('supplierSelect').value = order.supplierId;
    document.getElementById('purchaseDate').value = order.purchaseDate;
    document.getElementById('projectId').value = order.project || '';
    document.getElementById('paymentTerms').value = order.paymentTerms;
    document.getElementById('description').value = order.description || '';

    // 触发供应商选择变化事件
    onSupplierChange();

    // 关闭详情模态框
    closeDetailModal();

    // 滚动到表单顶部
    document.querySelector('.order-form-section').scrollIntoView({ behavior: 'smooth' });

    showMessage('正在加载订单数据...', 'info');
}

// 从详情页面编辑订单
function editFromDetail() {
    const orderId = document.getElementById('editOrderBtn').dataset.orderId;
    closeDetailModal();
    editOrder(orderId);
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
        renderOrders();
    }
}

function nextPage() {
    if (currentPage < totalPages) {
        currentPage++;
        renderOrders();
    }
}

// 关闭模态框
function closeDetailModal() {
    document.getElementById('orderDetailModal').style.display = 'none';
}

// 显示加载状态
function showLoading(show, message = '加载中...') {
    const loading = document.getElementById('loading');
    if (loading) {
        loading.style.display = show ? 'flex' : 'none';
        if (show && message) {
            loading.querySelector('p').textContent = message;
        }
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

// 页面加载时初始化订单列表
loadOrders();