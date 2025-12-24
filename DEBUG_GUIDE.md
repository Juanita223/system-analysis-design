# SmartAccount 财务管理系统调试指南

## 目录
1. [本地调试环境搭建](#本地调试环境搭建)
2. [IDEA调试配置](#idea调试配置)
3. [断点调试技巧](#断点调试技巧)
4. [日志调试](#日志调试)
5. [数据库调试](#数据库调试)
6. [常见问题排查](#常见问题排查)
7. [性能调试](#性能调试)
8. [远程调试](#远程调试)

## 本地调试环境搭建

### 1. 环境要求
- **JDK**: 1.8 或以上版本
- **IDE**: IntelliJ IDEA 2021.3 或以上版本
- **数据库**: MySQL 5.7 或以上版本
- **服务器**: Tomcat 9.0 或以上版本

### 2. 项目配置

#### 2.1 导入项目
1. 打开IDEA
2. `File → Open` → 选择项目根目录
3. 等待Maven依赖下载完成

#### 2.2 配置JDK
1. `File → Project Structure → Project Settings → Project`
2. 设置Project SDK为1.8或以上版本
3. 设置Project language level为对应版本

#### 2.3 配置Maven
1. `File → Settings → Build, Execution, Deployment → Build Tools → Maven`
2. 确认Maven home directory设置正确
3. 检查User settings file和Local repository路径

### 3. 数据库配置

#### 3.1 创建数据库
```sql
-- 创建数据库
CREATE DATABASE smartaccount CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 创建用户（可选）
CREATE USER 'smartaccount'@'localhost' IDENTIFIED BY 'SmartAccount@2024';
GRANT ALL PRIVILEGES ON smartaccount.* TO 'smartaccount'@'localhost';
FLUSH PRIVILEGES;
```

#### 3.2 配置数据库连接
编辑 `src/main/resource/jdbc.properties`：
```properties
jdbc.driver=com.mysql.cj.jdbc.Driver
jdbc.url=jdbc:mysql://localhost:3306/smartaccount?useSSL=false&serverTimezone=UTC&characterEncoding=utf8&allowPublicKeyRetrieval=true
jdbc.username=root
jdbc.password=your_password
```

#### 3.3 导入测试数据
```sql
-- 基础账户数据
INSERT INTO accounts (id, name, type, parent_id, balance) VALUES
('1001', '现金', 'ASSET', NULL, 10000.00),
('1002', '银行存款', 'ASSET', NULL, 50000.00),
('2001', '应付账款', 'LIABILITY', NULL, -15000.00),
('3001', '实收资本', 'EQUITY', NULL, -45000.00);
```

## IDEA调试配置

### 1. 配置Tomcat服务器
1. `Run → Edit Configurations`
2. 点击 `+` → `Tomcat Server → Local`
3. 配置如下参数：
   ```
   Name: SmartAccount Tomcat Debug
   Application server: 选择已配置的Tomcat
   JRE: Project JDK (1.8)
   VM options: -Xms512m -Xmx1024m -Dfile.encoding=UTF-8
   ```

### 2. 配置部署
1. 切换到 `Deployment` 标签
2. 点击 `+` → `Artifact`
3. 选择 `smartaccount:war exploded`
4. 设置 `Application context` 为 `/smartaccount`

### 3. 配置调试参数
切换到 `Server` 标签，设置：
- `Port`: 8080
- `HTTP port`: 8080
- `JMX port`: 1099
- `Debug mode`: 选择 "Smart" 模式
- 勾选 `Startup/Connection`

### 4. JVM调试参数
在 `VM options` 中添加：
```bash
-Xdebug
-Xrunjdwp:transport=dt_socket,server=y,suspend=n,address=5005
-Dfile.encoding=UTF-8
-Duser.timezone=Asia/Shanghai
```

## 断点调试技巧

### 1. 设置断点
#### 1.1 行断点
- 在代码行号左侧点击设置断点
- 红色圆点表示断点已设置
- 断点命中���程序会暂停执行

#### 1.2 条件断点
- 右键点击断点 → `Edit Breakpoint`
- 设置条件表达式：`accountId != null && accountId.startsWith("100")`
- 条件为true时才会触发断点

#### 1.3 方法断点
- 在方法声明行设置断点
- 可以监控方法进入和退出
- 适用于跟踪特定方法的调用

#### 1.4 异常断点
- `Run → View Breakpoints` → `+` → `Java Exception Breakpoints`
- 选择要捕获的异常类型
- 异常抛出时自动暂停

### 2. 调试窗口使用

#### 2.1 Variables窗口
- 查看当前作用域内的变量值
- 支持修改变量值进行测试
- 可查看对象的详细属性

#### 2.2 Watches窗口
- 添加需要监控的表达式
- `+` → 输入表达式
- 实时查看表达式值的变化

#### 2.3 Console窗口
- 查看程序输出
- 可以执行表达式（Alt+F8）
- 支持Java代码执行

### 3. 调试快捷键
| 快捷键 | 功能 |
|--------|------|
| F8 | Step Over（步过） |
| F7 | Step Into（步入） |
| Shift+F8 | Step Out（步出） |
| F9 | Resume Program（继续执行） |
| Alt+F9 | Run to Cursor（运行到光标） |
| Ctrl+F8 | Toggle Breakpoint（切换断点） |

### 4. 高级调试技巧

#### 4.1 表达式求值
- 在断点处按 `Alt+F8`
- 可以执行任意Java代码
- 临时修改变量值进行测试

#### 4.2 对象引用查看
- 在Variables窗口右键对象
- `Jump to Source` 跳转到定义
- `Evaluate Expression` 查看对象详情

#### 4.3 线程调试
- 调试窗口底部显示线程列表
- 可以切换不同线程查看状态
- 支持多线程并发调试

## 日志调试

### 1. 日志配置
项目使用Log4j2作为日志框架，配置文件 `src/main/resources/log4j2.xml`：

```xml
<?xml version="1.0" encoding="UTF-8"?>
<Configuration status="WARN">
    <Appenders>
        <!-- 控制台输出 -->
        <Console name="Console" target="SYSTEM_OUT">
            <PatternLayout pattern="%d{HH:mm:ss.SSS} [%t] %-5level %logger{36} - %msg%n"/>
        </Console>

        <!-- 文件输出 -->
        <File name="FileAppender" fileName="logs/smartaccount.log">
            <PatternLayout pattern="%d{yyyy-MM-dd HH:mm:ss.SSS} [%t] %-5level %logger{36} - %msg%n"/>
        </File>
    </Appenders>

    <Loggers>
        <!-- SQL日志 -->
        <Logger name="com.smartaccount.dao" level="DEBUG" additivity="false">
            <AppenderRef ref="Console"/>
            <AppenderRef ref="FileAppender"/>
        </Logger>

        <!-- 根日志 -->
        <Root level="INFO">
            <AppenderRef ref="Console"/>
            <AppenderRef ref="FileAppender"/>
        </Root>
    </Loggers>
</Configuration>
```

### 2. 日志级别使用
- **ERROR**: 错误信息，影响系统正常运行
- **WARN**: 警告信息，潜在问题
- **INFO**: 重要信息，系统状态变化
- **DEBUG**: 调试信息，详细的执行过程
- **TRACE**: 最详细的调试信息

### 3. 日志最佳实践

#### 3.1 日志内容
```java
// 好的日志示例
logger.info("Creating new account: id={}, name={}, type={}",
           account.getId(), account.getName(), account.getType());

logger.error("Failed to create account: id={}, error={}",
             account.getId(), exception.getMessage(), exception);

// 避免的日志示例
logger.info("Creating account: " + account.toString()); // 字符串拼接效率低
```

#### 3.2 性能考虑
```java
// 使用参数化日志，避免不必要的字符串拼接
if (logger.isDebugEnabled()) {
    logger.debug("Account details: {}", expensiveToStringMethod(account));
}
```

## 数据库调试

### 1. SQL日志配置
在 `log4j2.xml` 中添加SQL日志：

```xml
<Logger name="java.sql.Connection" level="DEBUG"/>
<Logger name="java.sql.Statement" level="DEBUG"/>
<Logger name="java.sql.PreparedStatement" level="DEBUG"/>
```

### 2. 数据库连接调试

#### 2.1 连接测试
```java
// 在DatabaseUtil中添加连接测试方法
public static void testConnection() {
    try (Connection conn = getConnection()) {
        logger.info("Database connection test successful");

        // 测试查询
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT VERSION()")) {
            if (rs.next()) {
                logger.info("MySQL version: {}", rs.getString(1));
            }
        }
    } catch (SQLException e) {
        logger.error("Database connection test failed", e);
    }
}
```

#### 2.2 连接池监控
```java
// 添加连接池状态监控
public static void printPoolStatus() {
    logger.info("Active connections: {}", dataSource.getNumActive());
    logger.info("Idle connections: {}", dataSource.getNumIdle());
    logger.info("Total connections: {}", dataSource.getNumActive() + dataSource.getNumIdle());
}
```

### 3. SQL执行跟踪

#### 3.1 慢查询日志
在MySQL配置中启用：
```sql
-- 查看慢查询配置
SHOW VARIABLES LIKE 'slow_query%';

-- 设置慢查询阈值（秒）
SET GLOBAL long_query_time = 2;

-- 启用慢查询日志
SET GLOBAL slow_query_log = 'ON';
```

#### 3.2 执行计划分析
```sql
-- 分析SQL执行计划
EXPLAIN SELECT * FROM accounts WHERE type = 'ASSET';

-- 查看详细执行计划
EXPLAIN FORMAT=JSON SELECT * FROM accounts WHERE type = 'ASSET';
```

## 常见问题排查

### 1. 数据库连接失败

#### 1.1 症状表现
```
java.sql.SQLException: Access denied for user 'user'@'localhost'
java.sql.SQLException: Communications link failure
java.sql.SQLException: No suitable driver found
```

#### 1.2 排查步骤
1. 检查数据库服务是否启动
   ```bash
   # Windows
   net start mysql

   # Linux/Mac
   brew services start mysql
   # 或
   sudo systemctl start mysql
   ```

2. 检查连接参数
   ```properties
   # jdbc.properties
   jdbc.driver=com.mysql.cj.jdbc.Driver
   jdbc.url=jdbc:mysql://localhost:3306/smartaccount?useSSL=false&serverTimezone=UTC
   jdbc.username=root
   jdbc.password=your_password
   ```

3. 测试数据库连接
   ```java
   // 添加连接测试
   Connection conn = null;
   try {
       conn = DriverManager.getConnection(url, username, password);
       System.out.println("Connection successful!");
   } catch (SQLException e) {
       e.printStackTrace();
   } finally {
       if (conn != null) conn.close();
   }
   ```

4. 检查防火墙和端口
   ```bash
   # 检查MySQL端口
   netstat -tlnp | grep 3306

   # 测试端口连通性
   telnet localhost 3306
   ```

#### 1.3 解决方案
- 确认MySQL服务运行状态
- 验证用户名和密码正确性
- 检查数据库权限设置
- 确认网络连接畅通

### 2. 借贷不平衡报错

#### 2.1 症状表现
```
ServiceException: 交易分录不平衡
ServiceException: 借贷金额不相等
```

#### 2.2 排查步骤
1. 检查分录金额计算
   ```java
   // 添加调试日志
   float totalDebit = 0.0f;
   float totalCredit = 0.0f;

   for (Split split : splits) {
       if (split.getAmount() > 0) {
           totalDebit += split.getAmount();
       } else {
           totalCredit += Math.abs(split.getAmount());
       }
   }

   logger.debug("Total debit: {}, Total credit: {}", totalDebit, totalCredit);
   ```

2. 浮点数精度问题
   ```java
   // 使用BigDecimal处理金额
   BigDecimal totalDebit = BigDecimal.ZERO;
   BigDecimal totalCredit = BigDecimal.ZERO;

   // 比较时考虑精度误差
   if (totalDebit.compareTo(totalCredit) != 0) {
       throw new ServiceException("交易分录不平衡");
   }
   ```

#### 2.3 解决方案
- 使用BigDecimal处理财务计算
- 添加精度容差判断
- 完善输入验证

### 3. Servlet 404错误

#### 3.1 症状表现
```
HTTP Status 404 – Not Found
The requested resource is not available
```

#### 3.2 排查步骤
1. 检查web.xml配置
   ```xml
   <!-- 确认Servlet映射正确 -->
   <servlet>
       <servlet-name>AccountServlet</servlet-name>
       <servlet-class>com.smartaccount.servlet.AccountServlet</servlet-class>
   </servlet>
   <servlet-mapping>
       <servlet-name>AccountServlet</servlet-name>
       <url-pattern>/account/*</url-pattern>
   </servlet-mapping>
   ```

2. 检查部署配置
   - 确认WAR文件部署正确
   - 检查Context路径设置
   - 验证Tomcat配置

3. 检查URL格式
   ```bash
   # 正确的URL格式
   http://localhost:8080/smartaccount/account/1001

   # 检查路径参数
   http://localhost:8080/smartaccount/account/hierarchy
   ```

#### 3.3 解决方案
- 修正web.xml映射配置
- 确认Context路径设置正确
- 验证URL格式

### 4. 中文乱码问题

#### 4.1 症状表现
- 数据库中中文显示为问号
- 响应JSON中中文乱码
- 控制台输出中文乱码

#### 4.2 排查步骤
1. 检查数据库字符集
   ```sql
   -- 查看数据库字符集
   SHOW VARIABLES LIKE 'character_set%';

   -- 设置字符集
   ALTER DATABASE smartaccount CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```

2. 检查连接URL
   ```properties
   jdbc.url=jdbc:mysql://localhost:3306/smartaccount?useSSL=false&serverTimezone=UTC&characterEncoding=utf8&useUnicode=true
   ```

3. 检查过滤器配置
   ```xml
   <!-- web.xml中的字符编码过滤器 -->
   <filter>
       <filter-name>CharacterEncodingFilter</filter-name>
       <filter-class>org.apache.catalina.filters.SetCharacterEncodingFilter</filter-class>
       <init-param>
           <param-name>encoding</param-name>
           <param-value>UTF-8</param-value>
       </init-param>
   </filter>
   ```

#### 4.3 解决方案
- 统一使用UTF-8编码
- 配置字符编码过滤器
- 设置JVM默认编码

## 性能调试

### 1. 内存分析

#### 1.1 JVM内存配置
```bash
# 在Tomcat catalina.sh中添加
CATALINA_OPTS="$CATALINA_OPTS -Xms512m -Xmx1024m -XX:PermSize=256m -XX:MaxPermSize=512m"
```

#### 1.2 内存泄漏检测
```java
// 添加内存监控
Runtime runtime = Runtime.getRuntime();
long totalMemory = runtime.totalMemory();
long freeMemory = runtime.freeMemory();
long usedMemory = totalMemory - freeMemory;

logger.info("Memory usage: {} MB used / {} MB total",
           usedMemory / 1024 / 1024, totalMemory / 1024 / 1024);
```

#### 1.3 堆转储分析
```bash
# 生成堆转储文件
jmap -dump:format=b,file=heap.hprof <pid>

# 使用MAT分析堆转储
# 或使用JDK自带的jhat
jhat heap.hprof
```

### 2. SQL性能优化

#### 2.1 索引优化
```sql
-- 查看表索引
SHOW INDEX FROM accounts;

-- 添加索引
CREATE INDEX idx_account_type ON accounts(type);
CREATE INDEX idx_account_parent ON accounts(parent_id);
```

#### 2.2 查询优化
```sql
-- 避免SELECT *
SELECT id, name, type FROM accounts WHERE type = 'ASSET';

-- 使用LIMIT分页
SELECT * FROM accounts ORDER BY created_at DESC LIMIT 10 OFFSET 0;
```

### 3. 缓存性能调优

#### 3.1 缓存命中率监控
```java
// 在CacheUtils中添加统计
private static final AtomicLong hitCount = new AtomicLong(0);
private static final AtomicLong missCount = new AtomicLong(0);

public static <T> T get(String key) {
    CacheEntry entry = cacheMap.get(key);
    if (entry != null && !entry.isExpired()) {
        hitCount.incrementAndGet();
        return (T) entry.getValue();
    }
    missCount.incrementAndGet();
    return null;
}

public static double getHitRate() {
    long hits = hitCount.get();
    long misses = missCount.get();
    return hits + misses == 0 ? 0.0 : (double) hits / (hits + misses);
}
```

#### 3.2 缓存大小监控
```java
// 定期输出缓存统计
ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
scheduler.scheduleAtFixedRate(() -> {
    logger.info("Cache stats: size={}, hitRate={:.2f}%",
               CacheUtils.size(), CacheUtils.getHitRate() * 100);
}, 0, 5, TimeUnit.MINUTES);
```

## 远程调试

### 1. 服务器配置

#### 1.1 Tomcat远程调试配置
在 `catalina.sh` 中添加：
```bash
CATALINA_OPTS="$CATALINA_OPTS -Xdebug -Xrunjdwp:transport=dt_socket,server=y,suspend=n,address=5005"
```

#### 1.2 防火墙配置
```bash
# 开放调试端口
sudo ufw allow 5005

# 或使用iptables
sudo iptables -A INPUT -p tcp --dport 5005 -j ACCEPT
```

### 2. IDEA远程调试配置

#### 2.1 创建远程调试配置
1. `Run → Edit Configurations`
2. 点击 `+` → `Remote JVM Debug`
3. 配置参数：
   ```
   Name: SmartAccount Remote Debug
   Host: server-ip-address
   Port: 5005
   ```

#### 2.2 连接远程调试
1. 确保服务器已启动并监听调试端口
2. 在IDEA中点击Debug按钮连接
3. 设置断点进行远程调试

### 3. 远程调试注意事项

#### 3.1 性能影响
- 远程调试会影响应用性能
- 仅在开发测试环境使用
- 生产环境谨慎开启

#### 3.2 网络安全
- 调试端口仅对内网开放
- 使用VPN进行安全连接
- 调试完成后及时关闭

## 调试工具推荐

### 1. 开发工具
- **IDEA**: 强大的Java IDE，内置调试器
- **VisualVM**: JVM性能监控和分析工具
- **JProfiler**: 专业的Java性能分析工具

### 2. 数据库工具
- **Navicat**: 数据库管理和调试
- **DBeaver**: 开源数据库工具
- **MySQL Workbench**: 官方MySQL工具

### 3. 网络调试
- **Postman**: API测试和调试
- **Wireshark**: 网络协议分析
- **Charles**: HTTP代理调试

### 4. 日志分析
- **ELK Stack**: Elasticsearch + Logstash + Kibana
- **Splunk**: 日志分析平台
- **Graylog**: 开源日志管理

## 最佳实践总结

### 1. 调试策略
- 先易后难，先功能后性能
- 充分利用日志输出关键信息
- 使用断点逐步跟踪执行流程
- 编写单元测试验证修复效果

### 2. 问题预防
- 编写完善的单元测试
- 使用静态代码分析工具
- 进行代码审查
- 定期性能测试

### 3. 文档维护
- 记录常见问题和解决方案
- 维护调试笔记和经验
- 分享调试技巧和工具

---

*本文档持续更新中，如有问题请联系开发团队*