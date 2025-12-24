// 全局变量
let currentAccounts = [];
let editingAccountId = null;
let deleteAccountId = null;

// 页面加载完成后初始化
document.addEventListener('DOMContentLoaded', function() {
    initPage();
});

// 初始化页面
function initPage() {

    loadAccountList();
    setupEventListeners();
}










// 设置事件监听器
function setupEventListeners() {
    // 搜索框实时搜索
    const searchInput = document.getElementById('search-input');
    searchInput.addEventListener('input', function() {
        searchAccounts();
    });

    // 模态框外部点击关闭
    document.getElementById('account-modal').addEventListener('click', function(e) {
        if (e.target === this) {
            closeModal();
        }
    });

    document.getElementById('delete-modal').addEventListener('click', function(e) {
        if (e.target === this) {
            closeDeleteModal();
        }
    });

    // ESC键关闭模态框
    document.addEventListener('keydown', function(e) {
        if (e.key === 'Escape') {
            closeModal();
            closeDeleteModal();
        }
    });
}

// 加载科目列表
async function loadAccountList() {
    try {
        showLoading();

        const response = await axios.get('/api/accounts');

        if (response.data.success) {
            currentAccounts = response.data.data;
            renderAccountTable(currentAccounts);
            updateParentAccountOptions();
        } else {
            showToast(response.data.message || '加载科目列表失败', 'error');
        }
    } catch (error) {
        console.error('加载科目列表失败:', error);
        if (error.response && error.response.status === 401) {
            showToast('登录已过期，请重新登录', 'error');
//            setTimeout(() => {
//                window.location.href = 'login.html';
//            }, 2000);
        } else {
            showToast('网络错误，请稍后重试', 'error');
        }
    } finally {
        hideLoading();
    }
}

// 渲染科目表格
function renderAccountTable(accounts) {
    const tbody = document.getElementById('account-tbody');
    const emptyState = document.getElementById('empty-state');

    if (accounts.length === 0) {
        tbody.innerHTML = '';
        emptyState.style.display = 'block';
        return;
    }

    emptyState.style.display = 'none';

    tbody.innerHTML = accounts.map(account => `
        <tr>
            <td>${account.code || ''}</td>
            <td>${account.name || ''}</td>
            <td>${getAccountTypeLabel(account.type)}</td>
            <td>${getParentAccountName(account.parentId)}</td>
            <td class="amount">${formatAmount(account.balance || 0)} ${account.currency || 'CNY'}</td>
            <td>${account.currency || 'CNY'}</td>
            <td>
                <div class="actions">
                    <button class="action-btn edit-btn" onclick="editAccount(${account.id})" title="编辑">
                        <i class="fas fa-edit"></i>
                    </button>
                    <button class="action-btn delete-btn" onclick="deleteAccount(${account.id})" title="删除">
                        <i class="fas fa-trash"></i>
                    </button>
                </div>
            </td>
        </tr>
    `).join('');
}

// 获取科目类型标签
function getAccountTypeLabel(type) {
    const typeMap = {
        'ASSET': '资产',
        'LIABILITY': '负债',
        'EQUITY': '所有者权益',
        'REVENUE': '收入',
        'EXPENSE': '费用'
    };
    return typeMap[type] || type;
}

// 获取父科目名称
function getParentAccountName(parentId) {
    if (!parentId) return '-';
    const parent = currentAccounts.find(acc => acc.id === parentId);
    return parent ? parent.name : '-';
}

// 格式化金额显示
function formatAmount(amount) {
    return new Intl.NumberFormat('zh-CN', {
        minimumFractionDigits: 2,
        maximumFractionDigits: 2
    }).format(amount);
}

// 搜索科目
function searchAccounts() {
    const searchTerm = document.getElementById('search-input').value.toLowerCase().trim();

    if (searchTerm === '') {
        renderAccountTable(currentAccounts);
        return;
    }

    const filteredAccounts = currentAccounts.filter(account =>
        (account.name && account.name.toLowerCase().includes(searchTerm)) ||
        (account.code && account.code.toLowerCase().includes(searchTerm))
    );

    renderAccountTable(filteredAccounts);
}

