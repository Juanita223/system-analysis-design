// 客户管理和销售单页面 JavaScript

// 全局变量
let customers = []; // 客户列表
let filteredCustomers = []; // 筛选后的客户列表
let salesInvoices = []; // 销售单列表
let filteredInvoices = []; // 筛选后的销售单列表
let accounts = []; // 会计科目列表
let invoiceItems = []; // 销售单项目列表
let currentEditCustomerId = null; // 当前编辑的客户ID
let currentEditInvoiceId = null; // 当前编辑的销售单ID
let invoiceItemCount = 0; // 销售单项目计数器

// API 基础URL
const API_BASE = '/api'; // 根据实际后端配置调整

// 页面加载完成后初始化
document.addEventListener('DOMContentLoaded', function() {
    initPage();
});

// 初始化页面
function initPage() {
    loadCurrentUser();
    loadCustomers();
    loadAccounts();
    loadSalesInvoices();
    bindEvents();

    // 设置默认日期
    const today = new Date();
    document.getElementById('invoiceDate').value = formatDate(today);

    // 生成销售单号
    document.getElementById('invoiceId').value = generateInvoiceId();

    // 添加第一个销售单项目
    addInvoiceItem();
}

// 加载当前用户信息
function loadCurrentUser() {
    const user = localStorage.getItem('currentUser') || '管理员';
    document.getElementById('currentUser').textContent = user;
}

// 绑定事件
function bindEvents() {
    // 标签页切换
    document.querySelectorAll('.tab-btn').forEach(btn => {
        btn.addEventListener('click', function() {
            switchTab(this.dataset.tab);
        });
    });

    // 客户管理相关事件
    document.getElementById('addCustomerBtn').addEventListener('click', showAddCustomerModal);
    document.getElementById('refreshCustomersBtn').addEventListener('click', refreshCustomers);
    document.getElementById('customerSearchBtn').addEventListener('click', searchCustomers);
    document.getElementById('customerSearchInput').addEventListener('keyup', function(e) {
        if (e.key === 'Enter') {
            searchCustomers();
        }
    });
    document.getElementById('exportCustomersBtn').addEventListener('click', exportCustomers);

    // 客户表单事件
    document.getElementById('customerForm').addEventListener('submit', saveCustomer);
    document.getElementById('cancelCustomerBtn').addEventListener('click', closeCustomerModal);

    // 销售单相关事件
    document.getElementById('clearInvoiceBtn').addEventListener('click', clearInvoiceForm);
    document.getElementById('saveInvoiceBtn').addEventListener('click', saveSalesInvoice);
    document.getElementById('addInvoiceItemBtn').addEventListener('click', addInvoiceItem);
    document.getElementById('customerSelect').addEventListener('change', onCustomerChange);
    document.getElementById('addCustomerFromInvoiceBtn').addEventListener('click', addCustomerFromInvoice);

    // 销售单搜索和筛选
    document.getElementById('invoiceSearchBtn').addEventListener('click', searchInvoices);
    document.getElementById('invoiceSearchInput').addEventListener('keyup', function(e) {
        if (e.key === 'Enter') {
            searchInvoices();
        }
    });
    document.getElementById('statusFilter').addEventListener('change', filterInvoices);

    // 销售单付款条件显示更新
    document.getElementById('paymentTerms').addEventListener('change', function() {
        document.getElementById('invoicePaymentTermsDisplay').textContent = getPaymentTermsText(this.value);
    });

    // 模态框关闭
    document.querySelectorAll('.close').forEach(btn => {
        btn.addEventListener('click', function() {
            const modal = this.closest('.modal');
            modal.style.display = 'none';
        });
    });

    // 退出登录
    document.getElementById('logoutBtn').addEventListener('click', logout);
}

// 标签页切换
function switchTab(tabName) {
    // 切换按钮状态
    document.querySelectorAll('.tab-btn').forEach(btn => {
        btn.classList.remove('active');
    });
    document.querySelector(`[data-tab="${tabName}"]`).classList.add('active');

    // 切换内容显示
    document.querySelectorAll('.tab-content').forEach(content => {
        content.classList.remove('active');
    });
    document.getElementById(tabName).classList.add('active');
}

