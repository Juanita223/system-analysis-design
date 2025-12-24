-- 方案1: 为 JYW 用户设置密码（如果用户存在）
ALTER USER 'JYW'@'localhost' IDENTIFIED BY '123456';

-- 方案2: 创建新用户（如果用户不存在）
CREATE USER IF NOT EXISTS 'JYW'@'localhost' IDENTIFIED BY '123456';

-- 授予 smartaccount 数据库的所有权限
GRANT ALL PRIVILEGES ON smartaccount.* TO 'JYW'@'localhost';

-- 刷新权限
FLUSH PRIVILEGES;

-- 验证用户
SELECT user, host FROM mysql.user WHERE user = 'JYW';
