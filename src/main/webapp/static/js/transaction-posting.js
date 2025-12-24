// 交易过账页面 JavaScript

// 全局变量
let transactions = []; // 待过账交易列表
let selectedTransactions = new Set(); // 选中的交易ID
let journalEntries = []; // 分录列表
let accounts = []; // 会计科目列表
let currentPage = 1;
let pageSize = 10;
let totalPages = 1;

// API 基础URL
const API_BASE = '/api'; // 根据实际后端配置调整

// 页面加载完成后初始化
document.addEventListener('DOMContentLoaded', function() {
    initPage();
});

// 初始化页面
function initPage() {
    loadCurrentUser();
    loadAccounts();
    loadTransactions();
    bindEvents();

    // 设置默认日期范围（本月）
    const today = new Date();
    const firstDay = new Date(today.getFullYear(), today.getMonth(), 1);
    document.getElementById('dateFrom').value = formatDate(firstDay);
    document.getElementById('dateTo').value = formatDate(today);
}

// 加载当前用户信息
function loadCurrentUser() {
    const user = localStorage.getItem('currentUser') || '管理员';
    document.getElementById('currentUser').textContent = user;
}

// 绑定事件
function bindEvents() {
    // 搜索和重置按钮
    document.getElementById('searchBtn').addEventListener('click', loadTransactions);
    document.getElementById('resetBtn').addEventListener('click', resetFilters);

    // 全选复选框
    document.getElementById('selectAll').addEventListener('change', toggleSelectAll);

    // 添加分录行按钮
    document.getElementById('addEntryBtn').addEventListener('click', addJournalRow);
    document.getElementById('clearEntryBtn').addEventListener('click', clearJournalEntries);

    // 过账按钮
    document.getElementById('postBtn').addEventListener('click', confirmPostTransactions);

    // 模态框关闭按钮
    document.querySelectorAll('.close').forEach(btn => {
        btn.addEventListener('click', closeModal);
    });

    // 确认过账按钮
    document.getElementById('confirmPost').addEventListener('click', postTransactions);

    // 分页按钮
    document.getElementById('prevPage').addEventListener('click', previousPage);
    document.getElementById('nextPage').addEventListener('click', nextPage);

    // 取消过账按钮
    document.getElementById('cancelPost').addEventListener('click', closeModal);

    // 退出登录
    document.getElementById('logoutBtn').addEventListener('click', logout);
}

// 加载会计科目
async function loadAccounts() {
    try {
        // 这里应该调用后端接口获取科目列表
        // const response = await axios.get(`${API_BASE}/account/list`);
        // accounts = response.data;

        // 模拟数据
        accounts = [
            { id: 1, code: '1001', name: '库存现金', type: 'ASSET' },
            { id: 2, code: '1002', name: '银行存款', type: 'ASSET' },
            { id: 3, code: '1121', name: '应收账款', type: 'ASSET' },
            { id: 4, code: '1401', name: '原材料', type: 'ASSET' },
            { id: 5, code: '1403', name: '库存商品', type: 'ASSET' },
            { id: 6, code: '2202', name: '应付账款', type: 'LIABILITY' },
            { id: 7, code: '4001', name: '实收资本', type: 'EQUITY' },
            { id: 8, code: '5001', name: '生产成本', type: 'EXPENSE' },
            { id: 9, code: '6001', name: '主营业务收入', type: 'REVENUE' },
            { id: 10, code: '6401', name: '主营业务成本', type: 'EXPENSE' }
        ];

        // 填充客户/供应商下拉框
        populateCustomerSupplierSelect();

    } catch (error) {
        console.error('加载会计科目失败:', error);
        showMessage('加载会计科目失败', 'error');
    }
}