// 加载客户列表
async function loadCustomers() {
    try {
        showLoading(true);

        // 这里应该调用后端接口获取客户列表
        // const response = await axios.get(`${API_BASE}/customer/list`);
        // customers = response.data;

        // 模拟客户数据
        const mockCustomers = [
            {
                id: 'C001',
                customerName: 'ABC科技有限公司',
                contactName: '张总',
                address: '北京市海淀区中关村大街123号',
                phone: '010-12345678',
                fax: '010-12345679',
                email: 'zhang@abc-tech.com',
                description: '高科技产品采购商，合作5年',
                creditLimit: 300000.00,
                paymentTerms: 'NET30',
                bankAccount: '工商银行',
                accountNumber: '6222020100012345678',
                createTime: '2024-01-10',
                status: 'active'
            },
            {
                id: 'C002',
                customerName: 'XYZ制造有限公司',
                contactName: '李经理',
                address: '上海市浦东新区张江高科技园区',
                phone: '021-87654321',
                fax: '021-87654322',
                email: 'li@xyz-manufacturing.com',
                description: '制造业客户，大批量采购',
                creditLimit: 500000.00,
                paymentTerms: 'NET60',
                bankAccount: '建设银行',
                accountNumber: '6227000123456789012',
                createTime: '2023-12-15',
                status: 'active'
            },
            {
                id: 'C003',
                customerName: 'DEF贸易公司',
                contactName: '王主管',
                address: '广州市天河区珠江新城',
                phone: '020-11223344',
                fax: '020-11223345',
                email: 'wang@def-trading.com',
                description: '贸易公司，小批量高频次采购',
                creditLimit: 150000.00,
                paymentTerms: 'NET15',
                bankAccount: '农业银行',
                accountNumber: '6228480123456789012',
                createTime: '2023-11-20',
                status: 'active'
            }
        ];

        customers = mockCustomers;
        filteredCustomers = [...customers];

        renderCustomers();
        updateCustomerStatistics();
        populateCustomerSelect();

    } catch (error) {
        console.error('加载客户列表失败:', error);
        showMessage('加载客户列表失败', 'error');
    } finally {
        showLoading(false);
    }
}

// 渲染客户列表
function renderCustomers() {
    const tbody = document.getElementById('customerTableBody');
    tbody.innerHTML = '';

    if (filteredCustomers.length === 0) {
        document.getElementById('customerEmptyState').style.display = 'block';
        document.getElementById('customerTable').style.display = 'none';
        return;
    }

    document.getElementById('customerEmptyState').style.display = 'none';
    document.getElementById('customerTable').style.display = 'table';

    filteredCustomers.forEach(customer => {
        const row = document.createElement('tr');
        row.innerHTML = `
            <td class="customer-id">${customer.id}</td>
            <td class="customer-name">${customer.customerName}</td>
            <td class="customer-contact">${customer.contactName}</td>
            <td class="customer-address" title="${customer.address}">${customer.address}</td>
            <td class="customer-phone">${customer.phone}</td>
            <td class="customer-email" onclick="sendEmail('${customer.email}')" title="${customer.email}">${customer.email}</td>
            <td>
                <div class="btn-group">
                    <button class="btn btn-sm btn-info" onclick="viewCustomer('${customer.id}')" title="查看详情">
                        <i class="fas fa-eye"></i>
                    </button>
                    <button class="btn btn-sm btn-warning" onclick="editCustomer('${customer.id}')" title="编辑">
                        <i class="fas fa-edit"></i>
                    </button>
                </div>
            </td>
        `;
        tbody.appendChild(row);
    });
}

