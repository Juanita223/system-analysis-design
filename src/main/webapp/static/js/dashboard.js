// 系统首页 JavaScript

// 全局变量
let currentUser = null;
let financialData = {};
let dashboardData = {};

// 页面加载完成后初始化
document.addEventListener('DOMContentLoaded', function() {
    initDashboard();
});

// 初始化首页
function initDashboard() {
    loadCurrentUser();
    updateCurrentDate();
    loadDashboardData();
    initCharts();
    bindEvents();
}

// 加载当前用户信息
function loadCurrentUser() {
    // 从localStorage获取用户信息
    const userData = localStorage.getItem('currentUser');
    if (userData) {
        try {
            currentUser = JSON.parse(userData);
        } catch (e) {
            currentUser = {
                name: userData || '管理员',
                role: '系统管理员'
            };
        }
    } else {
        currentUser = {
            name: '管理员',
            role: '系统管理员'
        };
    }

    // 更新页面上的用户信息
    updateUserInfo();
}

// 更新用户信息显示
function updateUserInfo() {
    document.getElementById('userName').textContent = currentUser.name;
    document.getElementById('welcomeUserName').textContent = currentUser.name;
    document.getElementById('userRole').textContent = currentUser.role;

    // 根据角色更新欢迎信息
    updateWelcomeMessage();
}

// 更新欢迎信息
function updateWelcomeMessage() {
    const welcomeMessageEl = document.getElementById('welcomeMessage');
    let message = '今天是个忙碌的日子，让我们一起完成财务管理工作。';

    switch (currentUser.role) {
        case '会计':
            message = '今天有新的交易需要过账，请及时处理财务工作。';
            break;
        case '采购员':
            message = '有几个采购订单需要确认，请查看采购管理页面。';
            break;
        case '老板':
            message = '系统运行正常，财务数据实时更新中。';
            break;
        case '出纳':
            message = '注意银行账户对账，确保资金安全。';
            break;
        default:
            message = '今天是个忙碌的日子，让我们一起完成财务管理工作。';
    }

    welcomeMessageEl.textContent = message;
}

// 更新当前日期
function updateCurrentDate() {
    const now = new Date();
    const dateStr = now.toLocaleDateString('zh-CN', {
        year: 'numeric',
        month: 'long',
        day: 'numeric',
        weekday: 'long'
    });
    document.getElementById('currentDate').textContent = dateStr;
}

// 加载仪表盘数据
async function loadDashboardData() {
    try {
        // 模拟API调用获取数据
        // const response = await axios.get('/api/dashboard/data');
        // dashboardData = response.data;

        // 模拟数据
        dashboardData = {
            pendingTransactions: 12,
            unreconciledAccounts: 5,
            pendingInvoices: 8,
            pendingPurchaseOrders: 15,
            totalRevenue: 1580000,
            totalExpense: 980000,
            netProfit: 600000,
            cashFlow: 120000,
            urgentTasks: 8,
            lastBackupTime: '2小时前',
            onlineUsers: 3
        };

        // 根据用户角色调整数据
        adjustDataByRole();

        updateDashboardCards();
        updateFinancialOverview();
        updateRecentActivities();
        updateSystemInfo();

    } catch (error) {
        console.error('加载仪表盘数据失败:', error);
        showMessage('加载数据失败', 'error');
    }
}

// 根据用户角色调整数据
function adjustDataByRole() {
    switch (currentUser.role) {
        case '会计':
            dashboardData.pendingTransactions = 15;
            dashboardData.unreconciledAccounts = 8;
            dashboardData.urgentTasks = 12;
            break;
        case '采购员':
            dashboardData.pendingPurchaseOrders = 25;
            dashboardData.pendingInvoices = 3;
            dashboardData.urgentTasks = 20;
            break;
        case '老板':
            dashboardData.totalRevenue = 2580000;
            dashboardData.netProfit = 980000;
            break;
        case '出纳':
            dashboardData.unreconciledAccounts = 15;
            dashboardData.cashFlow = -50000;
            dashboardData.urgentTasks = 6;
            break;
    }
}

