// 资产负债表页面 JavaScript

// 全局变量
let balanceSheetData = null; // 资产负债表数据
let currentReportDate = null; // 当前报表日期

// API 基础URL
const API_BASE = '/api'; // 根据实际后端配置调整

// 页面加载完成后初始化
document.addEventListener('DOMContentLoaded', function() {
    initPage();
});

// 初始化页面
function initPage() {
    loadCurrentUser();
    bindEvents();

    // 设置默认报表日期为上个月的最后一天
    const lastMonth = new Date();
    lastMonth.setMonth(lastMonth.getMonth() - 1);
    const lastDayOfMonth = new Date(lastMonth.getFullYear(), lastMonth.getMonth() + 1, 0);
    document.getElementById('reportDate').value = formatDate(lastDayOfMonth);
}

// 加载当前用户信息
function loadCurrentUser() {
    const user = localStorage.getItem('currentUser') || '管理员';
    document.getElementById('currentUser').textContent = user;
}

// 绑定事件
function bindEvents() {
    // 生成报表按钮
    document.getElementById('generateReport').addEventListener('click', generateBalanceSheet);

    // 刷新数据按钮
    document.getElementById('refreshData').addEventListener('click', refreshData);

    // 报表操作按钮
    document.getElementById('printReport').addEventListener('click', printReport);
    document.getElementById('exportPDF').addEventListener('click', exportPDF);
    document.getElementById('exportExcel').addEventListener('click', exportExcel);
    document.getElementById('viewAccounts').addEventListener('click', viewAccounts);

    // 模态框事件
    document.querySelectorAll('.close').forEach(btn => {
        btn.addEventListener('click', closeModal);
    });

    // 差额对话框事件
    document.getElementById('closeModal').addEventListener('click', closeImbalanceModal);
    document.getElementById('goToAccounts').addEventListener('click', goToAccounts);

    // 科目详情对话框事件
    document.getElementById('closeDetailModal').addEventListener('click', closeDetailModal);
    document.getElementById('editAccount').addEventListener('click', editAccount);

    // 退出登录
    document.getElementById('logoutBtn').addEventListener('click', logout);
}

// 生成资产负债表
async function generateBalanceSheet() {
    try {
        const reportDate = document.getElementById('reportDate').value;
        const reportType = document.getElementById('reportType').value;

        if (!reportDate) {
            showMessage('请选择报表日期', 'warning');
            return;
        }

        currentReportDate = reportDate;
        showLoading(true, '生成报表中...');

        // 调用后端接口生成资产负债表
        // const response = await axios.post(`${API_BASE}/balanceSheet/generate`, {
        //     reportDate: reportDate,
        //     reportType: reportType
        // });

        // 模拟响应数据
        const mockResponse = await simulateBalanceSheetGeneration(reportDate, reportType);

        balanceSheetData = mockResponse;

        // 显示报表数据
        displayBalanceSheet();

        // 检查平衡状态
        checkBalance();

        // 显示报表操作区域
        document.getElementById('reportActions').style.display = 'block';

        showMessage('报表生成成功', 'success');

    } catch (error) {
        console.error('生成资产负债表失败:', error);
        showMessage('生成资产负债表失败：' + (error.response?.data?.message || error.message), 'error');
    } finally {
        showLoading(false);
    }
}