// 更新客户统计
function updateCustomerStatistics() {
    const totalCustomers = customers.length;
    const activeCustomers = customers.filter(c => c.status === 'active').length;

    // 计算本月新增客户
    const currentMonth = new Date().getMonth();
    const currentYear = new Date().getFullYear();
    const newCustomers = customers.filter(c => {
        const createTime = new Date(c.createTime);
        return createTime.getMonth() === currentMonth && createTime.getFullYear() === currentYear;
    }).length;

    // 模拟本月销售金额
    const totalSales = 1580000;

    document.getElementById('totalCustomers').textContent = totalCustomers;
    document.getElementById('activeCustomers').textContent = activeCustomers;
    document.getElementById('newCustomers').textContent = newCustomers;
    document.getElementById('totalSales').textContent = `¥${(totalSales / 10000).toFixed(1)}万`;
}

// 填充客户选择下拉框
function populateCustomerSelect() {
    const select = document.getElementById('customerSelect');
    select.innerHTML = '<option value="">请选择客户</option>';

    customers.forEach(customer => {
        const option = document.createElement('option');
        option.value = customer.id;
        option.textContent = customer.customerName;
        option.dataset.contactName = customer.contactName;
        option.dataset.phone = customer.phone;
        option.dataset.creditLimit = customer.creditLimit;
        option.dataset.paymentTerms = customer.paymentTerms;
        select.appendChild(option);
    });
}

// 显示新增客户模态框
function showAddCustomerModal() {
    currentEditCustomerId = null;
    document.getElementById('customerModalTitle').innerHTML = '<i class="fas fa-building"></i> 新增客户';
    document.getElementById('customerForm').reset();
    document.getElementById('customerId').value = '';
    document.getElementById('customerModal').style.display = 'block';
}

// 编辑客户
function editCustomer(id) {
    currentEditCustomerId = id;
    const customer = customers.find(c => c.id === id);

    if (!customer) {
        showMessage('未找到客户信息', 'error');
        return;
    }

    document.getElementById('customerModalTitle').innerHTML = '<i class="fas fa-edit"></i> 编辑客户';

    // 填充表单数据
    document.getElementById('customerId').value = customer.id;
    document.getElementById('customerName').value = customer.customerName;
    document.getElementById('customerContactName').value = customer.contactName;
    document.getElementById('customerAddress').value = customer.address;
    document.getElementById('customerPhone').value = customer.phone;
    document.getElementById('customerFax').value = customer.fax || '';
    document.getElementById('customerEmail').value = customer.email || '';
    document.getElementById('customerDescription').value = customer.description || '';
    document.getElementById('customerCreditLimit').value = customer.creditLimit || '';
    document.getElementById('customerPaymentTerms').value = customer.paymentTerms || '';
    document.getElementById('customerBankAccount').value = customer.bankAccount || '';
    document.getElementById('customerAccountNumber').value = customer.accountNumber || '';

    document.getElementById('customerModal').style.display = 'block';
}

// 查看客户详情
function viewCustomer(id) {
    const customer = customers.find(c => c.id === id);
    if (!customer) {
        showMessage('未找到客户信息', 'error');
        return;
    }

    // 这里可以显示客户详情模态框，暂时使用alert
    alert(`客户详情：\n\n客户名称：${customer.customerName}\n联系人：${customer.contactName}\n电话：${customer.phone}\n地址：${customer.address}`);
}

// 保存客户
async function saveCustomer(e) {
    e.preventDefault();

    try {
        const formData = new FormData(e.target);
        const customerData = Object.fromEntries(formData.entries());

        // 验证必填字段
        if (!customerData.customerName || !customerData.contactName || !customerData.phone) {
            showMessage('请填写必填字段', 'warning');
            return;
        }

        // 检查重复
        if (!currentEditCustomerId) {
            const exists = customers.some(c =>
                c.customerName === customerData.customerName.trim() ||
                c.phone === customerData.phone.trim()
            );

            if (exists) {
                showMessage('客户名称或电话已存在，请检查后重新输入', 'error');
                return;
            }

            // 生成新的客户ID
            customerData.id = generateCustomerId();
            customerData.createTime = new Date().toISOString().split('T')[0];
            customerData.status = 'active';
        } else {
            customerData.id = currentEditCustomerId;
        }

        // 调用后端接口保存客户
        // const response = await axios.post(`${API_BASE}/customer/save`, customerData);

        // 模拟保存成功
        await new Promise(resolve => setTimeout(resolve, 1000));

        if (currentEditCustomerId) {
            // 更新现有客户
            const index = customers.findIndex(c => c.id === currentEditCustomerId);
            if (index !== -1) {
                customers[index] = { ...customers[index], ...customerData };
            }
            showMessage('客户信息更新成功', 'success');
        } else {
            // 添加新客户
            customers.push(customerData);
            showMessage('客户添加成功', 'success');
        }

        // 重新加载列表
        filteredCustomers = [...customers];
        renderCustomers();
        updateCustomerStatistics();
        populateCustomerSelect();
        closeCustomerModal();

    } catch (error) {
        console.error('保存客户失败:', error);
        showMessage('保存客户失败：' + (error.response?.data?.message || error.message), 'error');
    }
}