// 更新数据卡片
function updateDashboardCards() {
    // 待过账交易
    document.getElementById('pendingTransactionsCount').textContent = dashboardData.pendingTransactions;

    // 未对账账户
    document.getElementById('unreconciledAccountsCount').textContent = dashboardData.unreconciledAccounts;

    // 待确认销售单
    document.getElementById('pendingInvoicesCount').textContent = dashboardData.pendingInvoices;

    // 待确认采购单
    document.getElementById('pendingPurchaseOrdersCount').textContent = dashboardData.pendingPurchaseOrders;

    // 更新紧急任务数量
    const urgentTaskCount = dashboardData.urgentTasks;
    document.getElementById('urgentTaskCount').textContent = urgentTaskCount;

    // 更新趋势指示器
    updateTrendIndicators();
}

// 更新趋势指示器
function updateTrendIndicators() {
    // 这里可以根据实际数据计算趋势
    // 暂时使用模拟数据
    const trends = {
        pendingTransactions: { trend: 'up', value: 12 },
        unreconciledAccounts: { trend: 'down', value: 5 },
        pendingInvoices: { trend: 'neutral', value: 0 },
        pendingPurchaseOrders: { trend: 'up', value: 8 }
    };

    updateTrendIndicator('pendingTransactionsTrend', trends.pendingTransactions);
    updateTrendIndicator('unreconciledAccountsTrend', trends.unreconciledAccounts);
    updateTrendIndicator('pendingInvoicesTrend', trends.pendingInvoices);
    updateTrendIndicator('pendingPurchaseOrdersTrend', trends.pendingPurchaseOrders);
}

// 更新单个趋势指示器
function updateTrendIndicator(elementId, trendData) {
    const element = document.getElementById(elementId);
    if (!element) return;

    const icon = element.querySelector('i');
    const text = element.querySelector('span');

    // 更新图标
    if (trendData.trend === 'up') {
        icon.className = 'fas fa-arrow-up';
        element.classList.add('positive');
        element.classList.remove('negative');
    } else if (trendData.trend === 'down') {
        icon.className = 'fas fa-arrow-down';
        element.classList.add('negative');
        element.classList.remove('positive');
    } else {
        icon.className = 'fas fa-minus';
        element.classList.remove('positive', 'negative');
    }

    // 更新文本
    text.textContent = trendData.trend === 'neutral'
        ? '较昨日持平'
        : `较昨日 ${trendData.trend === 'up' ? '+' : ''}${trendData.value}%`;
}

// 更新财务概览
function updateFinancialOverview() {
    // 销售收入
    document.getElementById('totalRevenue').textContent = formatCurrency(dashboardData.totalRevenue);

    // 采购支出
    document.getElementById('totalExpense').textContent = formatCurrency(dashboardData.totalExpense);

    // 净利润
    document.getElementById('netProfit').textContent = formatCurrency(dashboardData.netProfit);

    // 现金流
    document.getElementById('cashFlow').textContent = formatCurrency(dashboardData.cashFlow);

    // 更新趋势
    updateFinancialTrends();
}

// 更新财务趋势
function updateFinancialTrends() {
    const revenueTrend = { trend: 'up', value: 15.3 };
    const expenseTrend = { trend: 'up', value: 8.7 };
    const profitTrend = { trend: 'up', value: 22.1 };
    const cashFlowTrend = { trend: 'up', value: 5.2 };

    updateTrendIndicator('revenueTrend', revenueTrend);
    updateTrendIndicator('expenseTrend', expenseTrend);
    updateTrendIndicator('profitTrend', profitTrend);
    updateTrendIndicator('cashFlowTrend', cashFlowTrend);
}