// 模拟资产负债表生成
async function simulateBalanceSheetGeneration(reportDate, reportType) {
    // 模拟处理时间
    await new Promise(resolve => setTimeout(resolve, 2000));

    // 模拟资产负债表数据
    return {
        reportDate: reportDate,
        reportType: reportType,
        assets: [
            { code: '1001', name: '库存现金', type: '流动资产', balance: 5000.00 },
            { code: '1002', name: '银行存款', type: '流动资产', balance: 150000.00 },
            { code: '1121', name: '应收账款', type: '流动资产', balance: 45000.00 },
            { code: '1221', name: '其他应收款', type: '流动资产', balance: 8000.00 },
            { code: '1401', name: '原材料', type: '流动资产', balance: 35000.00 },
            { code: '1403', name: '库存商品', type: '流动资产', balance: 67000.00 },
            { code: '1601', name: '固定资产', type: '非流动资产', balance: 280000.00 },
            { code: '1602', name: '累计折旧', type: '非流动资产', balance: -45000.00 }
        ],
        liabilities: [
            { code: '2202', name: '应付账款', type: '流动负债', balance: 28000.00 },
            { code: '2205', name: '预收账款', type: '流动负债', balance: 12000.00 },
            { code: '2211', name: '应付职工薪酬', type: '流动负债', balance: 15000.00 },
            { code: '2221', name: '应交税费', type: '流动负债', balance: 8500.00 },
            { code: '2241', name: '其他应付款', type: '流动负债', balance: 6000.00 },
            { code: '2501', name: '长期借款', type: '非流动负债', balance: 80000.00 }
        ],
        equity: [
            { code: '3001', name: '实收资本', type: '所有者权益', balance: 400000.00 },
            { code: '3103', name: '盈余公积', type: '所有者权益', balance: 25000.00 },
            { code: '3104', name: '未分配利润', type: '所有者权益', balance: 34500.00 }
        ]
    };
}

// 显示资产负债表
function displayBalanceSheet() {
    if (!balanceSheetData) return;

    // 显示报表状态区域
    document.getElementById('reportStatus').style.display = 'block';

    // 更新报表日期
    document.getElementById('sheetDate').textContent = balanceSheetData.reportDate;

    // 显示报表容器
    document.getElementById('balanceSheetContainer').style.display = 'block';

    // 渲染资产部分
    renderAssets();

    // 渲染负债部分
    renderLiabilities();

    // 渲染所有者权益部分
    renderEquity();

    // 计算并显示总计
    calculateTotals();
}

// 渲染资产科目
function renderAssets() {
    const tbody = document.getElementById('assetsBody');
    tbody.innerHTML = '';

    balanceSheetData.assets.forEach(account => {
        const row = document.createElement('tr');
        row.innerHTML = `
            <td class="account-code">${account.code}</td>
            <td class="account-name">${account.name}</td>
            <td class="account-type">${account.type}</td>
            <td class="account-balance ${account.balance >= 0 ? 'positive' : 'negative'}">
                ¥${Math.abs(account.balance).toFixed(2)}
            </td>
            <td class="actions">
                <button class="btn btn-sm btn-info" onclick="viewAccountDetail('${account.code}')">
                    <i class="fas fa-eye"></i>
                </button>
            </td>
        `;
        tbody.appendChild(row);
    });
}

// 渲染负债科目
function renderLiabilities() {
    const tbody = document.getElementById('liabilitiesBody');
    tbody.innerHTML = '';

    balanceSheetData.liabilities.forEach(account => {
        const row = document.createElement('tr');
        row.innerHTML = `
            <td class="account-code">${account.code}</td>
            <td class="account-name">${account.name}</td>
            <td class="account-type">${account.type}</td>
            <td class="account-balance ${account.balance >= 0 ? 'positive' : 'negative'}">
                ¥${Math.abs(account.balance).toFixed(2)}
            </td>
            <td class="actions">
                <button class="btn btn-sm btn-info" onclick="viewAccountDetail('${account.code}')">
                    <i class="fas fa-eye"></i>
                </button>
            </td>
        `;
        tbody.appendChild(row);
    });
}

// 渲染所有者权益科目
function renderEquity() {
    const tbody = document.getElementById('equityBody');
    tbody.innerHTML = '';

    balanceSheetData.equity.forEach(account => {
        const row = document.createElement('tr');
        row.innerHTML = `
            <td class="account-code">${account.code}</td>
            <td class="account-name">${account.name}</td>
            <td class="account-type">${account.type}</td>
            <td class="account-balance ${account.balance >= 0 ? 'positive' : 'negative'}">
                ¥${Math.abs(account.balance).toFixed(2)}
            </td>
            <td class="actions">
                <button class="btn btn-sm btn-info" onclick="viewAccountDetail('${account.code}')">
                    <i class="fas fa-eye"></i>
                </button>
            </td>
        `;
        tbody.appendChild(row);
    });
}

