-- 中小企业财务管理软件数据库创建脚本
-- 适用于MySQL数据库
-- 数据库名称: smartaccount
-- 用户名: JYW  密码: Mysql@123

-- 创建数据库
CREATE DATABASE IF NOT EXISTS smartaccount CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE smartaccount;

-- 1. 员工表 (Employee)
CREATE TABLE employees (
    id VARCHAR(50) PRIMARY KEY COMMENT '员工编号',
    name VARCHAR(255) NOT NULL COMMENT '员工姓名',
    role VARCHAR(20) NOT NULL COMMENT '角色（关联Role枚举）',
    loginAccount VARCHAR(50) NOT NULL UNIQUE COMMENT '登录账号',
    loginPassword VARCHAR(255) NOT NULL COMMENT '登录密码',
    contactInfo VARCHAR(255) DEFAULT NULL COMMENT '联系方式',
    permission INT NOT NULL COMMENT '权限等级',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 创建枚举约束注释表
CREATE TABLE role_permissions (
    permission_id INT PRIMARY KEY,
    role_name VARCHAR(20) NOT NULL UNIQUE,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 插入基础角色权限
INSERT INTO role_permissions (permission_id, role_name, description) VALUES
(1, 'ACCOUNTANT', '会计人员'),
(2, 'PURCHASER', '采购人员'),
(3, 'BOSS', '老板'),
(4, 'OTHER', '其他');

-- 2. 账户表 (Account)
CREATE TABLE accounts (
    id VARCHAR(20) PRIMARY KEY COMMENT '科目编号',
    name VARCHAR(255) NOT NULL COMMENT '科目名称',
    type VARCHAR(20) NOT NULL COMMENT '科目类型',
    parentId VARCHAR(20) DEFAULT NULL COMMENT '父级科目编号',
    balance FLOAT DEFAULT 0 COMMENT '科目余额',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    -- 自关联父级科目（parentId关联自身id）
    FOREIGN KEY (parentId) REFERENCES accounts(id)
);

-- 3. 税务表 (Tax)
CREATE TABLE taxes (
    id VARCHAR(20) PRIMARY KEY COMMENT '税种编号',
    name VARCHAR(50) NOT NULL COMMENT '税种名称',
    taxRate FLOAT NOT NULL COMMENT '税率',
    date DATETIME NOT NULL COMMENT '生效日期',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 4. 税务明细表 (TaxLine)
CREATE TABLE tax_lines (
    id VARCHAR(20) PRIMARY KEY COMMENT '税种明细编号',
    taxId VARCHAR(20) NOT NULL COMMENT '税种编号',
    name VARCHAR(50) NOT NULL COMMENT '税种明细名称',
    taxRate FLOAT NOT NULL COMMENT '税率',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (taxId) REFERENCES taxes(id) ON DELETE CASCADE
);

-- 5. 供应商表 (Supplier)
CREATE TABLE suppliers (
    id VARCHAR(50) PRIMARY KEY COMMENT '供应商编号',
    name VARCHAR(255) NOT NULL COMMENT '供应商名称',
    contactInfo VARCHAR(255) NOT NULL COMMENT '联系方式',
    address VARCHAR(255) NOT NULL COMMENT '地址',
    description VARCHAR(255) DEFAULT NULL COMMENT '描述',
    bankAccount VARCHAR(255) DEFAULT NULL COMMENT '银行账户',
    contactPerson VARCHAR(255) DEFAULT NULL COMMENT '联系人',
    email VARCHAR(255) DEFAULT NULL COMMENT '邮箱',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 6. 客户表 (Customer)
CREATE TABLE customers (
    id VARCHAR(50) PRIMARY KEY COMMENT '客户编号',
    name VARCHAR(255) NOT NULL COMMENT '客户名称',
    contactInfo VARCHAR(255) NOT NULL COMMENT '联系方式',
    address VARCHAR(255) NOT NULL COMMENT '地址',
    description VARCHAR(255) DEFAULT NULL COMMENT '客户描述',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 7. 账本表 (Book) - 必须在Transaction表之前创建
CREATE TABLE books (
    id VARCHAR(50) PRIMARY KEY COMMENT '账簿编号',
    name VARCHAR(255) NOT NULL COMMENT '账簿名称',
    date DATETIME NOT NULL COMMENT '创建日期',
    rootAccountId VARCHAR(20) NOT NULL COMMENT '根科目编号',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    -- 关联Account表的id（图中rootAccountId关联Account.id）
    FOREIGN KEY (rootAccountId) REFERENCES accounts(id)
);

-- 8. 交易表 (Transaction)
CREATE TABLE transactions (
    id VARCHAR(50) PRIMARY KEY COMMENT '交易编号',
    description VARCHAR(255) NOT NULL COMMENT '交易描述',
    date DATETIME NOT NULL COMMENT '交易日期',
    paymentDate DATETIME DEFAULT NULL COMMENT '付款日期',
    status VARCHAR(20) NOT NULL COMMENT '状态（paid/unpaid）',
    bookId VARCHAR(50) NOT NULL COMMENT '所属账簿编号',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    -- 关联books表的id（图中bookId关联book.id）
    FOREIGN KEY (bookId) REFERENCES books(id)
);

-- 9. 交易分录表 (Split)
CREATE TABLE splits (
    id VARCHAR(50) PRIMARY KEY COMMENT '拆分编号',
    transactionId VARCHAR(50) NOT NULL COMMENT '交易编号',
    accountId VARCHAR(20) NOT NULL COMMENT '科目编号',
    quantity INT DEFAULT 1 COMMENT '数量',
    price FLOAT NOT NULL COMMENT '单价',
    tax FLOAT DEFAULT 0 COMMENT '税额',
    amount FLOAT NOT NULL COMMENT '金额（数量×单价+税额）',
    direction VARCHAR(10) NOT NULL COMMENT '借贷方向（debit/credit）',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    -- 关联交易表和科目表
    FOREIGN KEY (transactionId) REFERENCES transactions(id) ON DELETE CASCADE,
    FOREIGN KEY (accountId) REFERENCES accounts(id)
);

-- 10. 账单表 (Bill)
CREATE TABLE bills (
    id VARCHAR(50) PRIMARY KEY COMMENT '账单编号',
    supplierId VARCHAR(50) NOT NULL COMMENT '供应商编号',
    issueDate DATETIME NOT NULL COMMENT '账单日期',
    paymentDate DATETIME DEFAULT NULL COMMENT '付款日期',
    status VARCHAR(20) NOT NULL COMMENT '状态（paid/unpaid）',
    transactionId VARCHAR(50) NOT NULL COMMENT '关联交易编号',
    description VARCHAR(255) DEFAULT NULL COMMENT '账单描述',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    -- 关联供应商表和交易表
    FOREIGN KEY (supplierId) REFERENCES suppliers(id),
    FOREIGN KEY (transactionId) REFERENCES transactions(id)
);

-- 11. 发票表 (Invoice)
CREATE TABLE invoices (
    id VARCHAR(50) PRIMARY KEY COMMENT '发票编号',
    customerId VARCHAR(50) NOT NULL COMMENT '客户编号',
    issueDate DATETIME NOT NULL COMMENT '开票日期',
    paymentDate DATETIME DEFAULT NULL COMMENT '付款日期',
    status VARCHAR(20) NOT NULL COMMENT '状态（paid/unpaid）',
    transactionId VARCHAR(50) NOT NULL COMMENT '关联交易编号',
    description VARCHAR(255) DEFAULT NULL COMMENT '发票描述',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    -- 关联客户表和交易表
    FOREIGN KEY (customerId) REFERENCES customers(id),
    FOREIGN KEY (transactionId) REFERENCES transactions(id)
);

-- 创建索引以提高查询性能
CREATE INDEX idx_employees_login ON employees(loginAccount);
CREATE INDEX idx_employees_permission ON employees(permission);
CREATE INDEX idx_accounts_type ON accounts(type);
CREATE INDEX idx_transactions_date ON transactions(date);
CREATE INDEX idx_transactions_status ON transactions(status);
CREATE INDEX idx_transactions_bookId ON transactions(bookId);
CREATE INDEX idx_splits_transactionId ON splits(transactionId);
CREATE INDEX idx_splits_accountId ON splits(accountId);
CREATE INDEX idx_bills_supplierId ON bills(supplierId);
CREATE INDEX idx_bills_status ON bills(status);
CREATE INDEX idx_bills_issueDate ON bills(issueDate);
CREATE INDEX idx_invoices_customerId ON invoices(customerId);
CREATE INDEX idx_invoices_status ON invoices(status);
CREATE INDEX idx_invoices_issueDate ON invoices(issueDate);
CREATE INDEX idx_tax_lines_taxId ON tax_lines(taxId);

-- 创建视图：账户余额视图
CREATE VIEW account_balance_view AS
SELECT
    a.id,
    a.name,
    a.type,
    a.balance,
    COALESCE(SUM(s.amount), 0) AS split_total,
    a.balance + COALESCE(SUM(s.amount), 0) AS current_balance
FROM accounts a
LEFT JOIN splits s ON a.id = s.accountId
LEFT JOIN transactions t ON s.transactionId = t.id AND t.status = 'paid'
GROUP BY a.id, a.name, a.type, a.balance;

-- 创建视图：交易明细视图
CREATE VIEW transaction_detail_view AS
SELECT
    t.id AS transaction_id,
    t.description AS transaction_description,
    t.date AS transaction_date,
    t.paymentDate,
    t.status,
    s.id AS split_id,
    s.quantity,
    s.price,
    s.amount,
    s.tax,
    s.direction,
    a.name AS account_name,
    a.type AS account_type,
    tax.name AS tax_name
FROM transactions t
LEFT JOIN splits s ON t.id = s.transactionId
LEFT JOIN accounts a ON s.accountId = a.id
LEFT JOIN taxes tax ON s.tax = tax.id;

-- 创建存储过程：自动更新账户余额
DELIMITER //
CREATE PROCEDURE update_account_balance(IN p_account_id VARCHAR(20))
BEGIN
    DECLARE total_amount FLOAT DEFAULT 0;

    -- 计算该账户的所有分录总额
    SELECT COALESCE(SUM(amount), 0) INTO total_amount
    FROM splits s
    JOIN transactions t ON s.transactionId = t.id
    WHERE s.accountId = p_account_id AND t.status = 'paid';

    -- 更新账户余额
    UPDATE accounts
    SET balance = total_amount,
        updated_at = CURRENT_TIMESTAMP
    WHERE id = p_account_id;
END//
DELIMITER ;

-- 创建触发器：插入分录后更新账户余额
DELIMITER //
CREATE TRIGGER after_split_insert
AFTER INSERT ON splits
FOR EACH ROW
BEGIN
    DECLARE is_paid BOOLEAN;

    -- 检查交易状态
    SELECT CASE WHEN status = 'paid' THEN TRUE ELSE FALSE END INTO is_paid
    FROM transactions
    WHERE id = NEW.transactionId;

    IF is_paid = TRUE THEN
        -- 调用存储过程更新余额
        CALL update_account_balance(NEW.accountId);
    END IF;
END//
DELIMITER ;

-- 创建触发器：更新分录后调整账户余额
DELIMITER //
CREATE TRIGGER after_split_update
AFTER UPDATE ON splits
FOR EACH ROW
BEGIN
    DECLARE is_paid BOOLEAN;
    DECLARE was_paid BOOLEAN;

    -- 检查交易当前状态
    SELECT CASE WHEN status = 'paid' THEN TRUE ELSE FALSE END INTO is_paid
    FROM transactions
    WHERE id = NEW.transactionId;

    -- 检查原交易状态
    SELECT CASE WHEN status = 'paid' THEN TRUE ELSE FALSE END INTO was_paid
    FROM transactions
    WHERE id = OLD.transactionId;

    -- 更新相关账户余额
    IF is_paid = TRUE THEN
        CALL update_account_balance(NEW.accountId);
    END IF;

    IF was_paid = TRUE AND NEW.accountId != OLD.accountId THEN
        CALL update_account_balance(OLD.accountId);
    END IF;
END//
DELIMITER ;

-- 创建触发器：删除分录后调整账户余额
DELIMITER //
CREATE TRIGGER after_split_delete
AFTER DELETE ON splits
FOR EACH ROW
BEGIN
    DECLARE is_paid BOOLEAN;

    -- 检查交易状态
    SELECT CASE WHEN status = 'paid' THEN TRUE ELSE FALSE END INTO is_paid
    FROM transactions
    WHERE id = OLD.transactionId;

    IF is_paid = TRUE THEN
        -- 调用存储过程更新余额
        CALL update_account_balance(OLD.accountId);
    END IF;
END//
DELIMITER ;

-- 创建触发器：交易状态变更后更新余额
DELIMITER //
CREATE TRIGGER after_transaction_update
AFTER UPDATE ON transactions
FOR EACH ROW
BEGIN
    DECLARE account_id VARCHAR(20);

    -- 如果状态从未支付变为已支付
    IF OLD.status != 'paid' AND NEW.status = 'paid' THEN
        -- 更新所有相关分录的账户余额
        SELECT DISTINCT accountId INTO account_id
        FROM splits
        WHERE transactionId = NEW.id;
        IF account_id IS NOT NULL THEN
            CALL update_account_balance(account_id);
        END IF;
    END IF;
END//
DELIMITER ;

-- 插入基础数据
-- 默认根账户
INSERT INTO accounts (id, name, type, parentId, balance) VALUES
('root001', '根账户', 'ROOT', NULL, 0.00);

-- 默认账本
INSERT INTO books (id, name, date, rootAccountId) VALUES
('book001', '主账本', NOW(), 'root001');

-- 默认账户类型
INSERT INTO accounts (id, name, type, parentId, balance) VALUES
('cash001', '现金', 'ASSET', 'root001', 0.00),
('bank001', '银行存款', 'ASSET', 'root001', 0.00),
('receivable001', '应收账款', 'ASSET', 'root001', 0.00),
('payable001', '应付账款', 'LIABILITY', 'root001', 0.00),
('equity001', '所有者权益', 'EQUITY', 'root001', 0.00),
('income001', '营业收入', 'INCOME', 'root001', 0.00),
('expense001', '营业费用', 'EXPENSE', 'root001', 0.00);

-- 默认管理员员工
INSERT INTO employees (id, name, loginAccount, loginPassword, role, permission) VALUES
('admin001', '系统管理员', 'admin', '$2y$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'BOSS', 3);

-- 默认税率
INSERT INTO taxes (id, name, taxRate, date) VALUES
('tax001', '增值税', 13.00, NOW());

INSERT INTO tax_lines (id, taxId, name, taxRate) VALUES
('taxline001', 'tax001', '标准税率', 13.00),
('taxline002', 'tax001', '低税率', 6.00);

COMMIT;

-- 使用说明
/*
1. 数据库连接信息：
   - 数据库名: smartaccount
   - 用户名: root
   - 密码: root

2. 表关系说明：
   - Employee -> Role枚举 (通过permission字段关联role_permissions表)
   - Transaction 包含多个 Split (一对多关系)
   - Split 关联 Account 和 Tax (多对一关系)
   - Tax 包含多个 TaxLine (一对多关系)
   - Bill 关联 Supplier 和 Transaction
   - Invoice 关联 Customer 和 Transaction
   - Book 关联 Account

3. 主要业务流程：
   - 创建Book记录
   - 创建Transaction记录并关联Book
   - 为Transaction创建多个Split分录
   - Split关联具体Account并记录金额
   - 可选择关联Tax进行税务处理
   - Bill和Invoice分别关联Transaction实现采购和销售管理

4. 权限说明：
   - 1-ACCOUNTANT: 会计人员，可处理所有账务
   - 2-PURCHASER: 采购人员，可处理采购相关业务
   - 3-BOSS: 老板，拥有所有权限
   - 4-OTHER: 其他用户，只读权限

5. 修正的主要问题：
   - 修复了TaxLine表的重复定义
   - 修正了supplierId字段类型不匹配（从INT改为VARCHAR）
   - 调整了外键依赖顺序（Books表在Transaction表之前创建）
   - 更新了所有索引和视图以匹配实际字段名
   - 修正了触发器和存储过程以使用正确的字段名
   - 添加了基础数据以确保外键约束正常工作
*/