// 更新财务数据（当用户选择不同时间周期时）
function updateFinancialData() {
    const period = document.getElementById('periodSelect').value;

    // 根据选择的时间周期更新数据
    let multiplier = 1;
    switch (period) {
        case 'today':
            multiplier = 1/30;
            break;
        case 'week':
            multiplier = 1/4;
            break;
        case 'month':
            multiplier = 1;
            break;
        case 'quarter':
            multiplier = 3;
            break;
        case 'year':
            multiplier = 12;
            break;
    }

    // 更新显示的数据
    const updatedData = {
        totalRevenue: Math.round(dashboardData.totalRevenue * multiplier),
        totalExpense: Math.round(dashboardData.totalExpense * multiplier),
        netProfit: Math.round(dashboardData.netProfit * multiplier),
        cashFlow: Math.round(dashboardData.cashFlow * multiplier)
    };

    // 更新显示
    document.getElementById('totalRevenue').textContent = formatCurrency(updatedData.totalRevenue);
    document.getElementById('totalExpense').textContent = formatCurrency(updatedData.totalExpense);
    document.getElementById('netProfit').textContent = formatCurrency(updatedData.netProfit);
    document.getElementById('cashFlow').textContent = formatCurrency(updatedData.cashFlow);
}

// 初始化图表
function initCharts() {
    initRevenueExpenseChart();
    initDistributionChart();
}

// 初始化收支趋势图
function initRevenueExpenseChart() {
    const ctx = document.getElementById('revenueExpenseChart');
    if (!ctx) return;

    // 生成模拟数据
    const labels = generateDateLabels(30);
    const revenueData = generateRandomData(labels.length, 30000, 80000);
    const expenseData = generateRandomData(labels.length, 20000, 60000);

    new Chart(ctx, {
        type: 'line',
        data: {
            labels: labels,
            datasets: [{
                label: '销售收入',
                data: revenueData,
                borderColor: '#28a745',
                backgroundColor: 'rgba(40, 167, 69, 0.1)',
                borderWidth: 2,
                fill: true,
                tension: 0.4
            }, {
                label: '采购支出',
                data: expenseData,
                borderColor: '#dc3545',
                backgroundColor: 'rgba(220, 53, 69, 0.1)',
                borderWidth: 2,
                fill: true,
                tension: 0.4
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: {
                    position: 'top',
                },
                tooltip: {
                    mode: 'index',
                    intersect: false,
                }
            },
            scales: {
                y: {
                    beginAtZero: true,
                    ticks: {
                        callback: function(value) {
                            return '¥' + value.toLocaleString();
                        }
                    }
                }
            }
        }
    });
}

// 初始化业务分布饼图
function initDistributionChart() {
    const ctx = document.getElementById('distributionChart');
    if (!ctx) return;

    // 生成模拟数据
    const data = {
        labels: ['产品销售', '技术服务', '咨询收入', '其他收入'],
        datasets: [{
            data: [45, 25, 20, 10],
            backgroundColor: [
                '#667eea',
                '#764ba2',
                '#f093fb',
                '#f5576c'
            ],
            borderWidth: 2,
            borderColor: '#fff'
        }]
    };

    new Chart(ctx, {
        type: 'doughnut',
        data: data,
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: {
                    position: 'right',
                },
                tooltip: {
                    callbacks: {
                        label: function(context) {
                            const label = context.label || '';
                            const value = context.parsed || 0;
                            const total = context.dataset.data.reduce((a, b) => a + b, 0);
                            const percentage = ((value / total) * 100).toFixed(1);
                            return `${label}: ${percentage}%`;
                        }
                    }
                }
            }
        }
    });
}

