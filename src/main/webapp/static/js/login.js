// 登录页面 JavaScript
document.addEventListener('DOMContentLoaded', function() {
    const loginForm = document.getElementById('loginForm');
    const loginAccount = document.getElementById('loginAccount');
    const loginPassword = document.getElementById('loginPassword');
    const loginBtn = document.getElementById('loginBtn');
    const loginLoading = document.getElementById('loginLoading');
    const loginError = document.getElementById('loginError');
    const errorMessage = document.getElementById('errorMessage');
    const accountError = document.getElementById('accountError');
    const passwordError = document.getElementById('passwordError');

    // 配置axios默认设置
    axios.defaults.timeout = 10000; // 10秒超时
    axios.defaults.headers.post['Content-Type'] = 'application/json';

    // 表单验证函数
    function validateForm() {
        let isValid = true;

        // 重置错误消息
        accountError.textContent = '';
        passwordError.textContent = '';
        loginAccount.classList.remove('error');
        loginPassword.classList.remove('error');

        // 验证登录账号
        if (!loginAccount.value.trim()) {
            accountError.textContent = '请输入登录账号';
            loginAccount.classList.add('error');
            isValid = false;
        }

        // 验证密码
        if (!loginPassword.value.trim()) {
            passwordError.textContent = '请输入密码';
            loginPassword.classList.add('error');
            isValid = false;
        }

        return isValid;
    }

    // 显示错误消息
    function showError(message) {
        errorMessage.textContent = message;
        loginError.style.display = 'block';
    }

    // 隐藏错误消息
    function hideError() {
        loginError.style.display = 'none';
        errorMessage.textContent = '';
    }

    // 显示加载状态
    function showLoading() {
        loginBtn.disabled = true;
        loginLoading.style.display = 'block';
        hideError();
    }

    // 隐藏加载状态
    function hideLoading() {
        loginBtn.disabled = false;
        loginLoading.style.display = 'none';
    }

    // 处理登录成功
    function handleLoginSuccess(response) {
        console.log("进入成功逻辑，后端返回数据：", response.data); // 新增调试日志
        const userData = response.data.data;
        sessionStorage.setItem('currentUser', JSON.stringify(userData));
//        console.log('登录成功:', response.data);
//
//        // 保存用户信息到sessionStorage
//        if (response.data.data) {
//            sessionStorage.setItem('currentUser', JSON.stringify(response.data.data));
//        }


        // 跳转到系统首页
        window.location.href = 'dashboard.html';
    }

    // 处理登录失败
    function handleLoginError(error) {
        console.error('登录失败:', error);

        let message = '登录失败，请重试';

        if (error.response) {
            // 服务器返回了错误状态码
            switch (error.response.status) {
                case 400:
                    message = '请求参数错误';
                    break;
                case 401:
                    message = '账号或密码错误';
                    break;
                case 403:
                    message = '账户已被禁用，请联系管理员';
                    break;
                case 404:
                    message = '用户不存在';
                    break;
                case 500:
                    message = '服务器内部错误';
                    break;
                default:
                    message = error.response.data.message || '登录失败';
            }
        } else if (error.request) {
            // 网络错误
            message = '网络连接失败，请检查网络设置';
        }

        showError(message);
    }

    // 表单提交处理
    loginForm.addEventListener('submit', function(e) {
        e.preventDefault();

        // 表单验证
        if (!validateForm()) {
            return;
        }

        // 显示加载状态
        showLoading();

        // 准备登录数据
        const loginData = {
            loginAccount: loginAccount.value.trim(),
            loginPassword: loginPassword.value.trim()
        };

        // 发送登录请求
        axios.post('/smartaccount/api/login', loginData)
            .then(function(response) {
                hideLoading();
                if (response.data.code === 200) {
                  handleLoginSuccess(response); // 进入成功逻辑，跳转首页
                } else {
                  // 后端返回其他code（如401）时，显示后端的msg
                  showError(response.data.msg || '登录失败');
                }
            })
            .catch(function(error) {
                hideLoading();
                handleLoginError(error);
            });
    });

    // 输入框焦点事件处理
    loginAccount.addEventListener('focus', function() {
        this.classList.remove('error');
        accountError.textContent = '';
    });

    loginPassword.addEventListener('focus', function() {
        this.classList.remove('error');
        passwordError.textContent = '';
    });

    // 输入框回车键处理
    loginPassword.addEventListener('keypress', function(e) {
        if (e.key === 'Enter') {
            loginForm.dispatchEvent(new Event('submit'));
        }
    });

    // 清除错误提示
    loginAccount.addEventListener('input', function() {
        if (this.value.trim()) {
            accountError.textContent = '';
            this.classList.remove('error');
        }
    });

    loginPassword.addEventListener('input', function() {
        if (this.value.trim()) {
            passwordError.textContent = '';
            this.classList.remove('error');
        }
    });

    // 页面加载完成后聚焦到账号输入框
    loginAccount.focus();
});