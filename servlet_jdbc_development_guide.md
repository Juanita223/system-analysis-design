# 中小企业财务软件后端开发指导 - Servlet+JDBC框架

## 项目概述
基于已有的MySQL数据库结构（smartaccount数据库），开发一套完整的中小企业财务管理后端系统，采用Servlet+JDBC技术栈。

## 开发环境要求
- IDE: IntelliJ IDEA 2024.3.5
- JDK: 8或以上
- Web服务器: Apache Tomcat 9.0+
- 数据库: MySQL 8.0+
- 构建工具: Maven

## 第一步：项目初始化和配置

### 提示��模板：
```
请帮我创建一个基于Maven的Web项目，用于中小企业财务管理系统。项目要求：

1. 使用Maven创建Web应用程序项目
2. 配置pom.xml，包含以下依赖：
   - Servlet API (javax.servlet-api)
   - MySQL Connector/J
   - JDBC连接池 (HikariCP或DBCP2)
   - JSON处理 (Jackson或Gson)
   - 日志框架 (SLF4J + Logback)
   - 工具类 (Apache Commons Lang, Commons Collections)

3. 项目结构要求：
   ```
   src/
   ├── main/
   │   ├── java/
   │   │   └── com/
   │   │       └── smartaccount/
   │   │           ├── config/     (配置类)
   │   │           ├── model/      (实体类)
   │   │           ├── dao/        (数据访问层)
   │   │           ├── service/    (业务逻辑层)
   │   │           ├── controller/ (Servlet控制器)
   │   │           ├── util/       (工具类)
   │   │           └── filter/     (过滤器)
   │   ├── resources/
   │   │   ├── database.properties (数据库配置)
   │   │   └── logback.xml        (日志配置)
   │   └── webapp/
   │       ├── WEB-INF/
   │       │   └── web.xml        (Web应用配置)
   │       └── index.html
   └── test/
       └── java/
           └── com/
               └── smartaccount/
                   └── test/       (测试类)
   ```

请提供完整的pom.xml配置文件内容。
```

## 第二步：数据库连接配置

### 提示词模板：
```
基于之前的数据库配置，请帮我创建：

1. 数据库连接配置类 (DatabaseConfig.java)：
   - 读取database.properties配置文件
   - 使用HikariCP连接池
   - 提供获取数据库连接的工具方法
   - 包含连接池初始化和关闭方法

2. database.properties配置文件：
   ```
   # 数据库连接配置
   db.driver=com.mysql.cj.jdbc.Driver
   db.url=jdbc:mysql://localhost:3306/smartaccount?useSSL=false&serverTimezone=UTC&characterEncoding=utf8
   db.username=JYW
   db.password=Mysql@123

   # 连接池配置
   pool.maximumPoolSize=20
   pool.minimumIdle=5
   pool.connectionTimeout=30000
   pool.idleTimeout=600000
   pool.maxLifetime=1800000
   ```

3. 数据库工具类 (DatabaseUtil.java)：
   - 提供事务管理方法
   - 提供批量操作方法
   - 提供异常处理和日志记录

请确保代码具有良好的异常处理和资源管理。
```

## 第三步：实体类设计

### 提示词模板：
```
根据smartaccount数据库表结构，请创建对应的Java实体类：

1. com.smartaccount.model.Employee.java (对应employees表)
2. com.smartaccount.model.RolePermission.java (对应role_permissions表)
3. com.smartaccount.model.Account.java (对应accounts表)
4. com.smartaccount.model.Tax.java (对应taxes表)
5. com.smartaccount.model.TaxLine.java (对应tax_lines表)
6. com.smartaccount.model.Supplier.java (对应suppliers表)
7. com.smartaccount.model.Customer.java (对应customers表)
8. com.smartaccount.model.Book.java (对应books表)
9. com.smartaccount.model.Transaction.java (对应transactions表)
10. com.smartaccount.model.Split.java (对应splits表)
11. com.smartaccount.model.Bill.java (对应bills表)
12. com.smartaccount.model.Invoice.java (对应invoices表)

每个实体类要求：
- 包含所有表字段对应的私有属性
- 提供getter和setter方法
- 提供无参和有参构造函数
- 重写toString()方法
- 重写equals()和hashCode()方法（基于主键）
- 对于日期类型使用java.time.LocalDateTime或Date
- 对于金额类型使用BigDecimal而非float

注意处理表之间的关联关系：
- Account的自关联关系 (parentId)
- Split与Transaction、Account的关联
- Bill与Supplier、Transaction的关联
- Invoice与Customer、Transaction的关联
```

