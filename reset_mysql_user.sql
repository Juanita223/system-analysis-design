-- 方案1: 重置现有 JYW 用户的密码
ALTER USER 'JYW'@'localhost' IDENTIFIED WITH mysql_native_password BY '123456';

-- 如果上面失败，尝试创建新用户
DROP USER IF EXISTS 'JYW'@'localhost';
CREATE USER 'JYW'@'localhost' IDENTIFIED WITH mysql_native_password BY '123456';

-- 授予权限
GRANT ALL PRIVILEGES ON smartaccount.* TO 'JYW'@'localhost';

-- 刷新权限
FLUSH PRIVILEGES;

-- 验证用户
SELECT user, host, plugin, authentication_string FROM mysql.user WHERE user = 'JYW';