// 刷新科目列表
function refreshAccountList() {
    loadAccountList();
    showToast('科目列表已刷新', 'success');
}

// 打开新增科目模态框
function openAddAccountModal() {
    editingAccountId = null;
    document.getElementById('modal-title').textContent = '新增科目';
    document.getElementById('account-form').reset();
    document.getElementById('account-modal').classList.add('show');
}

// 编辑科目
function editAccount(accountId) {
    const account = currentAccounts.find(acc => acc.id === accountId);
    if (!account) {
        showToast('找不到该科目', 'error');
        return;
    }

    editingAccountId = accountId;
    document.getElementById('modal-title').textContent = '编辑科目';

    // 填充表单数据
    document.getElementById('account-name').value = account.name || '';
    document.getElementById('account-code').value = account.code || '';
    document.getElementById('account-type').value = account.type || '';
    document.getElementById('parent-account').value = account.parentId || '';
    document.getElementById('account-currency').value = account.currency || 'CNY';
    document.getElementById('account-unit').value = account.minUnit || '0.01';
    document.getElementById('account-description').value = account.description || '';

    document.getElementById('account-modal').classList.add('show');
}

// 保存科目
async function saveAccount(event) {
    event.preventDefault();

    const formData = new FormData(event.target);
    const accountData = {
        name: formData.get('name').trim(),
        code: formData.get('code').trim(),
        type: formData.get('type'),
        parentId: formData.get('parentId') || null,
        currency: formData.get('currency'),
        minUnit: parseFloat(formData.get('minUnit')) || 0.01,
        description: formData.get('description').trim()
    };

    // 验证数据
    if (!accountData.name || !accountData.code || !accountData.type) {
        showToast('请填写必填字段', 'error');
        return;
    }

    try {
        showLoading();

        const url = editingAccountId ? `/api/accounts/${editingAccountId}` : '/api/accounts';
        const method = editingAccountId ? 'PUT' : 'POST';

        const response = await axios({
            method: method,
            url: url,
            data: accountData,
            headers: {
                'Content-Type': 'application/json'
            }
        });

        if (response.data.success) {
            showToast(editingAccountId ? '科目更新成功' : '科目创建成功', 'success');
            closeModal();
            loadAccountList();
        } else {
            showToast(response.data.message || '保存失败', 'error');
        }
    } catch (error) {
        console.error('保存科目失败:', error);
        if (error.response && error.response.data) {
            showToast(error.response.data.message || '保存失败', 'error');
        } else {
            showToast('网络错误，请稍后重试', 'error');
        }
    } finally {
        hideLoading();
    }
}

// 删除科目
async function deleteAccount(accountId) {
    const account = currentAccounts.find(acc => acc.id === accountId);
    if (!account) {
        showToast('找不到该科目', 'error');
        return;
    }

    deleteAccountId = accountId;
    document.getElementById('delete-account-name').textContent = account.name;

    // 检查是否有交易记录
    try {
        showLoading();

        const response = await axios.get(`/api/accounts/${accountId}/transactions/count`);

        const hasTransactions = response.data.success && response.data.data > 0;
        const hasTransactionsWarning = document.getElementById('has-transactions-warning');

        if (hasTransactions) {
            hasTransactionsWarning.style.display = 'block';
            await loadTransferAccountOptions(accountId);
        } else {
            hasTransactionsWarning.style.display = 'none';
        }

        document.getElementById('delete-modal').classList.add('show');
    } catch (error) {
        console.error('检查交易记录失败:', error);
        showToast('无法检查交易记录', 'error');
    } finally {
        hideLoading();
    }
}