## 第四步：数据访问层(DAO)

### 提示词模板：
```
请为每个实体类创建对应的DAO接口和实现类：

1. 创建通用DAO接口 (BaseDAO<T>)：
   - 定义通用的CRUD操作方法
   - 包含分页查询方法
   - 包含条件查询方法

2. 为每个实体创建具体的DAO接口和实现：
   - EmployeeDAO.java 和 EmployeeDAOImpl.java
   - AccountDAO.java 和 AccountDAOImpl.java
   - TransactionDAO.java 和 TransactionDAOImpl.java
   - 等等...

3. 每个DAO实现类要求：
   - 使用PreparedStatement防止SQL注入
   - 实现事务管理
   - 包含完整的异常处理
   - 提供批量操作方法
   - 提供复杂查询方法（如多表关联查询）

4. 特别注意以下复杂查询：
   - 根据账户层级查询账户树
   - 交易分录的复杂查询
   - 账单和发票的统计查询
   - 账户余额的实时计算

5. 使用ResultSetHandler或自定义结果集映射
```

## 第五步：业务逻辑层(Service)

### 提示词模板：
```
创建业务逻辑层接口和实现类：

1. 创建通用Service接口 (BaseService<T>)：
   - 定义业务层基础操作
   - 包含事务管理方法

2. 具体Service类：
   - EmployeeService.java 和 EmployeeServiceImpl.java
   - AccountService.java 和 AccountServiceImpl.java
   - TransactionService.java 和 TransactionServiceImpl.java
   - BillService.java 和 BillServiceImpl.java
   - InvoiceService.java 和 InvoiceServiceImpl.java
   - 等等...

3. 业务逻辑要求：
   - 实现完整的财务业务逻辑
   - 处理账户余额的自动更新
   - 实现交易的借贷平衡检查
   - 处理账单和发票的状态流转
   - 实现税务计算逻辑
   - 提供财务报表生成方法

4. 核心业务方法：
   - 创建交易并确保借贷平衡
   - 账户余额查询和更新
   - 账单/发票的生成和支付处理
   - 财务数据统计分析
   - 用户权限验证
```

## 第六步：Servlet控制器

### 提示词模板：
```
创建RESTful API Servlet控制器：

1. 基础Servlet配置：
   - 统一设置请求编码和响应格式
   - 实现请求参数验证
   - 统一异常处理

2. 各模块Servlet：
   - UserServlet.java (用户登录、注册、权限管理)
   - AccountServlet.java (账户管理)
   - TransactionServlet.java (交易管理)
   - BillServlet.java (账单管理)
   - InvoiceServlet.java (发票管理)
   - ReportServlet.java (报表生成)

3. API设计要求：
   - 遵循RESTful设计规范
   - 使用JSON进行数据交换
   - 提供统一的响应格式
   - 实现分页和排序功能
   - 提供批量操作接口

4. 请求处理示例：
   ```
   GET    /api/accounts          - 获取账户列表
   POST   /api/accounts          - 创建账户
   GET    /api/accounts/{id}     - 获取账户详情
   PUT    /api/accounts/{id}     - 更新账户
   DELETE /api/accounts/{id}     - 删除账户
   ```

5. 实现HTTP方法映射：
   - doGet() - 查询操作
   - doPost() - 创建操作
   - doPut() - 更新操作
   - doDelete() - 删除操作
```

## 第七步：过滤器和安全

