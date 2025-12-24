// 对账页面 JavaScript

// 全局变量
let accounts = []; // 账户列表
let debitTransactions = []; // 借方交易列表
let creditTransactions = []; // 贷方交易列表
let selectedDebitTransactions = new Set(); // 选中的借方交易
let selectedCreditTransactions = new Set(); // 选中的贷方交易
let currentAccount = null; // 当前对账账户
let openingBalance = 0; // 期初余额
let closingBalance = 0; // 期末余额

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
    bindEvents();

    // 设置默认结账日期为今天
    const today = new Date();
    document.getElementById('reconciliationDate').value = formatDate(today);
}

// 加载当前用户信息
function loadCurrentUser() {
    const user = localStorage.getItem('currentUser') || '管理员';
    document.getElementById('currentUser').textContent = user;
}

// 绑定事件
function bindEvents() {
    // 开始对账按钮
    document.getElementById('startReconciliation').addEventListener('click', startReconciliation);

    // 刷新账户按钮
    document.getElementById('refreshAccount').addEventListener('click', loadAccounts);

    // 账户选择变化
    document.getElementById('accountSelect').addEventListener('change', onAccountChange);

    // 结账日期变化
    document.getElementById('reconciliationDate').addEventListener('change', onDateChange);

    // 期末余额输入
    document.getElementById('closingBalance').addEventListener('input', onBalanceChange);

    // 全选按钮
    document.getElementById('selectAllDebit').addEventListener('click', () => selectAllTransactions('debit'));
    document.getElementById('selectAllCredit').addEventListener('click', () => selectAllTransactions('credit'));
    document.getElementById('clearSelection').addEventListener('click', clearAllSelection);

    // 全选复选框
    document.getElementById('selectAllDebitCheckbox').addEventListener('change', () => toggleSelectAll('debit'));
    document.getElementById('selectAllCreditCheckbox').addEventListener('change', () => toggleSelectAll('credit'));

    // 完成对账按钮
    document.getElementById('completeReconciliation').addEventListener('click', showConfirmDialog);

    // 确认对话框按钮
    document.getElementById('confirmComplete').addEventListener('click', completeReconciliation);
    document.getElementById('cancelConfirm').addEventListener('click', closeModal);

    // 报告操作按钮
    document.getElementById('printReport').addEventListener('click', printReport);
    document.getElementById('exportReport').addEventListener('click', exportReport);

    // 模态框关闭
    document.querySelector('.close').addEventListener('click', closeModal);

    // 退出登录
    document.getElementById('logoutBtn').addEventListener('click', logout);
}

// 加载账户列表
async function loadAccounts() {
    try {
        showLoading(true);

        // 这里应该调用后端接口获取账户列表
        // const response = await axios.get(`${API_BASE}/account/list`);
        // accounts = response.data.filter(acc => acc.type === 'ASSET' && acc.code.startsWith('1'));

        // 模拟银行账户数据
        accounts = [
            { id: 1, code: '1002', name: '银行存款-工商银行', type: 'ASSET', currentBalance: 150000.00 },
            { id: 2, code: '1002', name: '银行存款-建设银行', type: 'ASSET', currentBalance: 85000.00 },
            { id: 3, code: '1012', name: '其他货币资金-支付宝', type: 'ASSET', currentBalance: 25000.00 },
            { id: 4, code: '1001', name: '库存现金', type: 'ASSET', currentBalance: 5000.00 }
        ];

        populateAccountSelect();

    } catch (error) {
        console.error('加载账户列表失败:', error);
        showMessage('加载账户列表失败', 'error');
    } finally {
        showLoading(false);
    }
}

// ���充账户下拉框
function populateAccountSelect() {
    const select = document.getElementById('accountSelect');
    select.innerHTML = '<option value="">请选择账户</option>';

    accounts.forEach(account => {
        const option = document.createElement('option');
        option.value = account.id;
        option.textContent = `${account.code} - ${account.name}`;
        option.dataset.balance = account.currentBalance;
        select.appendChild(option);
    });
}

// 账户选择变化处理
function onAccountChange() {
    const select = document.getElementById('accountSelect');
    const selectedOption = select.options[select.selectedIndex];

    if (selectedOption.value) {
        currentAccount = {
            id: selectedOption.value,
            code: selectedOption.textContent.split(' - ')[0],
            name: selectedOption.textContent.split(' - ')[1],
            currentBalance: parseFloat(selectedOption.dataset.balance) || 0
        };

        // 显示当前余额作为期初余额
        openingBalance = currentAccount.currentBalance;
        document.getElementById('openingBalance').value = openingBalance.toFixed(2);

        // 启用开始对账按钮
        document.getElementById('startReconciliation').disabled = false;
    } else {
        currentAccount = null;
        openingBalance = 0;
        document.getElementById('openingBalance').value = '';
        document.getElementById('startReconciliation').disabled = true;
    }

    // 重置状态
    resetReconciliation();
}