// 生成客户ID
function generateCustomerId() {
    const prefix = 'C';
    const maxId = customers.reduce((max, customer) => {
        const num = parseInt(customer.id.replace(prefix, ''));
        return isNaN(num) ? max : Math.max(max, num);
    }, 0);
    return prefix + String(maxId + 1).padStart(3, '0');
}

// 关闭客户模态框
function closeCustomerModal() {
    document.getElementById('customerModal').style.display = 'none';
    document.getElementById('customerForm').reset();
    currentEditCustomerId = null;
}

// 搜索客户
function searchCustomers() {
    const searchTerm = document.getElementById('customerSearchInput').value.trim().toLowerCase();

    if (!searchTerm) {
        filteredCustomers = [...customers];
    } else {
        filteredCustomers = customers.filter(customer =>
            customer.customerName.toLowerCase().includes(searchTerm) ||
            customer.contactName.toLowerCase().includes(searchTerm) ||
            customer.phone.includes(searchTerm) ||
            (customer.email && customer.email.toLowerCase().includes(searchTerm))
        );
    }

    renderCustomers();
}

// 刷新客户列表
function refreshCustomers() {
    loadCustomers();
}

// 导出客户
function exportCustomers() {
    try {
        if (filteredCustomers.length === 0) {
            showMessage('没有可导出的数据', 'warning');
            return;
        }

        const csvContent = generateCustomerCSV(filteredCustomers);
        downloadFile('customers.csv', csvContent, 'text/csv;charset=utf-8;');
        showMessage('导出成功', 'success');
    } catch (error) {
        console.error('导出失败:', error);
        showMessage('导出失败', 'error');
    }
}

// 生成客户CSV内容
function generateCustomerCSV(data) {
    const headers = ['客户ID', '客户名称', '联络人', '地址', '电话', '传真', '邮箱', '说明', '信用额度', '付款条件'];
    const csvRows = [headers.join(',')];

    data.forEach(customer => {
        const row = [
            customer.id,
            `"${customer.customerName}"`,
            `"${customer.contactName}"`,
            `"${customer.address}"`,
            customer.phone,
            customer.fax || '',
            customer.email || '',
            `"${customer.description || ''}"`,
            customer.creditLimit || '',
            getPaymentTermsText(customer.paymentTerms) || ''
        ];
        csvRows.push(row.join(','));
    });

    return '\ufeff' + csvRows.join('\n');
}

// 加载会计科目
async function loadAccounts() {
    try {
        // 这里应该调用后端接口获取会计科目列表
        // const response = await axios.get(`${API_BASE}/account/list`);
        // accounts = response.data;

        // 模拟会计科目数据（收入科目）
        accounts = [
            { id: 1, code: '6001', name: '主营业务收入', type: 'REVENUE' },
            { id: 2, code: '6051', name: '其他业务收入', type: 'REVENUE' },
            { id: 3, code: '6111', name: '投资收益', type: 'REVENUE' },
            { id: 4, code: '6301', name: '营业外收入', type: 'REVENUE' },
            { id: 5, code: '6401', name: '主营业务成本', type: 'EXPENSE' },
            { id: 6, code: '6402', name: '其他业务成本', type: 'EXPENSE' }
        ];

    } catch (error) {
        console.error('加载会计科目失败:', error);
        showMessage('加载会计科目失败', 'error');
    }
}