### 提示词模板：
```
创建系统过滤器和安全机制：

1. 认证过滤器 (AuthenticationFilter)：
   - 验证用户登录状态
   - 实现Session管理
   - 处理登录页面跳转

2. 权限过滤器 (AuthorizationFilter)：
   - 基于用户角色验证访问权限
   - 实现不同角色的功能限制
   - 记录访问日志

3. 字符编码过滤器 (CharacterEncodingFilter)：
   - 统一设置请求和响应编码
   - 解决中文乱码问题

4. CORS过滤器 (CORSFilter)：
   - 处理跨域请求
   - 设置安全的CORS策略

5. 安全措施：
   - 防止SQL注入
   - 防止XSS攻击
   - 实现CSRF防护
   - 敏感数据加密存储
```

## 第八步：工具类和辅助功能

### 提示词模板：
```
创建系统工具类：

1. JSON工具类 (JsonUtil)：
   - 封装Jackson/Gson操作
   - 提供对象与JSON互转方法
   - 处理日期格式化

2. 加密工具类 (EncryptUtil)：
   - MD5/SHA密码加密
   - AES敏感数据加密
   - 生成随机密钥

3. 验证工具类 (ValidationUtil)：
   - 邮箱格式验证
   - 手机号格式验证
   - 财务数据验证

4. 日期工具类 (DateUtil)：
   - 日期格式转换
   - 日期计算方法
   - 财务期间处理

5. 分页工具类 (PageUtil)：
   - 分页参数封装
   - 分页结果处理

6. 响应工具类 (ResponseUtil)：
   - 统一API响应格式
   - 错误码定义
   - 响应状态处理
```

## 第九步：异常处理和日志

### 提示词模板：
```
完善系统异常处理和日志记录：

1. 自定义异常类：
   - BusinessException.java (业务异常)
   - DataAccessException.java (数据访问异常)
   - AuthenticationException.java (认证异常)
   - AuthorizationException.java (授权异常)

2. 全局异常处理器 (ExceptionFilter)：
   - 捕获和处理所有异常
   - 记录详细的错误日志
   - 返回用户友好的错误信息

3. 日志配置 (logback.xml)：
   - 配置不同级别的日志输出
   - 文件滚动策略
   - 日志格式规范
   - 异步日志处理

4. 日志记录规范：
   - 业务操作日志
   - 异常错误日志
   - 性能监控日志
   - 安全审计日志
```

## 第十步：测试和部署

### 提示词模板：
```
创建测试类和部署配置：

1. 单元测试：
   - 使用JUnit创建DAO层测试
   - 使用Mockito测试Service层
   - 数据库测试使用内存数据库(H2)

2. 集成测试：
   - Servlet功能测试
   - API接口测试
   - 事务回滚测试

3. Tomcat配置：
   - 配置web.xml
   - 设置Servlet映射
   - 配置初始化参数

4. 部署脚本：
   - Maven构建配置
   - 数据库初始化脚本
   - 部署说明文档

5. 性能优化：
   - 数据库连接池调优
   - SQL查询优化
   - 缓存策略实现
   - 并发处理优化
```

## 开发顺序建议

1. **第1-2步**：项目搭建和数据库连接（1-2天）
2. **第3步**：实体类创建（1天）
3. **第4步**：数据访问层实现（3-4天）
4. **第5步**：业务逻辑层实现（4-5天）
5. **第6步**：Servlet控制器实现（3-4天）
6. **第7-8步**：安全性和工具类（2-3天）
7. **第9步**：异常处理和日志（1-2天）
8. **第10步**：测试和部署（2-3天）

## 特别注意事项

1. **财务数据精度**：始终使用BigDecimal处理金额计算
2. **事务管理**：确保财务操作的原子性和一致性
3. **数据安全**：敏感信息加密存储，传输安全
4. **并发控制**：防止并发操作导致的数据不一致
5. **审计日志**：记录所有财务操作的详细日志
6. **合规要求**：符合财务软件的相关法规要求

按照这个指导步骤，您可以逐步引导Claude完成整个后端系统的开发。每个步骤都有具体的提示词模板，可以直接复制给Claude使用。