// 加载交易列表
async function loadTransactions() {
    try {
        showLoading(true);

        const filters = getFilters();

        // 这里应该调用后端接口获取待过账交易列表
        // const response = await axios.get(`${API_BASE}/transaction/pending`, { params: filters });
        // const data = response.data;

        // 模拟数据
        const mockData = {
            transactions: [
                {
                    id: 1,
                    date: '2024-01-15',
                    number: 'P001',
                    customerSupplier: 'ABC供应商',
                    project: '原材料采购',
                    period: '2024-01',
                    productService: '钢材',
                    quantity: 100,
                    unitPrice: 50.00,
                    totalAmount: 5000.00,
                    type: 'purchase',
                    status: 'pending'
                },
                {
                    id: 2,
                    date: '2024-01-16',
                    number: 'S001',
                    customerSupplier: 'XYZ客户',
                    project: '产品销售',
                    period: '2024-01',
                    productService: '机械零件',
                    quantity: 20,
                    unitPrice: 200.00,
                    totalAmount: 4000.00,
                    type: 'sales',
                    status: 'pending'
                },
                {
                    id: 3,
                    date: '2024-01-17',
                    number: 'P002',
                    customerSupplier: 'DEF供应商',
                    project: '办公用品采购',
                    period: '2024-01',
                    productService: '办公耗材',
                    quantity: 50,
                    unitPrice: 10.00,
                    totalAmount: 500.00,
                    type: 'purchase',
                    status: 'pending'
                }
            ],
            total: 3,
            page: 1,
            pageSize: 10
        };

        transactions = mockData.transactions;
        totalPages = Math.ceil(mockData.total / mockData.pageSize);

        renderTransactions();
        updatePagination();

    } catch (error) {
        console.error('加载交易列表失败:', error);
        showMessage('加载交易列表失败', 'error');
    } finally {
        showLoading(false);
    }
}

// 获取筛选条件
function getFilters() {
    return {
        dateFrom: document.getElementById('dateFrom').value,
        dateTo: document.getElementById('dateTo').value,
        customerSupplier: document.getElementById('customerSupplier').value,
        type: document.getElementById('transactionType').value,
        page: currentPage,
        pageSize: pageSize
    };
}

// 重置筛选条件
function resetFilters() {
    document.getElementById('dateFrom').value = '';
    document.getElementById('dateTo').value = '';
    document.getElementById('customerSupplier').value = '';
    document.getElementById('transactionType').value = '';
    currentPage = 1;
    loadTransactions();
}

// 渲染交易列表
function renderTransactions() {
    const tbody = document.getElementById('transactionsBody');
    tbody.innerHTML = '';

    if (transactions.length === 0) {
        tbody.innerHTML = `
            <tr>
                <td colspan="12" class="text-center">
                    <div class="empty-state">
                        <i class="fas fa-inbox"></i>
                        <p>暂无待过账交易</p>
                    </div>
                </td>
            </tr>
        `;
        return;
    }

    transactions.forEach(transaction => {
        const row = document.createElement('tr');
        row.className = selectedTransactions.has(transaction.id) ? 'selected' : '';
        row.innerHTML = `
            <td>
                <input type="checkbox"
                       value="${transaction.id}"
                       ${selectedTransactions.has(transaction.id) ? 'checked' : ''}
                       onchange="toggleTransactionSelection(${transaction.id})">
            </td>
            <td>${transaction.date}</td>
            <td>${transaction.number}</td>
            <td>${transaction.customerSupplier}</td>
            <td>${transaction.project}</td>
            <td>${transaction.period}</td>
            <td>${transaction.productService}</td>
            <td>${transaction.quantity}</td>
            <td>¥${transaction.unitPrice.toFixed(2)}</td>
            <td>¥${transaction.totalAmount.toFixed(2)}</td>
            <td><span class="status-${transaction.status}">${getStatusText(transaction.status)}</span></td>
            <td>
                <button class="btn btn-sm btn-primary" onclick="loadJournalEntriesForTransaction(${transaction.id})">
                    <i class="fas fa-edit"></i> 编辑
                </button>
            </td>
        `;
        tbody.appendChild(row);
    });

    // 更新计数
    document.getElementById('totalCount').textContent = transactions.length;
}

// 获取状态文本
function getStatusText(status) {
    const statusMap = {
        'pending': '待过账',
        'posted': '已过账'
    };
    return statusMap[status] || status;
}

