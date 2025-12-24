# 小微企业财务管理系统 - 前端

## 项目结构

```
smartaccount-frontend/
├── static/                 # 静态资源文件
│   ├── css/               # CSS样式文件
│   │   ├── login.css      # 登录页面样式
│   │   └── dashboard.css  # 仪表盘页面样式
│   ├── js/                # JavaScript文件
│   │   ├── login.js       # 登录页面逻辑
│   │   └── dashboard.js   # 仪表盘页面逻辑
│   └── images/            # 图片资源（预留）
├── pages/                 # HTML页面
│   ├── login.html         # 登录页面
│   └── dashboard.html     # 系统首页/仪表盘
├── lib/                   # 第三方库
│   └── axios.min.js       # Axios库
└── README.md              # 项目说明文档
```

## 技术栈

- **HTML5**: 页面结构
- **CSS3**: 样式和响应式设计
- **JavaScript (ES6+)**: 前端逻辑
- **Axios**: HTTP请求库
- **Bootstrap**: 可选的UI框架（后续可引入）

## 功能模块

### 已完成
- ✅ 登录页面
  - 表单验证（账号密码非空验证）
  - 接口调用（POST /account/login）
  - 响应式设计
  - 错误处理和用户提示

### 开发中
- 🔄 系统首页/仪表盘
- 🔄 会计科目管理
- 🔄 记账分录过账
- 🔄 对账功能
- 🔄 资产负债表生成
- 🔄 供应商管理
- 🔄 客户管理
- 🔄 采购订单管理
- 🔄 销售发票管理

## 接口规范

### 用户认证
- `POST /account/login` - 用户登录
  - 请求参数: `{ loginAccount, loginPassword }`
  - 响应: `{ success, data, message }`

### 后续接口（待开发）
- `GET /account/logout` - 用户退出
- `GET /transactions` - 获取交易记录
- `POST /transactions` - 创建交易记录
- ...（其他业务接口）

## 使用说明

1. 将项目部署到Web服务器
2. 确保后端服务已启动（Servlet+JDBC框架）
3. 访问 `pages/login.html` 开始使用
4. 使用系统分配的账号密码进行登录

## 开发注意事项

1. 所有AJAX请求都使用axios库
2. 用户信息存储在sessionStorage中
3. 响应时间要求不超过3秒
4. 需要适配不同屏幕尺寸（移动端友好）
5. 表单验证和错误处理要完善

## 部署要求

- Web服务器（如Apache、Nginx等）
- 后端Java服务（Servlet容器）
- 数据库连接（与后端一致）