// 日期变化处理
function onDateChange() {
    const date = document.getElementById('reconciliationDate').value;
    if (date && currentAccount) {
        // 可以根据日期加载期初余额
        loadOpeningBalance();
    }
}

// 余额变化处理
function onBalanceChange() {
    const value = document.getElementById('closingBalance').value;
    closingBalance = parseFloat(value) || 0;
    updateReconciliationSummary();
}

// 加载期初余额
async function loadOpeningBalance() {
    try {
        const date = document.getElementById('reconciliationDate').value;

        // 这里应该调用后端接口获取期初余额
        // const response = await axios.get(`${API_BASE}/account/balance`, {
        //     params: { accountId: currentAccount.id, date: date }
        // });

        // 模拟：期初余额就是当前余额
        openingBalance = currentAccount.currentBalance;
        document.getElementById('openingBalance').value = openingBalance.toFixed(2);

    } catch (error) {
        console.error('加载期初余额失败:', error);
        showMessage('加载期初余额失败', 'error');
    }
}

// 开始对账
async function startReconciliation() {
    if (!currentAccount) {
        showMessage('请先选择账户', 'warning');
        return;
    }

    const date = document.getElementById('reconciliationDate').value;
    if (!date) {
        showMessage('请选择结账日期', 'warning');
        return;
    }

    const balanceInput = document.getElementById('closingBalance').value;
    if (!balanceInput) {
        showMessage('请输入期末余额', 'warning');
        return;
    }

    try {
        showLoading(true);

        closingBalance = parseFloat(balanceInput);

        // 加载待对账交易
        await loadReconciliationTransactions();

        // 显示交易列表和对账摘要
        showReconciliationInterface();

        showMessage('开始对账', 'success');

    } catch (error) {
        console.error('开始对账失败:', error);
        showMessage('开始对账失败', 'error');
    } finally {
        showLoading(false);
    }
}

// 加载待对账交易
async function loadReconciliationTransactions() {
    try {
        const date = document.getElementById('reconciliationDate').value;

        // 这里应该调用后端接口获取待对账交易
        // const response = await axios.get(`${API_BASE}/reconciliation/transactions`, {
        //     params: { accountId: currentAccount.id, date: date }
        // });

        // 模拟交易数据
        const mockTransactions = {
            debit: [
                {
                    id: 1,
                    date: '2024-01-15',
                    number: 'T001',
                    description: '收到客户货款',
                    counterpartAccount: '应收账款',
                    amount: 50000.00,
                    status: 'pending'
                },
                {
                    id: 2,
                    date: '2024-01-18',
                    number: 'T002',
                    description: '银行存款利息',
                    counterpartAccount: '财务费用',
                    amount: 150.50,
                    status: 'pending'
                },
                {
                    id: 3,
                    date: '2024-01-22',
                    number: 'T003',
                    description: '收到投资款',
                    counterpartAccount: '实收资本',
                    amount: 100000.00,
                    status: 'pending'
                }
            ],
            credit: [
                {
                    id: 4,
                    date: '2024-01-10',
                    number: 'T004',
                    description: '支付供应商货款',
                    counterpartAccount: '应付账款',
                    amount: 30000.00,
                    status: 'pending'
                },
                {
                    id: 5,
                    date: '2024-01-16',
                    number: 'T005',
                    description: '支付员工工资',
                    counterpartAccount: '应付职工薪酬',
                    amount: 45000.00,
                    status: 'pending'
                },
                {
                    id: 6,
                    date: '2024-01-20',
                    number: 'T006',
                    description: '购买办公用品',
                    counterpartAccount: '管理费用',
                    amount: 2500.00,
                    status: 'pending'
                }
            ]
        };

        debitTransactions = mockTransactions.debit;
        creditTransactions = mockTransactions.credit;

        renderTransactions();

    } catch (error) {
        console.error('加载待对账交易失败:', error);
        throw error;
    }
}

// 渲染交易列表
function renderTransactions() {
    renderDebitTransactions();
    renderCreditTransactions();
    updateTransactionCounts();
}