// 加载销售单列表
async function loadSalesInvoices() {
    try {
        // 这里应该调用后端接口获取销售单列表
        // const response = await axios.get(`${API_BASE}/sales/list`);
        // salesInvoices = response.data;

        // 模拟销售单数据
        const mockInvoices = [
            {
                id: 'SI20240122123456',
                customerId: 'C001',
                customerName: 'ABC科技有限公司',
                invoiceDate: '2024-01-20',
                project: '技术升级项目',
                paymentTerms: 'NET30',
                totalAmount: 80000.00,
                totalTaxAmount: 5600.00,
                totalIncludingTax: 85600.00,
                status: 'confirmed',
                description: '软件技术服务销售'
            },
            {
                id: 'SI20240121112233',
                customerId: 'C002',
                customerName: 'XYZ制造有限公司',
                invoiceDate: '2024-01-19',
                project: '设备采购项目',
                paymentTerms: 'NET60',
                totalAmount: 150000.00,
                totalTaxAmount: 13500.00,
                totalIncludingTax: 163500.00,
                status: 'shipped',
                description: '设备销售'
            },
            {
                id: 'SI20240120998877',
                customerId: 'C003',
                customerName: 'DEF贸易公司',
                invoiceDate: '2024-01-18',
                project: '常规订单',
                paymentTerms: 'NET15',
                totalAmount: 25000.00,
                totalTaxAmount: 1750.00,
                totalIncludingTax: 26750.00,
                status: 'paid',
                description: '常规产品销售'
            }
        ];

        salesInvoices = mockInvoices;
        filteredInvoices = [...salesInvoices];

        renderInvoices();

    } catch (error) {
        console.error('加载销售单失败:', error);
        showMessage('加载销售单失败', 'error');
    }
}

// 渲染销售单列表
function renderInvoices() {
    const tbody = document.getElementById('invoiceTableBody');
    tbody.innerHTML = '';

    if (filteredInvoices.length === 0) {
        document.getElementById('invoiceEmptyState').style.display = 'block';
        document.getElementById('invoiceTable').style.display = 'none';
        return;
    }

    document.getElementById('invoiceEmptyState').style.display = 'none';
    document.getElementById('invoiceTable').style.display = 'table';

    filteredInvoices.forEach(invoice => {
        const row = document.createElement('tr');
        row.innerHTML = `
            <td class="invoice-id">${invoice.id}</td>
            <td class="customer-name">${invoice.customerName}</td>
            <td>${invoice.invoiceDate}</td>
            <td>${invoice.project || '-'}</td>
            <td class="invoice-amount">¥${invoice.totalIncludingTax.toFixed(2)}</td>
            <td><span class="invoice-status status-${invoice.status}">${getInvoiceStatusText(invoice.status)}</span></td>
            <td class="payment-terms">${getPaymentTermsText(invoice.paymentTerms)}</td>
            <td>
                <div class="btn-group">
                    <button class="btn btn-sm btn-info" onclick="viewInvoice('${invoice.id}')" title="查看详情">
                        <i class="fas fa-eye"></i>
                    </button>
                    <button class="btn btn-sm btn-warning" onclick="editInvoice('${invoice.id}')" title="编辑">
                        <i class="fas fa-edit"></i>
                    </button>
                </div>
            </td>
        `;
        tbody.appendChild(row);
    });
}

// 获取销售单状态文本
function getInvoiceStatusText(status) {
    const statusMap = {
        'draft': '草稿',
        'confirmed': '已确认',
        'shipped': '已发货',
        'paid': '已付款',
        'cancelled': '已取消'
    };
    return statusMap[status] || status;
}

