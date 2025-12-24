# 中小企业财务管理系统 - 后端项目

## 项目概述

中小企业财务管理系统后端服务，基于Servlet+JDBC架构开发，支持账务处理、报表生成、采购/销售管理、基础资料管理四大核心功能模块。

## 技术栈

- **后端框架**: Servlet 4.0.1
- **数据库**: MySQL 8.0+
- **连接池**: HikariCP 5.0.1
- **JSON处理**: Jackson 2.15.2
- **日志框架**: Log4j2 2.20.0
- **构建工具**: Maven 3.8+
- **JDK版本**: OpenJDK 17
- **Web服务器**: Apache Tomcat 9.0+

## 环境要求

- JDK 17+
- Maven 3.8+
- MySQL 8.0+
- Apache Tomcat 9.0+
- IntelliJ IDEA 2024.3.5+

## 项目结构

```
smartaccount-backend/
├── src/
│   ├── main/
│   │   ├── java/com/smartaccount/     # Java源代码
│   │   ├── resources/                 # 资源文件
│   │   └── webapp/                    # Web应用文件
│   └── test/                          # 测试代码
├── pom.xml                            # Maven配置
├── README.md                          # 项目说明
└── docs/                              # 文档目录
```

## 快速开始

### 1. 数据库准备

1. 创建MySQL数据库：
```sql
CREATE DATABASE smartaccount CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. 执行数据库脚本：
```bash
mysql -u JYW -p smartaccount < 系统分析设计/smartaccount_database_fixed.sql
```

### 2. 项目配置

1. 克隆或下载项目到本地
2. 使用IntelliJ IDEA打开项目
3. 修改 `src/main/resources/jdbc.properties` 中的数据库连接信息

### 3. 项目构建

1. Maven构建：
```bash
mvn clean compile
```

2. 打包部署：
```bash
mvn clean package
```

### 4. 部署运行

#### 方式一：使用Tomcat Maven插件
```bash
mvn tomcat7:run
```
访问地址：http://localhost:8080/smartaccount

#### 方式二：部署到Tomcat服务器
1. 将 `target/smartaccount-backend.war` 复制到Tomcat的webapps目录
2. 启动Tomcat服务器
3. 访问地址：http://localhost:8080/smartaccount-backend/

## API接口说明

### 认证接口
- `POST /login` - 用户登录
- `POST /logout` - 用户退出

### 员工管理接口
- `GET /employee/list` - 获取员工列表
- `POST /employee/add` - 添加员工
- `PUT /employee/update` - 更新员工信息
- `DELETE /employee/delete/{id}` - 删除员工

### 账户管理接口
- `GET /account/list` - 获取账户列表
- `POST /account/add` - 添加账户
- `PUT /account/update` - 更新账户信息
- `DELETE /account/delete/{id}` - 删除账户
- `GET /account/balance/{id}` - 获取账户余额

### 交易管理接口
- `GET /transaction/list` - 获取交易列表
- `POST /transaction/add` - 创建交易
- `PUT /transaction/update` - 更新交易
- `POST /transaction/post/{id}` - 交易过账
- `DELETE /transaction/delete/{id}` - 删除交易

### 报表管理接口
- `GET /report/balance-sheet` - 资产负债表
- `GET /report/income-statement` - 损益表
- `GET /report/cash-flow` - 现金流量表

## 配置说明

### 数据库配置 (jdbc.properties)

```properties
# 数据库连接配置
jdbc.driver=com.mysql.cj.jdbc.Driver
jdbc.url=jdbc:mysql://localhost:3306/smartaccount?useSSL=false&serverTimezone=UTC&characterEncoding=utf8
jdbc.username=JYW
jdbc.password=Mysql@123

# 连接池配置
pool.maximumPoolSize=20
pool.minimumIdle=5
pool.connectionTimeout=30000
pool.idleTimeout=600000
pool.maxLifetime=1800000
```

### 应用配置 (application.properties)

包含应用基本信息、服务器配置、安全配置、业务配置等。

### 日志配置 (log4j2.xml)

配置日志输出格式、文件滚动策略、日志级别等。

## 开发指南

### 代码规范

1. 使用UTF-8编码
2. 遵循Java命名规范
3. 添加必要的注释和文档
4. 使用Lombok简化代码
5. 统一异常处理

### 数据库操作规范

1. 使用PreparedStatement防止SQL注入
2. 确保资源正确关闭
3. 使用事务管理
4. 合理使用连接池

### API设计规范

1. 遵循RESTful设计原则
2. 统一响应格式
3. 合理使用HTTP状态码
4. 添加API文档

## 测试

### 单元测试
```bash
mvn test
```

### 集成测试
```bash
mvn verify
```

## 部署

### 开发环境
使用Tomcat Maven插件运行

### 测试环境
部署到测试服务器

### 生产环境
使用WAR包部署到生产Tomcat服务器

## 监控和维护

### 日志查看
- 应用日志：logs/smartaccount.log
- 错误日志：logs/smartaccount-error.log
- SQL日志：logs/smartaccount-sql.log

### 性能监控
- 使用HikariCP监控连接池状态
- 监控数据库连接和查询性能
- 监控API响应时间

## 常见问题

### 数据库连接失败
1. 检查数据库服务是否启动
2. 检查数据库连接配置
3. 检查防火墙设置

### 中文乱码
1. 确保数据库字符集为utf8mb4
2. 检查请求编码设置
3. 检查响应编码设置

### 权限问题
1. 检查用户角色配置
2. 检查过滤器配置
3. 检查URL映射规则

## 联系方式

- 项目负责人：江昀蔚
- 学号：8210231320
- 邮箱：[your-email@example.com]

## 更新日志

### v1.0.0 (2024-12-20)
- 初始版本发布
- 完成基础功能模块
- 集成HikariCP连接池
- 添加完整的日志配置
- 实现基础的权限控制