// 渲染借方交易
function renderDebitTransactions() {
    const tbody = document.getElementById('debitTransactionsBody');
    tbody.innerHTML = '';

    if (debitTransactions.length === 0) {
        document.getElementById('debitEmpty').style.display = 'block';
        return;
    }

    document.getElementById('debitEmpty').style.display = 'none';

    debitTransactions.forEach(transaction => {
        const row = document.createElement('tr');
        row.className = selectedDebitTransactions.has(transaction.id) ? 'selected' : '';
        row.innerHTML = `
            <td>
                <input type="checkbox"
                       value="${transaction.id}"
                       ${selectedDebitTransactions.has(transaction.id) ? 'checked' : ''}
                       onchange="toggleTransactionSelection('debit', ${transaction.id})">
            </td>
            <td>${transaction.date}</td>
            <td>${transaction.number}</td>
            <td>${transaction.description}</td>
            <td>${transaction.counterpartAccount}</td>
            <td class="amount debit">¥${transaction.amount.toFixed(2)}</td>
            <td><span class="status-${transaction.status}">${getTransactionStatusText(transaction.status)}</span></td>
            <td>
                <button class="btn btn-sm btn-primary" onclick="viewTransactionDetail(${transaction.id})">
                    <i class="fas fa-eye"></i> 查看
                </button>
            </td>
        `;
        tbody.appendChild(row);
    });
}

// 渲染贷方交易
function renderCreditTransactions() {
    const tbody = document.getElementById('creditTransactionsBody');
    tbody.innerHTML = '';

    if (creditTransactions.length === 0) {
        document.getElementById('creditEmpty').style.display = 'block';
        return;
    }

    document.getElementById('creditEmpty').style.display = 'none';

    creditTransactions.forEach(transaction => {
        const row = document.createElement('tr');
        row.className = selectedCreditTransactions.has(transaction.id) ? 'selected' : '';
        row.innerHTML = `
            <td>
                <input type="checkbox"
                       value="${transaction.id}"
                       ${selectedCreditTransactions.has(transaction.id) ? 'checked' : ''}
                       onchange="toggleTransactionSelection('credit', ${transaction.id})">
            </td>
            <td>${transaction.date}</td>
            <td>${transaction.number}</td>
            <td>${transaction.description}</td>
            <td>${transaction.counterpartAccount}</td>
            <td class="amount credit">¥${transaction.amount.toFixed(2)}</td>
            <td><span class="status-${transaction.status}">${getTransactionStatusText(transaction.status)}</span></td>
            <td>
                <button class="btn btn-sm btn-primary" onclick="viewTransactionDetail(${transaction.id})">
                    <i class="fas fa-eye"></i> 查看
                </button>
            </td>
        `;
        tbody.appendChild(row);
    });
}

// 获取交易状态文本
function getTransactionStatusText(status) {
    const statusMap = {
        'pending': '待匹配',
        'matched': '已匹配',
        'unmatched': '未匹配'
    };
    return statusMap[status] || status;
}

// 更新交易计数
function updateTransactionCounts() {
    document.getElementById('debitCount').textContent = `${debitTransactions.length} 笔`;
    document.getElementById('creditCount').textContent = `${creditTransactions.length} 笔`;
}

// 显示对账界面
function showReconciliationInterface() {
    document.getElementById('reconciliationSummary').style.display = 'block';
    document.getElementById('transactionsSection').style.display = 'block';
    updateReconciliationSummary();
}

// 切换交易选择
function toggleTransactionSelection(type, transactionId) {
    if (type === 'debit') {
        if (selectedDebitTransactions.has(transactionId)) {
            selectedDebitTransactions.delete(transactionId);
        } else {
            selectedDebitTransactions.add(transactionId);
        }
        renderDebitTransactions();
    } else {
        if (selectedCreditTransactions.has(transactionId)) {
            selectedCreditTransactions.delete(transactionId);
        } else {
            selectedCreditTransactions.add(transactionId);
        }
        renderCreditTransactions();
    }

    updateReconciliationSummary();
    updateSelectAllCheckboxes();
}

// 更新全选复选框状态
function updateSelectAllCheckboxes() {
    const debitSelectAll = document.getElementById('selectAllDebitCheckbox');
    const creditSelectAll = document.getElementById('selectAllCreditCheckbox');

    debitSelectAll.checked = debitTransactions.length > 0 &&
                           debitTransactions.every(t => selectedDebitTransactions.has(t.id));
    creditSelectAll.checked = creditTransactions.length > 0 &&
                            creditTransactions.every(t => selectedCreditTransactions.has(t.id));
}