// 切换交易选择
function toggleTransactionSelection(transactionId) {
    if (selectedTransactions.has(transactionId)) {
        selectedTransactions.delete(transactionId);
    } else {
        selectedTransactions.add(transactionId);
    }

    updateSelectionUI();
}

// 全选/取消全选
function toggleSelectAll() {
    const selectAll = document.getElementById('selectAll').checked;

    if (selectAll) {
        transactions.forEach(t => selectedTransactions.add(t.id));
    } else {
        selectedTransactions.clear();
    }

    renderTransactions();
    updateSelectionUI();
}

// 更新选择UI
function updateSelectionUI() {
    const hasSelection = selectedTransactions.size > 0;

    // 更新按钮状态
    document.getElementById('addEntryBtn').disabled = !hasSelection;
    document.getElementById('clearEntryBtn').disabled = !hasSelection;
    document.getElementById('postBtn').disabled = !hasSelection || !isJournalBalanced();

    // 更新选择统计
    const selectedCount = selectedTransactions.size;
    const selectedTotal = Array.from(selectedTransactions)
        .map(id => transactions.find(t => t.id === id)?.totalAmount || 0)
        .reduce((sum, amount) => sum + amount, 0);

    // 这里可以更新选择统计显示
}

// 为选中交易生成分录
function loadJournalEntries() {
    if (selectedTransactions.size === 0) {
        showMessage('请先选择交易记录', 'warning');
        return;
    }

    // 清空现有分录
    journalEntries = [];

    // 为每个选中的交易生成默认分录
    selectedTransactions.forEach(transactionId => {
        const transaction = transactions.find(t => t.id === transactionId);
        if (transaction) {
            generateDefaultJournalEntries(transaction);
        }
    });

    renderJournalEntries();
    updateJournalSummary();

    // 显示选中交易信息
    showSelectedTransactionInfo();
}

// 生成默认分录
function generateDefaultJournalEntries(transaction) {
    if (transaction.type === 'purchase') {
        // 采购分录：借：原材料/库存商品 贷：应付账款
        journalEntries.push({
            transactionId: transaction.id,
            accountId: findAccountByCode('1403')?.id || 5, // 库存商品
            accountCode: '1403',
            accountName: '库存商品',
            debitAmount: transaction.totalAmount,
            creditAmount: 0,
            description: `采购${transaction.productService}`
        });

        journalEntries.push({
            transactionId: transaction.id,
            accountId: findAccountByCode('2202')?.id || 6, // 应付账款
            accountCode: '2202',
            accountName: '应付账款',
            debitAmount: 0,
            creditAmount: transaction.totalAmount,
            description: `应付${transaction.customerSupplier}款项`
        });
    } else if (transaction.type === 'sales') {
        // 销售分录：借：应收账款 贷：主营业务收入
        journalEntries.push({
            transactionId: transaction.id,
            accountId: findAccountByCode('1121')?.id || 3, // 应收账款
            accountCode: '1121',
            accountName: '应收账款',
            debitAmount: transaction.totalAmount,
            creditAmount: 0,
            description: `${transaction.customerSupplier}应收账款`
        });

        journalEntries.push({
            transactionId: transaction.id,
            accountId: findAccountByCode('6001')?.id || 9, // 主营业务收入
            accountCode: '6001',
            accountName: '主营业务收入',
            debitAmount: 0,
            creditAmount: transaction.totalAmount,
            description: `销售${transaction.productService}收入`
        });
    }
}

// 根据科目编码查找科目
function findAccountByCode(code) {
    return accounts.find(acc => acc.code === code);
}

// 显示选中交易信息
function showSelectedTransactionInfo() {
    const infoDiv = document.getElementById('selectedTransactionInfo');
    infoDiv.style.display = 'block';

    const selectedIds = Array.from(selectedTransactions);
    const totalAmount = selectedIds
        .map(id => transactions.find(t => t.id === id)?.totalAmount || 0)
        .reduce((sum, amount) => sum + amount, 0);

    document.getElementById('selectedTransNo').textContent = selectedIds.join(', ');
    document.getElementById('selectedCustomer').textContent = `${selectedIds.length}笔交易`;
    document.getElementById('selectedAmount').textContent = `¥${totalAmount.toFixed(2)}`;
}