// 更新最新动态
function updateRecentActivities() {
    const activities = [
        {
            type: 'create',
            text: '新增销售单 SI20240122123456，客户：ABC科技有限公司',
            time: '5分钟前',
            icon: 'create'
        },
        {
            type: 'update',
            text: '更新供应商信息 - DEF包装材料厂',
            time: '15分钟前',
            icon: 'update'
        },
        {
            type: 'create',
            text: '生成资产负债表 - 2024年1月',
            time: '1小时前',
            icon: 'create'
        },
        {
            type: 'delete',
            text: '删除过账交易 T001234',
            time: '2小时前',
            icon: 'delete'
        },
        {
            type: 'update',
            text: '完成银行对账 - 工商银行',
            time: '3小时前',
            icon: 'update'
        }
    ];

    const activitiesList = document.getElementById('activitiesList');
    activitiesList.innerHTML = activities.map(activity => `
        <div class="activity-item">
            <div class="activity-icon ${activity.icon}">
                <i class="fas fa-${activity.icon === 'create' ? 'plus' : activity.icon === 'update' ? 'edit' : 'trash'}"></i>
            </div>
            <div class="activity-content">
                <div class="activity-text">${activity.text}</div>
                <div class="activity-time">${activity.time}</div>
            </div>
        </div>
    `).join('');
}

// 更新系统信息
function updateSystemInfo() {
    // 上次备份时间
    document.getElementById('lastBackupTime').textContent = `上次备份：${dashboardData.lastBackupTime}`;

    // 在线用户数
    document.getElementById('onlineUsersCount').textContent = `${dashboardData.onlineUsers}人在线`;
}

// 绑定事件
function bindEvents() {
    // 时间周期选择变化
    document.getElementById('periodSelect').addEventListener('change', updateFinancialData);

    // 趋势图周期选择
    document.getElementById('trendPeriod').addEventListener('change', function() {
        // 重新加载趋势图数据
        updateTrendChart();
    });

    // 分布图类型选择
    document.getElementById('distributionType').addEventListener('change', function() {
        // 重新加载分布图数据
        updateDistributionChart();
    });
}

// 更新趋势图
function updateTrendChart() {
    // 这里可以重新加载数据并更新图表
    console.log('更新趋势图数据...');
}

// 更新分布图
function updateDistributionChart() {
    // 这里可以重新加载数据并更新图表
    console.log('更新分布图数据...');
}

// 导航到指定页面
function navigateTo(page) {
    window.location.href = page;
}

// 快速操作函数
function quickAddTransaction() {
    navigateTo('transaction-posting.html');
}

function quickGenerateReport() {
    navigateTo('balance-sheet.html');
}

function quickCreateInvoice() {
    navigateTo('customer-sales.html');
}

function quickAddCustomer() {
    navigateTo('customer-sales.html');
}

function quickAddSupplier() {
    navigateTo('supplier-management.html');
}

function quickReconciliation() {
    navigateTo('reconciliation.html');
}

function quickReport() {
    navigateTo('balance-sheet.html');
}

// 执行数据备份
async function performBackup() {
    try {
        showMessage('开始数据备份...', 'info');

        // 模拟备份过程
        await new Promise(resolve => setTimeout(resolve, 2000));

        showMessage('数据备份成功！', 'success');

        // 更新备份时间
        const now = new Date();
        const timeStr = `${now.getHours()}:${String(now.getMinutes()).padStart(2, '0')}`;
        document.getElementById('lastBackupTime').textContent = `上次备份：${timeStr}`;

    } catch (error) {
        console.error('数据备份失败:', error);
        showMessage('数据备份失败', 'error');
    }
}

// 格式化货币
function formatCurrency(amount) {
    return '¥' + Math.abs(amount).toLocaleString();
}

// 生成日期标签
function generateDateLabels(days) {
    const labels = [];
    const now = new Date();

    for (let i = days - 1; i >= 0; i--) {
        const date = new Date(now);
        date.setDate(date.getDate() - i);
        labels.push(date.toLocaleDateString('zh-CN', { month: 'short', day: 'numeric' }));
    }

    return labels;
}

// 生成随机数据
function generateRandomData(count, min, max) {
    const data = [];
    for (let i = 0; i < count; i++) {
        data.push(Math.floor(Math.random() * (max - min + 1)) + min);
    }
    return data;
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

// 退出登录
function logout() {
    if (confirm('确定要退出登录吗？')) {
        localStorage.removeItem('currentUser');
        localStorage.removeItem('token');
        window.location.href = 'login.html';
    }
}