// 计算并显示总计
function calculateTotals() {
    // 计算资产总计
    const assetsTotal = balanceSheetData.assets.reduce((sum, account) => sum + account.balance, 0);

    // 计算负债总计
    const liabilitiesTotal = balanceSheetData.liabilities.reduce((sum, account) => sum + account.balance, 0);

    // 计算所有者权益总计
    const equityTotal = balanceSheetData.equity.reduce((sum, account) => sum + account.balance, 0);

    // 计算负债和所有者权益总计
    const liabilitiesEquityTotal = liabilitiesTotal + equityTotal;

    // 更新显示
    document.getElementById('totalAssets').textContent = `¥${assetsTotal.toFixed(2)}`;
    document.getElementById('assetsTotal').textContent = `¥${assetsTotal.toFixed(2)}`;

    document.getElementById('totalLiabilities').textContent = `¥${liabilitiesTotal.toFixed(2)}`;
    document.getElementById('liabilitiesTotal').textContent = `¥${liabilitiesTotal.toFixed(2)}`;

    document.getElementById('totalEquity').textContent = `¥${equityTotal.toFixed(2)}`;
    document.getElementById('equityTotal').textContent = `¥${equityTotal.toFixed(2)}`;

    document.getElementById('totalLiabilitiesEquity').textContent = `¥${liabilitiesEquityTotal.toFixed(2)}`;
    document.getElementById('liabilitiesEquityTotal').textContent = `¥${liabilitiesEquityTotal.toFixed(2)}`;

    // 更新状态摘要
    updateStatusSummary(assetsTotal, liabilitiesTotal, equityTotal, liabilitiesEquityTotal);
}

// 更新状态摘要
function updateStatusSummary(assetsTotal, liabilitiesTotal, equityTotal, liabilitiesEquityTotal) {
    const statusSummary = document.getElementById('statusSummary');

    statusSummary.innerHTML = `
        <div class="summary-item">
            <div class="label">资产总计</div>
            <div class="value">¥${assetsTotal.toFixed(2)}</div>
        </div>
        <div class="summary-item">
            <div class="label">负债合计</div>
            <div class="value">¥${liabilitiesTotal.toFixed(2)}</div>
        </div>
        <div class="summary-item">
            <div class="label">所有者权益合计</div>
            <div class="value">¥${equityTotal.toFixed(2)}</div>
        </div>
        <div class="summary-item">
            <div class="label">平衡差额</div>
            <div class="value">${Math.abs(assetsTotal - liabilitiesEquityTotal).toFixed(2)}</div>
        </div>
    `;
}

// 检查资产负债表平衡
function checkBalance() {
    const assetsTotal = balanceSheetData.assets.reduce((sum, account) => sum + account.balance, 0);
    const liabilitiesTotal = balanceSheetData.liabilities.reduce((sum, account) => sum + account.balance, 0);
    const equityTotal = balanceSheetData.equity.reduce((sum, account) => sum + account.balance, 0);
    const liabilitiesEquityTotal = liabilitiesTotal + equityTotal;

    const difference = assetsTotal - liabilitiesEquityTotal;
    const isBalanced = Math.abs(difference) < 0.01; // 小于1分认为平衡

    const checkStatus = document.getElementById('checkStatus');

    if (isBalanced) {
        checkStatus.className = 'check-status balanced';
        checkStatus.innerHTML = '<i class="fas fa-check-circle"></i> 平衡';
    } else {
        checkStatus.className = 'check-status unbalanced';
        checkStatus.innerHTML = '<i class="fas fa-times-circle"></i> 不平衡';

        // 显示不平衡对话框
        showImbalanceModal(assetsTotal, liabilitiesEquityTotal, difference);
    }
}