// 客户选择变化处理
function onCustomerChange() {
    const select = document.getElementById('customerSelect');
    const selectedOption = select.options[select.selectedIndex];

    if (selectedOption.value) {
        // 显示客户信息
        document.getElementById('customerInfo').style.display = 'block';
        document.getElementById('selectedCustomerContact').textContent = selectedOption.dataset.contactName;
        document.getElementById('selectedCustomerPhone').textContent = selectedOption.dataset.phone;
        document.getElementById('selectedCustomerCredit').textContent =
            selectedOption.dataset.creditLimit ? `¥${parseFloat(selectedOption.dataset.creditLimit).toFixed(2)}` : '未设置';

        // 设置默认付款条件
        const customerPaymentTerms = selectedOption.dataset.paymentTerms;
        if (customerPaymentTerms) {
            document.getElementById('paymentTerms').value = customerPaymentTerms;
            document.getElementById('invoicePaymentTermsDisplay').textContent = getPaymentTermsText(customerPaymentTerms);
        }
    } else {
        document.getElementById('customerInfo').style.display = 'none';
        document.getElementById('paymentTerms').value = '';
        document.getElementById('invoicePaymentTermsDisplay').textContent = '-';
    }
}

// 从销售单页面新增客户
function addCustomerFromInvoice() {
    // 切换到客户管理标签页
    switchTab('customer-management');
    // 显示新增客户模态框
    setTimeout(() => {
        showAddCustomerModal();
    }, 300);
}

// 添加销售单项目
function addInvoiceItem() {
    invoiceItemCount++;
    const item = {
        id: invoiceItemCount,
        product: '',
        quantity: 1,
        unitPrice: 0,
        taxRate: 13, // 默认13%税率
        taxAmount: 0,
        totalAmount: 0,
        revenueAccount: ''
    };

    invoiceItems.push(item);

    const container = document.getElementById('invoiceItemsContainer');
    const itemElement = document.createElement('div');
    itemElement.className = 'invoice-item';
    itemElement.dataset.itemId = item.id;

    itemElement.innerHTML = `
        <input type="text" placeholder="产品/服务名称" value="${item.product}"
               onchange="updateInvoiceItem(${item.id}, 'product', this.value)">
        <input type="number" min="1" value="${item.quantity}"
               onchange="updateInvoiceItem(${item.id}, 'quantity', parseFloat(this.value) || 1)">
        <input type="number" min="0" step="0.01" value="${item.unitPrice}"
               onchange="updateInvoiceItem(${item.id}, 'unitPrice', parseFloat(this.value) || 0)">
        <select onchange="updateInvoiceItem(${item.id}, 'taxRate', parseFloat(this.value))">
            <option value="0" ${item.taxRate === 0 ? 'selected' : ''}>免税</option>
            <option value="3" ${item.taxRate === 3 ? 'selected' : ''}>3%</option>
            <option value="6" ${item.taxRate === 6 ? 'selected' : ''}>6%</option>
            <option value="9" ${item.taxRate === 9 ? 'selected' : ''}>9%</option>
            <option value="13" ${item.taxRate === 13 ? 'selected' : ''}>13%</option>
        </select>
        <input type="text" readonly class="tax-amount" value="¥${item.taxAmount.toFixed(2)}">
        <input type="text" readonly class="total-amount" value="¥${item.totalAmount.toFixed(2)}">
        <select onchange="updateInvoiceItem(${item.id}, 'revenueAccount', this.value)">
            <option value="">选择科目</option>
        </select>
        <div class="item-actions">
            <button class="btn btn-sm btn-danger" onclick="removeInvoiceItem(${item.id})">
                <i class="fas fa-trash"></i>
            </button>
        </div>
    `;

    // 填充收入科目选项
    const accountSelect = itemElement.querySelector('select:last-of-type');
    accounts.forEach(account => {
        const option = document.createElement('option');
        option.value = account.id;
        option.textContent = `${account.code} - ${account.name}`;
        accountSelect.appendChild(option);
    });

    container.appendChild(itemElement);

    // 计算汇总
    calculateInvoiceSummary();
}

// 更新销售单项目
function updateInvoiceItem(itemId, field, value) {
    const item = invoiceItems.find(i => i.id === itemId);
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
    calculateInvoiceSummary();
}