// 全选交易
function selectAllTransactions(type) {
    if (type === 'debit') {
        debitTransactions.forEach(t => selectedDebitTransactions.add(t.id));
        renderDebitTransactions();
    } else {
        creditTransactions.forEach(t => selectedCreditTransactions.add(t.id));
        renderCreditTransactions();
    }
    updateReconciliationSummary();
    updateSelectAllCheckboxes();
}

// 全选/取消全选
function toggleSelectAll(type) {
    const checkbox = type === 'debit' ?
        document.getElementById('selectAllDebitCheckbox') :
        document.getElementById('selectAllCreditCheckbox');

    if (checkbox.checked) {
        selectAllTransactions(type);
    } else {
        if (type === 'debit') {
            selectedDebitTransactions.clear();
            renderDebitTransactions();
        } else {
            selectedCreditTransactions.clear();
            renderCreditTransactions();
        }
        updateReconciliationSummary();
    }
}

// 清空所有选择
function clearAllSelection() {
    selectedDebitTransactions.clear();
    selectedCreditTransactions.clear();
    renderTransactions();
    updateReconciliationSummary();
}

// 更新对账摘要
function updateReconciliationSummary() {
    const debitTotal = calculateSelectedTotal('debit');
    const creditTotal = calculateSelectedTotal('credit');

    // 计算差额
    const expectedBalance = openingBalance + debitTotal - creditTotal;
    const difference = closingBalance - expectedBalance;

    // 更新显示
    document.getElementById('selectedDebitTotal').textContent = `¥${debitTotal.toFixed(2)}`;
    document.getElementById('selectedCreditTotal').textContent = `¥${creditTotal.toFixed(2)}`;
    document.getElementById('totalDifference').textContent = `¥${Math.abs(difference).toFixed(2)}`;

    // 更新差额状态
    const balanceStatus = document.getElementById('balanceStatus');
    const differenceAmount = document.getElementById('differenceAmount');
    const statusBadge = document.getElementById('statusBadge');

    differenceAmount.textContent = `¥${Math.abs(difference).toFixed(2)}`;

    const isBalanced = Math.abs(difference) < 0.01; // 小于1分认为平衡

    if (isBalanced) {
        balanceStatus.className = 'balance-status balanced';
        statusBadge.textContent = '已平衡';
        document.getElementById('completeReconciliation').disabled = false;
    } else {
        balanceStatus.className = 'balance-status unbalanced';
        statusBadge.textContent = '未平衡';
        document.getElementById('completeReconciliation').disabled = true;
    }

    // 更新差额颜色
    const totalDifferenceElement = document.getElementById('totalDifference');
    if (difference > 0) {
        totalDifferenceElement.className = 'item-value debit';
    } else if (difference < 0) {
        totalDifferenceElement.className = 'item-value credit';
    } else {
        totalDifferenceElement.className = 'item-value balanced';
    }
}

// 计算选中交易总额
function calculateSelectedTotal(type) {
    const transactions = type === 'debit' ? debitTransactions : creditTransactions;
    const selectedIds = type === 'debit' ? selectedDebitTransactions : selectedCreditTransactions;

    return Array.from(selectedIds)
        .map(id => transactions.find(t => t.id === id)?.amount || 0)
        .reduce((sum, amount) => sum + amount, 0);
}

// 显示确认对话框
function showConfirmDialog() {
    if (!isReconciliationBalanced()) {
        showMessage('账目不平衡，无法完成对账', 'warning');
        return;
    }

    const debitTotal = calculateSelectedTotal('debit');
    const creditTotal = calculateSelectedTotal('credit');

    // 填充确认信息
    document.getElementById('confirmAccount').textContent = currentAccount.name;
    document.getElementById('confirmDate').textContent = document.getElementById('reconciliationDate').value;
    document.getElementById('confirmDebitTotal').textContent = `¥${debitTotal.toFixed(2)}`;
    document.getElementById('confirmCreditTotal').textContent = `¥${creditTotal.toFixed(2)}`;
    document.getElementById('confirmDifference').textContent = '¥0.00';

    // 显示模态框
    document.getElementById('confirmModal').style.display = 'block';
}

// 检查对账是否平衡
function isReconciliationBalanced() {
    const debitTotal = calculateSelectedTotal('debit');
    const creditTotal = calculateSelectedTotal('credit');
    const expectedBalance = openingBalance + debitTotal - creditTotal;
    const difference = closingBalance - expectedBalance;
    return Math.abs(difference) < 0.01;
}