// 添加分录行
function addJournalRow() {
    const entry = {
        transactionId: Array.from(selectedTransactions)[0],
        accountId: null,
        accountCode: '',
        accountName: '',
        debitAmount: 0,
        creditAmount: 0,
        description: ''
    };

    journalEntries.push(entry);
    renderJournalEntries();
}

// 清空分录
function clearJournalEntries() {
    journalEntries = [];
    renderJournalEntries();
    updateJournalSummary();
    document.getElementById('selectedTransactionInfo').style.display = 'none';
}

// 渲染分录表格
function renderJournalEntries() {
    const tbody = document.getElementById('journalBody');
    tbody.innerHTML = '';

    if (journalEntries.length === 0) {
        tbody.innerHTML = `
            <tr>
                <td colspan="6" class="text-center">
                    <div class="empty-state">
                        <i class="fas fa-file-alt"></i>
                        <p>请先选择交易记录生成分录</p>
                    </div>
                </td>
            </tr>
        `;
        return;
    }

    journalEntries.forEach((entry, index) => {
        const row = document.createElement('tr');
        row.innerHTML = `
            <td>
                <input type="text"
                       value="${entry.accountCode}"
                       placeholder="科目编码"
                       onchange="updateJournalAccount(${index}, this.value)">
            </td>
            <td>${entry.accountName}</td>
            <td>
                <input type="number"
                       value="${entry.debitAmount}"
                       step="0.01"
                       min="0"
                       onchange="updateJournalAmount(${index}, 'debit', this.value)">
            </td>
            <td>
                <input type="number"
                       value="${entry.creditAmount}"
                       step="0.01"
                       min="0"
                       onchange="updateJournalAmount(${index}, 'credit', this.value)">
            </td>
            <td>
                <input type="text"
                       value="${entry.description}"
                       placeholder="摘要"
                       onchange="updateJournalDescription(${index}, this.value)">
            </td>
            <td>
                <button class="btn btn-sm btn-danger" onclick="removeJournalRow(${index})">
                    <i class="fas fa-trash"></i>
                </button>
            </td>
        `;
        tbody.appendChild(row);
    });
}

// 更新分录科目
function updateJournalAccount(index, accountCode) {
    const account = accounts.find(acc => acc.code === accountCode);
    if (account) {
        journalEntries[index].accountId = account.id;
        journalEntries[index].accountCode = account.code;
        journalEntries[index].accountName = account.name;
    } else {
        journalEntries[index].accountId = null;
        journalEntries[index].accountName = '';
    }
    renderJournalEntries();
}

// 更新分录金额
function updateJournalAmount(index, type, value) {
    const amount = parseFloat(value) || 0;
    if (type === 'debit') {
        journalEntries[index].debitAmount = amount;
        journalEntries[index].creditAmount = 0; // 确保借方贷方不冲突
    } else {
        journalEntries[index].creditAmount = amount;
        journalEntries[index].debitAmount = 0; // 确保借方贷方不冲突
    }
    updateJournalSummary();
}

// 更新分录摘要
function updateJournalDescription(index, description) {
    journalEntries[index].description = description;
}

// 删除分录行
function removeJournalRow(index) {
    journalEntries.splice(index, 1);
    renderJournalEntries();
    updateJournalSummary();
}

// 更新分录汇总
function updateJournalSummary() {
    const totalDebit = journalEntries.reduce((sum, entry) => sum + entry.debitAmount, 0);
    const totalCredit = journalEntries.reduce((sum, entry) => sum + entry.creditAmount, 0);

    document.getElementById('totalDebit').textContent = totalDebit.toFixed(2);
    document.getElementById('totalCredit').textContent = totalCredit.toFixed(2);

    // 更新平衡状态
    const balanced = Math.abs(totalDebit - totalCredit) < 0.01;
    const balanceStatus = document.getElementById('balanceStatus');

    if (balanced) {
        balanceStatus.className = 'balance-status balanced';
        balanceStatus.textContent = '✓ 借贷平衡';
    } else {
        balanceStatus.className = 'balance-status unbalanced';
        balanceStatus.textContent = '✗ 借贷不平衡';
    }

    // 更新过账按钮状态
    document.getElementById('postBtn').disabled =
        selectedTransactions.size === 0 ||
        journalEntries.length === 0 ||
        !balanced;
}