// 删除销售单项目
function removeInvoiceItem(itemId) {
    invoiceItems = invoiceItems.filter(item => item.id !== itemId);

    const itemElement = document.querySelector(`[data-item-id="${itemId}"]`);
    if (itemElement) {
        itemElement.remove();
    }

    calculateInvoiceSummary();
}

// 计算销售单汇总
function calculateInvoiceSummary() {
    const totalAmount = invoiceItems.reduce((sum, item) => sum + (item.quantity * item.unitPrice), 0);
    const totalTaxAmount = invoiceItems.reduce((sum, item) => sum + item.taxAmount, 0);
    const totalIncludingTax = totalAmount + totalTaxAmount;

    document.getElementById('invoiceTotalAmount').textContent = `¥${totalAmount.toFixed(2)}`;
    document.getElementById('invoiceTotalTaxAmount').textContent = `¥${totalTaxAmount.toFixed(2)}`;
    document.getElementById('invoiceTotalIncludingTax').textContent = `¥${totalIncludingTax.toFixed(2)}`;
}

// 清空销售单表单
function clearInvoiceForm() {
    document.getElementById('salesInvoiceForm').reset();
    document.getElementById('invoiceId').value = generateInvoiceId();
    document.getElementById('customerInfo').style.display = 'none';
    document.getElementById('invoicePaymentTermsDisplay').textContent = '-';

    // 设置默认日期
    const today = new Date();
    document.getElementById('invoiceDate').value = formatDate(today);

    // 清空销售单项目
    invoiceItems = [];
    invoiceItemCount = 0;
    document.getElementById('invoiceItemsContainer').innerHTML = '';

    // 重置汇总
    calculateInvoiceSummary();

    // 添加默认销售单项目
    addInvoiceItem();
}

// 保存销售单
async function saveSalesInvoice() {
    try {
        // 验证表单
        if (!validateInvoiceForm()) {
            return;
        }

        showLoading(true, '保存销售单中...');

        const formData = new FormData(document.getElementById('salesInvoiceForm'));
        const invoiceData = Object.fromEntries(formData.entries());

        // 添加销售单项目
        invoiceData.items = invoiceItems.map(item => ({
            product: item.product,
            quantity: item.quantity,
            unitPrice: item.unitPrice,
            taxRate: item.taxRate,
            taxAmount: item.taxAmount,
            totalAmount: item.totalAmount,
            revenueAccount: item.revenueAccount
        }));

        // 计算汇总数据
        invoiceData.totalAmount = invoiceItems.reduce((sum, item) => sum + (item.quantity * item.unitPrice), 0);
        invoiceData.totalTaxAmount = invoiceItems.reduce((sum, item) => sum + item.taxAmount, 0);
        invoiceData.totalIncludingTax = invoiceData.totalAmount + invoiceData.totalTaxAmount;
        invoiceData.status = 'confirmed';
        invoiceData.createTime = new Date().toISOString();

        // 调用后端接口保存销售单
        // const response = await axios.post(`${API_BASE}/sales/save`, invoiceData);

        // 模拟保存成功
        await new Promise(resolve => setTimeout(resolve, 1500));

        // 添加到销售单列表
        if (currentEditInvoiceId) {
            // 更新现有销售单
            const index = salesInvoices.findIndex(i => i.id === currentEditInvoiceId);
            if (index !== -1) {
                salesInvoices[index] = { ...salesInvoices[index], ...invoiceData };
            }
            showMessage('销售单更新成功', 'success');
        } else {
            // 添加新销售单
            invoiceData.id = document.getElementById('invoiceId').value;
            // 从客户信息中获取客户名称
            const customer = customers.find(c => c.id === invoiceData.customerId);
            if (customer) {
                invoiceData.customerName = customer.customerName;
            }
            salesInvoices.unshift(invoiceData);
            showMessage('销售单保存成功', 'success');
        }

        // 重新加载列表
        filteredInvoices = [...salesInvoices];
        renderInvoices();

        // 清空表单
        clearInvoiceForm();

    } catch (error) {
        console.error('保存销售单失败:', error);
        showMessage('保存销售单失败：' + (error.response?.data?.message || error.message), 'error');
    } finally {
        showLoading(false);
    }
}

