# SmartAccount 财务管理系统部署指南

## 目录
1. [环境要求](#环境要求)
2. [数据库配置](#数据库配置)
3. [应用配置](#应用配置)
4. [Tomcat部署](#tomcat部署)
5. [IDEA部署配置](#idea部署配置)
6. [验证部署](#验证部署)
7. [常见问题](#常见问题)

## 环境要求

### 基础环境
- **JDK**: 1.8 或以上版本
- **Tomcat**: 9.0 或以上版本（推荐 Tomcat 10）
- **MySQL**: 5.7 或以上版本
- **Maven**: 3.6 或以上版本

### 开发环境（推荐）
- **IDE**: IntelliJ IDEA 2021.3 或以上版本
- **数据库工具**: Navicat、DBeaver 或 MySQL Workbench
- **API测试工具**: Postman、Apifox 或 curl

## 数据库配置

### 1. 创建数据库
```sql
-- 创建数据库
CREATE DATABASE smartaccount CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 创建用户（可选）
CREATE USER 'smartaccount'@'localhost' IDENTIFIED BY 'SmartAccount@2024';
GRANT ALL PRIVILEGES ON smartaccount.* TO 'smartaccount'@'localhost';
FLUSH PRIVILEGES;
```

### 2. 导入数据库结构
```bash
# 使用命令行导入
mysql -u root -p smartaccount < database/smartaccount_schema.sql

# 或使用数据库工具导入
# 将 smartaccount_schema.sql 文件内容复制到数据库工具中执行
```

### 3. 验证数据库
```sql
-- 验证表是否创建成功
USE smartaccount;
SHOW TABLES;

-- 验证表结构
DESCRIBE accounts;
DESCRIBE transactions;
DESCRIBE splits;
```

## 应用配置

### 1. 修改数据库配置
编辑 `src/main/resource/jdbc.properties` 文件：

```properties
# 数据库连接配置
jdbc.driver=com.mysql.cj.jdbc.Driver
jdbc.url=jdbc:mysql://localhost:3306/smartaccount?useSSL=false&serverTimezone=UTC&characterEncoding=utf8&allowPublicKeyRetrieval=true
jdbc.username=root
jdbc.password=your_password  # 修改为实际密码

# 连接池配置
pool.maximumPoolSize=20
pool.minimumIdle=5
pool.connectionTimeout=30000
pool.idleTimeout=600000
pool.maxLifetime=1800000
pool.maxWait=3000
```

### 2. 编译打包
```bash
# 清理并编译项目
mvn clean compile

# 打包为WAR文件
mvn clean package

# 打包后的文件位于 target/smartaccount-1.0.0.war
```

## Tomcat部署

### 1. 下载并安装Tomcat
```bash
# 下载Tomcat 10
wget https://downloads.apache.org/tomcat/tomcat-10/v10.1.15/bin/apache-tomcat-10.1.15.tar.gz

# 解压
tar -xzf apache-tomcat-10.1.15.tar.gz
sudo mv apache-tomcat-10.1.15 /opt/tomcat

# 设置权限
sudo chmod +x /opt/tomcat/bin/*.sh
```

### 2. 部署应用
```bash
# 复制WAR文件到Tomcat的webapps目录
cp target/smartaccount-1.0.0.war /opt/tomcat/webapps/

# 启动Tomcat
/opt/tomcat/bin/startup.sh

# 查看日志
tail -f /opt/tomcat/logs/catalina.out
```

### 3. 配置上下文路径
在 `conf/server.xml` 中添加Context配置：
```xml
<Host name="localhost" appBase="webapps" unpackWARs="true" autoDeploy="true">
    <Context path="/smartaccount" docBase="smartaccount-1.0.0.war" reloadable="true" />
</Host>
```

## IDEA部署配置

### 1. 配置Tomcat服务器
1. 打开 **File → Settings → Build, Execution, Deployment → Application Servers**
2. 点击 **+** → **Tomcat Server**
3. 配置Tomcat安装路径
4. 设置 **JRE** 为项目使用的JDK版本

### 2. 创建运行配置
1. 打开 **Run → Edit Configurations**
2. 点击 **+** → **Tomcat Server → Local**
3. 配置如下参数：
   - **Name**: SmartAccount Tomcat
   - **Application server**: 选择配置的Tomcat服务器
   - **Deployment tab**:
     - 点击 **+** → **Artifact**
     - 选择 `smartaccount:war exploded`
     - **Application context**: `/smartaccount`
   - **Server tab**:
     - **Port**: 8080
     - **HTTP port**: 8080
     - **JMX port**: 1099

### 3. 启动应用
1. 点击绿色运行按钮启动Tomcat
2. 应用将在 `http://localhost:8080/smartaccount` 访问

### 4. Debug配置
1. 复制运行配置为Debug配置
2. 在需要调试的代码行设置断点
3. 使用Debug模式启动应用

## 验证部署

### 1. 检查应用状态
```bash
# 检查Tomcat进程
ps aux | grep tomcat

# 检查端口占用
netstat -tlnp | grep 8080

# 检查应用日志
tail -f /opt/tomcat/logs/smartaccount.log
```

### 2. 测试基础接口
使用curl测试基础接口：

```bash
# 测试应用是否正常启动
curl -X GET http://localhost:8080/smartaccount/

# 测试获取账户列表
curl -X GET http://localhost:8080/smartaccount/account/

# 测试新增账户
curl -X POST http://localhost:8080/smartaccount/account/add \
  -H "Content-Type: application/json" \
  -d '{"id":"1001","name":"现金","type":"ASSET","parentId":null,"balance":0}'
```

## 常见问题

### 1. 数据库连接失败
**问题**: `java.sql.SQLException: Access denied for user`
**解决**:
- 检查数据库用户名和密码
- 确保数据库服务已启动
- 验证用户权限

### 2. 中文乱码
**问题**: 响应中的中文显示为乱码
**解决**:
- 确认web.xml中已配置字符编码过滤器
- 检查数据库连接URL是否包含`characterEncoding=utf8`
- 确认数据库表字符集为utf8mb4

### 3. 内存不足
**问题**: `java.lang.OutOfMemoryError`
**解决**:
- 在`catalina.sh`中增加JVM内存设置：
  ```bash
  CATALINA_OPTS="$CATALINA_OPTS -Xms512m -Xmx2048m -XX:PermSize=256m -XX:MaxPermSize=512m"
  ```

### 4. 端口占用
**问题**: `Address already in use: bind`
**解决**:
- 检查端口占用：`netstat -tlnp | grep 8080`
- 修改server.xml中的端口配置
- 或杀死占用端口的进程

### 5. 部署失败
**问题**: 部署时出现异常
**解决**:
- 检查WAR文件是否完整
- 查看Tomcat日志获取详细错误信息
- 确认依赖的jar包都在WEB-INF/lib目录中

## 生产环境建议

### 1. 安全配置
- 修改默认管理员密码
- 配置HTTPS访问
- 设置防火墙规则

### 2. 性能优化
- 配置连接池参数
- 启用Gzip压缩
- 配置静态资源缓存

### 3. 监控配置
- 配置日志轮转
- 设置应用监控
- 配置数据库监控

### 4. 备份策略
- 定期备份数据库
- 备份配置文件
- 制定恢复流程

## 联系支持

如果遇到部署问题，请联系：
- 技术支持邮箱：support@smartaccount.com
- 项目文档：https://docs.smartaccount.com
- 问题反馈：https://github.com/smartaccount/issues