// 检查分录是否平衡
function isJournalBalanced() {
    const totalDebit = journalEntries.reduce((sum, entry) => sum + entry.debitAmount, 0);
    const totalCredit = journalEntries.reduce((sum, entry) => sum + entry.creditAmount, 0);
    return Math.abs(totalDebit - totalCredit) < 0.01;
}

// 确认过账对话框
function confirmPostTransactions() {
    if (!isJournalBalanced()) {
        showMessage('借贷不平衡，无法过账', 'error');
        return;
    }

    // 填充确认信息
    const selectedCount = selectedTransactions.size;
    const totalDebit = journalEntries.reduce((sum, entry) => sum + entry.debitAmount, 0);
    const totalCredit = journalEntries.reduce((sum, entry) => sum + entry.creditAmount, 0);

    document.getElementById('confirm-count').textContent = selectedCount;
    document.getElementById('confirm-debit').textContent = `¥${totalDebit.toFixed(2)}`;
    document.getElementById('confirm-credit').textContent = `¥${totalCredit.toFixed(2)}`;

    // 显示模态框
    document.getElementById('confirmPostModal').style.display = 'block';
}

// 执行过账
async function postTransactions() {
    try {
        showLoading(true);

        // 准备过账数据
        const postData = {
            transactionIds: Array.from(selectedTransactions),
            journalEntries: journalEntries,
            postDate: new Date().toISOString().split('T')[0]
        };

        // 调用后端接口
        // const response = await axios.post(`${API_BASE}/transaction/post`, postData);

        // 模拟成功
        await new Promise(resolve => setTimeout(resolve, 1000));

        showMessage('过账成功！', 'success');

        // 关闭模态框
        closeModal();

        // 刷新数据
        selectedTransactions.clear();
        journalEntries = [];
        loadTransactions();
        renderJournalEntries();
        updateJournalSummary();
        document.getElementById('selectedTransactionInfo').style.display = 'none';

    } catch (error) {
        console.error('过账失败:', error);
        showMessage('过账失败：' + (error.response?.data?.message || error.message), 'error');
    } finally {
        showLoading(false);
    }
}

// 关闭模态框
function closeModal() {
    document.querySelectorAll('.modal').forEach(modal => {
        modal.style.display = 'none';
    });
}

// 填充客户/供应商下拉框
function populateCustomerSupplierSelect() {
    const select = document.getElementById('customerSupplier');

    // 这里应该从后端获取客户和供应商列表
    // 模拟数据
    const customers = ['ABC供应商', 'XYZ客户', 'DEF供应商', 'GHI客户'];

    customers.forEach(name => {
        const option = document.createElement('option');
        option.value = name;
        option.textContent = name;
        select.appendChild(option);
    });
}

// 刷新交易列表
function refreshTransactions() {
    loadTransactions();
}

// 更新分页信息
function updatePagination() {
    document.getElementById('pageInfo').textContent = `第 ${currentPage} 页，共 ${totalPages} 页`;
    document.getElementById('prevPage').disabled = currentPage <= 1;
    document.getElementById('nextPage').disabled = currentPage >= totalPages;
}

// 上一页
function previousPage() {
    if (currentPage > 1) {
        currentPage--;
        loadTransactions();
    }
}

// 下一页
function nextPage() {
    if (currentPage < totalPages) {
        currentPage++;
        loadTransactions();
    }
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
    const messageDiv = document.getElementById('message');
    messageDiv.textContent = message;
    messageDiv.className = `message ${type} show`;

    setTimeout(() => {
        messageDiv.classList.remove('show');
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