// 验证销售单表单
function validateInvoiceForm() {
    const customerId = document.getElementById('customerSelect').value;
    const invoiceDate = document.getElementById('invoiceDate').value;
    const paymentTerms = document.getElementById('paymentTerms').value;

    if (!customerId) {
        showMessage('请选择客户', 'warning');
        return false;
    }

    if (!invoiceDate) {
        showMessage('请选择销售日期', 'warning');
        return false;
    }

    if (!paymentTerms) {
        showMessage('请选择付款条件', 'warning');
        return false;
    }

    if (invoiceItems.length === 0) {
        showMessage('请添加至少一个销售项目', 'warning');
        return false;
    }

    // 验证销售项目
    for (const item of invoiceItems) {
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
        if (!item.revenueAccount) {
            showMessage('请选择收入科目', 'warning');
            return false;
        }
    }

    return true;
}

// 生成销售单号
function generateInvoiceId() {
    const now = new Date();
    const year = now.getFullYear();
    const month = String(now.getMonth() + 1).padStart(2, '0');
    const day = String(now.getDate()).padStart(2, '0');
    const time = String(now.getTime()).slice(-6);
    return `SI${year}${month}${day}${time}`;
}

// 搜索销售单
function searchInvoices() {
    const searchTerm = document.getElementById('invoiceSearchInput').value.trim().toLowerCase();

    if (!searchTerm) {
        filteredInvoices = [...salesInvoices];
    } else {
        filteredInvoices = salesInvoices.filter(invoice =>
            invoice.id.toLowerCase().includes(searchTerm) ||
            invoice.customerName.toLowerCase().includes(searchTerm) ||
            (invoice.project && invoice.project.toLowerCase().includes(searchTerm))
        );
    }

    renderInvoices();
}

// 筛选销售单
function filterInvoices() {
    const statusFilter = document.getElementById('statusFilter').value;

    if (!statusFilter) {
        filteredInvoices = [...salesInvoices];
    } else {
        filteredInvoices = salesInvoices.filter(invoice => invoice.status === statusFilter);
    }

    renderInvoices();
}

// 查看销售单详情
function viewInvoice(invoiceId) {
    const invoice = salesInvoices.find(i => i.id === invoiceId);
    if (!invoice) return;

    // 这里可以显示销售单详情模态框，暂时使用alert
    alert(`销售单详情：\n\n销售单号：${invoice.id}\n客户名称：${invoice.customerName}\n销售日期：${invoice.invoiceDate}\n项目：${invoice.project}\n发票金额：¥${invoice.totalIncludingTax.toFixed(2)}\n状态：${getInvoiceStatusText(invoice.status)}`);
}

// 编辑销售单
function editInvoice(invoiceId) {
    const invoice = salesInvoices.find(i => i.id === invoiceId);
    if (!invoice) {
        showMessage('未找到销售单信息', 'error');
        return;
    }

    currentEditInvoiceId = invoiceId;

    // 切换到销售单标签页
    switchTab('sales-invoice');

    // 填充表单数据
    setTimeout(() => {
        document.getElementById('invoiceId').value = invoice.id;
        document.getElementById('customerSelect').value = invoice.customerId;
        document.getElementById('invoiceDate').value = invoice.invoiceDate;
        document.getElementById('projectId').value = invoice.project || '';
        document.getElementById('paymentTerms').value = invoice.paymentTerms;
        document.getElementById('description').value = invoice.description || '';

        // 触发客户选择变化事件
        onCustomerChange();

        // 清空现有项目并添加模拟项目
        invoiceItems = [];
        invoiceItemCount = 0;
        document.getElementById('invoiceItemsContainer').innerHTML = '';
        addInvoiceItem(); // 添加一个默认项目

        showMessage('正在加载销售单数据...', 'info');
    }, 300);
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