# Web.xml配置文件使用说明

## 已生成的web.xml配置文件已更新，包含以下映射配置：

## Servlet映射配置

### 核心管理模块
1. **AccountServlet** - `/account/*`
2. **TransactionServlet** - `/transaction/*`
3. **ReconciliationServlet** - `/reconciliation/*`
4. **BalanceSheetServlet** - `/balanceSheet/*`

### 采购/销售管理模块
5. **PurchaseOrderServlet** - `/purchaseOrder/*`
6. **SalesInvoiceServlet** - `/salesInvoice/*`

### 基础资料管理模块
7. **SupplierServlet** - `/supplier/*`
8. **CustomerServlet** - `/customer/*`
9. **EmployeeServlet** - `/employee/*`

## 每个Servlet的load-on-startup优先级

按照业务重要性设置优先级：
1. **AccountServlet** - load-on-startup: 1 （会计科目管理，核心功能）
2. **TransactionServlet** - load-on-startup: 2 （交易处理核心）
3. **ReconciliationServlet** - load-on-startup: 3 （对账功能）
4. **BalanceSheetServlet** - load-on-startup: 4（报表生成）
5. **PurchaseOrderServlet** - load-on-startup: 5（采购管理）
6. **SalesInvoiceServlet** - load-on-startup: 6（销售管理）
7. **SupplierServlet** - load-on-startup: 7（供应商管理）
8. **CustomerServlet** - load-on-startup: 8（客户管理）
9. **EmployeeServlet** - load-on-startup: 9（员工管理）

## URL映射规则

- **RESTful风格**：所有URL以模块名开头，使用/*支持多路径
- **统一后缀**：所有映射以模块名开头，便于分类管理
- **path支持多级**：`/account/*` 可支持 `/account/get`, `/account/list` 等二级路径

## 配置要点

1. **字符编码统一设置** - 每个Servlet都设置UTF-8编码
2. **JSON响应格式** - 统一使用 application/json 响应格式
3. **错误页面配置** - 404、500错误页面统一管理
4. **会话管理** - 30分钟超时，Cookie安全配置
5. **MIME类型映射** - 支持JSON、XML、字体、图片等常见格式

## 使用方法

在Servlet中通过 `request.getParameter("action")`参数来区分不同的操作类型：
- 查询类操作使用 `doGet` 方法
- 增删改类操作使用 `doPost` 方法
- 每个action参数通过 `ResponseUtil.getParameter()` 获取并统一校验

## 错误处理

所有Servlet都统一使用以下错误处理模式：
1. 捕获ServiceException和DaoException
2. 提取异常信息返回500错误JSON响应
3. 避免直接抛出异常到页面

## 依赖初始化

每个Servlet在init()方法中：
1. 实例化对应的Service实现类
2. 注入所需的DAO依赖
3. 确保Service实例只初始化一次，避免重复创建

这个web.xml配置可以直接部署到Tomcat的web.xml中使用。