// 显示不平衡对话框
function showImbalanceModal(assetsTotal, liabilitiesEquityTotal, difference) {
    // 更新对话框内容
    document.getElementById('modalAssetsTotal').textContent = `¥${assetsTotal.toFixed(2)}`;
    document.getElementById('modalLiabilitiesEquityTotal').textContent = `¥${liabilitiesEquityTotal.toFixed(2)}`;
    document.getElementById('modalDifference').textContent = `¥${Math.abs(difference).toFixed(2)} ${difference > 0 ? '(借方)' : '(贷方)'}`;

    // 显示模态框
    document.getElementById('imbalanceModal').style.display = 'block';
}

// 关闭不平衡对话框
function closeImbalanceModal() {
    document.getElementById('imbalanceModal').style.display = 'none';
}

// 跳转到科目管理页面
function goToAccounts() {
    closeModal();
    window.location.href = 'account-management.html';
}

// 查看科目余额
function viewAccounts() {
    window.location.href = 'account-management.html';
}

// 查看科目详情
function viewAccountDetail(accountCode) {
    // 查找科目信息
    let account = null;
    const allAccounts = [
        ...balanceSheetData.assets,
        ...balanceSheetData.liabilities,
        ...balanceSheetData.equity
    ];

    account = allAccounts.find(acc => acc.code === accountCode);

    if (!account) {
        showMessage('未找到科目信息', 'error');
        return;
    }

    // 填充科目详情
    document.getElementById('detailAccountCode').textContent = account.code;
    document.getElementById('detailAccountName').textContent = account.name;
    document.getElementById('detailAccountType').textContent = account.type;
    document.getElementById('detailAccountBalance').textContent =
        `¥${Math.abs(account.balance).toFixed(2)} ${account.balance >= 0 ? '(借方)' : '(贷方)'}`;
    document.getElementById('detailBalanceDirection').textContent =
        account.balance >= 0 ? '借方余额' : '贷方余额';

    // 加载相关交易记录（模拟）
    loadAccountTransactions(account.code);

    // 显示模态框
    document.getElementById('accountDetailModal').style.display = 'block';
}

// 加载科目相关交易记录
function loadAccountTransactions(accountCode) {
    const transactionList = document.querySelector('.transaction-list');

    // 模拟交易数据
    const mockTransactions = [
        {
            date: '2024-01-15',
            number: 'T001',
            description: '销售收入',
            debit: 0,
            credit: 50000,
            balance: 50000
        },
        {
            date: '2024-01-20',
            number: 'T002',
            description: '采购支出',
            debit: 30000,
            credit: 0,
            balance: 20000
        },
        {
            date: '2024-01-25',
            number: 'T003',
            description: '费用支出',
            debit: 5000,
            credit: 0,
            balance: 15000
        }
    ];

    transactionList.innerHTML = mockTransactions.map(transaction => `
        <div class="transaction-item">
            <div style="display: flex; justify-content: space-between; margin-bottom: 5px;">
                <span>${transaction.date} - ${transaction.number}</span>
                <span style="font-family: monospace;">¥${transaction.balance.toFixed(2)}</span>
            </div>
            <div style="color: #666; font-size: 12px;">${transaction.description}</div>
        </div>
    `).join('');
}

// 关闭科目详情模态框
function closeDetailModal() {
    document.getElementById('accountDetailModal').style.display = 'none';
}

// 编辑科目
function editAccount() {
    closeModal();
    window.location.href = 'account-management.html?edit=' + document.getElementById('detailAccountCode').textContent;
}

// 打印报表
function printReport() {
    window.print();
}

// 导出PDF
function exportPDF() {
    showMessage('PDF导出功能开发中...', 'info');
}

// 导出Excel
function exportExcel() {
    showMessage('Excel导出功能开发中...', 'info');
}

// 刷新数据
function refreshData() {
    if (currentReportDate) {
        generateBalanceSheet();
    } else {
        showMessage('请先生成报表', 'warning');
    }
}

// 关闭模态框
function closeModal() {
    document.querySelectorAll('.modal').forEach(modal => {
        modal.style.display = 'none';
    });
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