// 加载转移科目选项
async function loadTransferAccountOptions(excludeAccountId) {
    try {
        const response = await axios.get('/api/accounts');

        if (response.data.success) {
            const transferSelect = document.getElementById('transfer-account');
            const accounts = response.data.data.filter(acc => acc.id !== excludeAccountId);

            transferSelect.innerHTML = '<option value="">请选择转移科目</option>' +
                accounts.map(account =>
                    `<option value="${account.id}">${account.code} - ${account.name}</option>`
                ).join('');
        }
    } catch (error) {
        console.error('加载转移科目失败:', error);
    }
}

// 确认删除科目
async function confirmDelete() {
    const hasTransactionsWarning = document.getElementById('has-transactions-warning');
    const transferAccountId = document.getElementById('transfer-account').value;

    if (hasTransactionsWarning.style.display !== 'none' && !transferAccountId) {
        showToast('请选择转移科目', 'error');
        return;
    }

    try {
        showLoading();

        const deleteData = {
            transferAccountId: hasTransactionsWarning.style.display !== 'none' ? transferAccountId : null
        };

        const response = await axios({
            method: 'DELETE',
            url: `/api/accounts/${deleteAccountId}`,
            data: deleteData,
            headers: {
                'Content-Type': 'application/json'
            }
        });

        if (response.data.success) {
            showToast('科目删除成功', 'success');
            closeDeleteModal();
            loadAccountList();
        } else {
            showToast(response.data.message || '删除失败', 'error');
        }
    } catch (error) {
        console.error('删除科目失败:', error);
        if (error.response && error.response.data) {
            showToast(error.response.data.message || '删除失败', 'error');
        } else {
            showToast('网络错误，请稍后重试', 'error');
        }
    } finally {
        hideLoading();
    }
}

// 更新父科目选项
function updateParentAccountOptions() {
    const parentSelect = document.getElementById('parent-account');

    parentSelect.innerHTML = '<option value="">无（顶级科目）</option>' +
        currentAccounts.map(account =>
            `<option value="${account.id}">${account.code} - ${account.name}</option>`
        ).join('');
}

// 关闭模态框
function closeModal() {
    document.getElementById('account-modal').classList.remove('show');
    document.getElementById('account-form').reset();
    editingAccountId = null;
}

// 关闭删除模态框
function closeDeleteModal() {
    document.getElementById('delete-modal').classList.remove('show');
    document.getElementById('transfer-account').value = '';
    deleteAccountId = null;
}

//// 退出登录
//function logout() {
//    if (confirm('确定要退出登录吗？')) {
//        sessionStorage.removeItem('currentUser');
//        window.location.href = 'login.html';
//    }
//}

// 显示加载提示
function showLoading() {
    document.getElementById('loading').classList.add('show');
}

// 隐藏加载提示
function hideLoading() {
    document.getElementById('loading').classList.remove('show');
}

// 显示提示消息
function showToast(message, type = 'success') {
    const toast = document.getElementById('toast');
    const toastMessage = document.getElementById('toast-message');
    const toastContent = toast.querySelector('.toast-content');

    // 设置消息
    toastMessage.textContent = message;

    // 设置类型样式
    toast.className = 'toast ' + type;

    // 设置图标
    const icon = toastContent.querySelector('i');
    icon.className = type === 'success' ? 'fas fa-check-circle' :
                   type === 'error' ? 'fas fa-times-circle' :
                   'fas fa-info-circle';

    // 显示提示
    toast.classList.add('show');

    // 3秒后自动隐藏
    setTimeout(() => {
        toast.classList.remove('show');
    }, 3000);
}

// 错误处理
window.addEventListener('error', function(e) {
    console.error('页面错误:', e.error);
    showToast('页面出现错误，请刷新重试', 'error');
});

// 网络连接状态监听
window.addEventListener('online', function() {
    showToast('网络连接已恢复', 'success');
});

window.addEventListener('offline', function() {
    showToast('网络连接已断开', 'error');
});