// 完成对账
async function completeReconciliation() {
    try {
        showLoading(true);

        const reconciliationData = {
            accountId: currentAccount.id,
            accountCode: currentAccount.code,
            accountName: currentAccount.name,
            reconciliationDate: document.getElementById('reconciliationDate').value,
            openingBalance: openingBalance,
            closingBalance: closingBalance,
            debitTransactions: Array.from(selectedDebitTransactions),
            creditTransactions: Array.from(selectedCreditTransactions),
            debitTotal: calculateSelectedTotal('debit'),
            creditTotal: calculateSelectedTotal('credit')
        };

        // 调用后端接口完成对账
        // const response = await axios.post(`${API_BASE}/reconciliation/complete`, reconciliationData);

        // 模拟成功
        await new Promise(resolve => setTimeout(resolve, 1500));

        // 生成对账报告
        generateReconciliationReport(reconciliationData);

        showMessage('对账完成！', 'success');
        closeModal();

    } catch (error) {
        console.error('完成对账失败:', error);
        showMessage('完成对账失败：' + (error.response?.data?.message || error.message), 'error');
    } finally {
        showLoading(false);
    }
}

// 生成对账报告
function generateReconciliationReport(data) {
    const reportContent = document.getElementById('reportContent');

    const reportHtml = `
        <div class="report-section">
            <h4><i class="fas fa-info-circle"></i> 基本信息</h4>
            <table class="report-table">
                <tr>
                    <td>账户名称</td>
                    <td>${data.accountName}</td>
                </tr>
                <tr>
                    <td>账户编号</td>
                    <td>${data.accountCode}</td>
                </tr>
                <tr>
                    <td>对账日期</td>
                    <td>${data.reconciliationDate}</td>
                </tr>
                <tr>
                    <td>对账时间</td>
                    <td>${new Date().toLocaleString()}</td>
                </tr>
            </table>
        </div>

        <div class="report-section">
            <h4><i class="fas fa-coins"></i> 余额信息</h4>
            <table class="report-table">
                <tr>
                    <td>期初余额</td>
                    <td>¥${data.openingBalance.toFixed(2)}</td>
                </tr>
                <tr>
                    <td>期末余额</td>
                    <td>¥${data.closingBalance.toFixed(2)}</td>
                </tr>
                <tr>
                    <td>本期借方发生额</td>
                    <td>¥${data.debitTotal.toFixed(2)}</td>
                </tr>
                <tr>
                    <td>本期贷方发生额</td>
                    <td>¥${data.creditTotal.toFixed(2)}</td>
                </tr>
                <tr class="total-row">
                    <td>平衡差额</td>
                    <td>¥0.00</td>
                </tr>
            </table>
        </div>

        <div class="report-section">
            <h4><i class="fas fa-check-circle"></i> 对账结果</h4>
            <div class="report-result">
                <div class="result-item balanced">
                    <i class="fas fa-check-circle"></i>
                    <span>账目平衡</span>
                </div>
                <p>经核对，账户期初余额、本期发生额与期末余额一致，账实相符。</p>
            </div>
        </div>
    `;

    reportContent.innerHTML = reportHtml;
    document.getElementById('reconciliationReport').style.display = 'block';

    // 滚动到报告区域
    document.getElementById('reconciliationReport').scrollIntoView({ behavior: 'smooth' });
}

// 打印报告
function printReport() {
    window.print();
}

// 导出报告
function exportReport() {
    // 这里可以实现导出为PDF或Excel的功能
    showMessage('导出功能开发中...', 'warning');
}

// 查看交易详情
function viewTransactionDetail(transactionId) {
    // 这里可以显示交易详情对话框
    showMessage('查看交易详情功能开发中...', 'warning');
}

// 关闭模态框
function closeModal() {
    document.getElementById('confirmModal').style.display = 'none';
}

// 重置对账状态
function resetReconciliation() {
    // 清空数据
    debitTransactions = [];
    creditTransactions = [];
    selectedDebitTransactions.clear();
    selectedCreditTransactions.clear();

    // 隐藏界面
    document.getElementById('reconciliationSummary').style.display = 'none';
    document.getElementById('transactionsSection').style.display = 'none';
    document.getElementById('reconciliationReport').style.display = 'none';

    // 重置输入
    document.getElementById('closingBalance').value = '';
    closingBalance = 0;

    // 禁用按钮
    document.getElementById('completeReconciliation').disabled = true;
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