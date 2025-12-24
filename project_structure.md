# 中小企业财务管理系统项目结构

## Maven项目目录结构

```
smartaccount-backend/
├── pom.xml                                    # Maven配置文件
├── README.md                                  # 项目说明文档
├── .gitignore                                # Git忽略文件
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── smartaccount/
│   │   │           ├── SmartAccountApplication.java     # 应用启动类
│   │   │           ├── config/                           # 配置包
│   │   │           │   ├── DatabaseConfig.java           # 数据库配置类
│   │   │           │   └── JdbcPoolConfig.java           # 连接池配置
│   │   │           ├── model/                            # 实体类包
│   │   │           │   ├── com.smartaccount.model.Employee.java                 # 员工实体
│   │   │           │   ├── com.smartaccount.model.Account.java                  # 账户实体
│   │   │           │   ├── com.smartaccount.model.Book.java                     # 账簿实体
│   │   │           │   ├── com.smartaccount.model.Transaction.java              # 交易实体
│   │   │           │   ├── com.smartaccount.model.Split.java                    # 分录实体
│   │   │           │   ├── com.smartaccount.model.Tax.java                      # 税务实体
│   │   │           │   ├── com.smartaccount.model.TaxLine.java                  # 税务明细实体
│   │   │           │   ├── com.smartaccount.model.Supplier.java                 # 供应商实体
│   │   │           │   ├── com.smartaccount.model.Customer.java                 # 客户实体
│   │   │           │   ├── com.smartaccount.model.Bill.java                     # 账单实体
│   │   │           │   └── com.smartaccount.model.Invoice.java                  # 发票实体
│   │   │           ├── dao/                              # 数据访问层
│   │   │           │   ├── BaseDao.java                  # 基础DAO接口
│   │   │           │   ├── impl/                         # DAO实现包
│   │   │           │   │   ├── BaseDaoImpl.java          # 基础DAO实现
│   │   │           │   │   ├── EmployeeDaoImpl.java      # 员工DAO实现
│   │   │           │   │   ├── AccountDaoImpl.java       # 账户DAO实现
│   │   │           │   │   ├── TransactionDaoImpl.java   # 交易DAO实现
│   │   │           │   │   ├── BookDaoImpl.java          # 账簿DAO实现
│   │   │           │   │   ├── SupplierDaoImpl.java      # 供应商DAO实现
│   │   │           │   │   ├── CustomerDaoImpl.java      # 客户DAO实现
│   │   │           │   │   ├── BillDaoImpl.java          # 账单DAO实现
│   │   │           │   │   └── InvoiceDaoImpl.java       # 发票DAO实现
│   │   │           │   ├── EmployeeDao.java              # 员工DAO接口
│   │   │           │   ├── AccountDao.java               # 账户DAO接口
│   │   │           │   ├── TransactionDao.java           # 交易DAO接口
│   │   │           │   ├── BookDao.java                  # 账簿DAO接口
│   │   │           │   ├── SupplierDao.java              # 供应商DAO接口
│   │   │           │   ├── CustomerDao.java              # 客户DAO接口
│   │   │           │   ├── BillDao.java                  # 账单DAO接口
│   │   │           │   └── InvoiceDao.java               # 发票DAO接口
│   │   │           ├── service/                          # 业务逻辑层
│   │   │           │   ├── BaseService.java              # 基础服务接口
│   │   │           │   ├── impl/                         # 服务实现包
│   │   │           │   │   ├── AccountServiceImpl.java   # 账户服务实现
│   │   │           │   │   ├── TransactionServiceImpl.java # 交易服务实现
│   │   │           │   │   ├── ReportServiceImpl.java    # 报表服务实现
│   │   │           │   │   ├── PurchaseServiceImpl.java  # 采购服务实现
│   │   │           │   │   ├── SalesServiceImpl.java     # 销售服务实现
│   │   │           │   │   ├── EmployeeServiceImpl.java  # 员工服务实现
│   │   │           │   │   ├── SupplierServiceImpl.java  # 供应商服务实现
│   │   │           │   │   ├── CustomerServiceImpl.java  # 客户服务实现
│   │   │           │   │   ├── BillServiceImpl.java      # 账单服务实现
│   │   │           │   │   └── InvoiceServiceImpl.java   # 发票服务实现
│   │   │           │   ├── AccountService.java           # 账户服务接口
│   │   │           │   ├── TransactionService.java       # 交易服务接口
│   │   │           │   ├── ReportService.java            # 报表服务接口
│   │   │           │   ├── PurchaseService.java          # 采购服务接口
│   │   │           │   ├── SalesService.java             # 销售服务接口
│   │   │           │   ├── EmployeeService.java          # 员工服务接口
│   │   │           │   ├── SupplierService.java          # 供应商服务接口
│   │   │           │   ├── CustomerService.java          # 客户服务接口
│   │   │           │   ├── BillService.java              # 账单服务接口
│   │   │           │   └── InvoiceService.java           # 发票服务接口
│   │   │           ├── controller/                       # 控制器层
│   │   │           │   ├── servlet/                      # Servlet控制器
│   │   │           │   │   ├── BaseServlet.java          # 基础Servlet
│   │   │           │   │   ├── AccountServlet.java       # 账户管理Servlet
│   │   │           │   │   ├── TransactionServlet.java   # 交易管理Servlet
│   │   │           │   │   ├── ReportServlet.java        # 报表管理Servlet
│   │   │           │   │   ├── PurchaseServlet.java      # 采购管理Servlet
│   │   │           │   │   ├── SalesServlet.java         # 销售管理Servlet
│   │   │           │   │   ├── EmployeeServlet.java      # 员工管理Servlet
│   │   │           │   │   ├── SupplierServlet.java      # 供应商管理Servlet
│   │   │           │   │   ├── CustomerServlet.java      # 客户管理Servlet
│   │   │           │   │   ├── BillServlet.java          # 账单管理Servlet
│   │   │           │   │   ├── InvoiceServlet.java       # 发票管理Servlet
│   │   │           │   │   ├── BookServlet.java          # 账簿管理Servlet
│   │   │           │   │   └── LoginServlet.java         # 登录Servlet
│   │   │           │   └── filter/                       # 过滤器
│   │   │           │       ├── CharacterEncodingFilter.java   # 字符编码过滤器
│   │   │           │       ├── AuthenticationFilter.java     # 认证过滤器
│   │   │           │       └── AuthorizationFilter.java      # 授权过滤器
│   │   │           ├── util/                             # 工具类包
│   │   │           │   ├── DatabaseUtil.java             # 数据库工具类
│   │   │           │   ├── JsonUtil.java                 # JSON工具类
│   │   │           │   ├── DateUtil.java                 # 日期工具类
│   │   │           │   ├── StringUtil.java               # 字符串工具类
│   │   │           │   ├── ValidationUtil.java           # 验证工具类
│   │   │           │   ├── PageUtil.java                 # 分页工具类
│   │   │           │   └── ResponseUtil.java             # 响应工具类
│   │   │           ├── exception/                        # 异常类包
│   │   │           │   ├── BusinessException.java        # 业务异常
│   │   │           │   ├── DataAccessException.java      # 数据访问异常
│   │   │           │   └── ServiceException.java         # 服务异常
│   │   │           ├── constant/                         # 常量包
│   │   │           │   ├── AccountType.java              # 账户类型常量
│   │   │           │   ├── TransactionStatus.java        # 交易状态常量
│   │   │           │   ├── UserRole.java                 # 用户角色常量
│   │   │           │   └── ResponseCode.java             # 响应代码常量
│   │   │           └── dto/                              # 数据传输对象
│   │   │               ├── PageResult.java               # 分页结果
│   │   │               ├── ApiResponse.java              # API响应
│   │   │               ├── AccountBalanceDTO.java        # 账户余额DTO
│   │   │               ├── TransactionDetailDTO.java     # 交易明细DTO
│   │   │               └── BalanceSheetDTO.java          # 资产负债表DTO
│   │   ├── resources/                                    # 资源文件目录
│   │   │   ├── jdbc.properties                          # 数据库配置文件
│   │   │   ├── log4j2.xml                               # 日志配置文件
│   │   │   ├── messages.properties                      # 国际化消息文件
│   │   │   └── application.properties                    # 应用配置文件
│   │   └── webapp/
│   │       ├── WEB-INF/
│   │       │   ├── web.xml                              # Web应用配置文件
│   │       │   └── jsp/                                 # JSP页面目录
│   │       │       ├── index.jsp                         # 首页
│   │       │       ├── login.jsp                         # 登录页面
│   │       │       ├── account/                          # 账户管理页面
│   │       │       ├── transaction/                      # 交易管理页面
│   │       │       ├── report/                           # 报表管理页面
│   │       │       ├── purchase/                         # 采购管理页面
│   │       │       ├── sales/                            # 销售管理页面
│   │       │       └── employee/                         # 员工管理页面
│   │       ├── css/                                      # CSS样式文件
│   │       │   ├── bootstrap.min.css
│   │       │   └── custom.css
│   │       ├── js/                                       # JavaScript文件
│   │       │   ├── jquery.min.js
│   │       │   ├── bootstrap.min.js
│   │       │   └── custom.js
│   │       ├── images/                                   # 图片文件
│   │       │   └── logo.png
│   │       └── index.html                                # 首页HTML文件
│   └── test/
│       └── java/
│           └── com/
│               └── smartaccount/
│                   ├── test/                             # 测试包
│                   │   ├── dao/                          # DAO测试
│                   │   │   ├── AccountDaoTest.java
│                   │   │   ├── TransactionDaoTest.java
│                   │   │   └── EmployeeDaoTest.java
│                   │   ├── service/                      # 服务测试
│                   │   │   ├── AccountServiceTest.java
│                   │   │   ├── TransactionServiceTest.java
│                   │   │   └── ReportServiceTest.java
│                   │   └── util/                         # 工具类测试
│                   │       ├── DatabaseUtilTest.java
│                   │       └── JsonUtilTest.java
│                   └── integration/                       # 集成测试
│                       ├── AccountIntegrationTest.java
│                       └── TransactionIntegrationTest.java
├── target/                                             # Maven构建输出目录
│   ├── classes/                                         # 编译后的类文件
│   ├── test-classes/                                    # 测试类文件
│   └── smartaccount-backend.war                         # 部署包
├── .idea/                                              # IDEA项目配置目录
│   ├── modules.xml
│   ├── workspace.xml
│   └── misc.xml
└── docs/                                               # 文档目录
    ├── api.md                                           # API文档
    ├── database.md                                      # 数据库文档
    └── deployment.md                                    # 部署文档
```

## 模块说明

### 1. 配置层 (config)
- 数据库连接配置
- 连接池配置
- 应用程序配置

### 2. 实体层 (model)
- 对应数据库表的Java对象
- 包含getter/setter方法
- 实现序列化接口

### 3. 数据访问层 (dao)
- 数据库操作接口
- 实现类使用JDBC
- 包含CRUD操作

### 4. 业务逻辑层 (service)
- 业务逻辑处理
- 事务管理
- 数据验证

### 5. 控制器层 (controller)
- Servlet处理HTTP请求
- 调用服务层处理业务
- 返回响应结果

### 6. 工具类层 (util)
- 数据库工具类
- JSON处理工具
- 日期处理工具
- 验证工具类

### 7. 过滤器 (filter)
- 字符编码过滤
- 认证授权过滤
- 请求日志过滤

### 8. 异常处理 (exception)
- 自定义异常类
- 全局异常处理

### 9. 数据传输对象 (dto)
- 数据传输对象
- 分页结果封装
- API响应封装

### 10. 常量定义 (constant)
- 系统常量
- 枚举类型定义