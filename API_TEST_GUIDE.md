# SmartAccount API接口测试指南

## 目录
1. [基础信息](#基础信息)
2. [账户管理接口](#账户管理接口)
3. [交易管理接口](#交易管理接口)
4. [财务报表接口](#财务报表接口)
5. [测试工具](#测试工具)
6. [测试数据准备](#测试数据准备)
7. [常见错误码](#常见错误码)

## 基础信息

### 服务地址
- **本地开发**: `http://localhost:8080/smartaccount`
- **测试环境**: `http://test.smartaccount.com/smartaccount`
- **生产环境**: `http://api.smartaccount.com/smartaccount`

### 认证方式
目前系统采用基础认证，后续版本将支持JWT Token。

### 请求格式
- **Content-Type**: `application/json`
- **字符编码**: `UTF-8`

### 响应格式
```json
{
  "code": 200,
  "message": "success",
  "data": {},
  "timestamp": "2024-01-01T12:00:00Z"
}
```

## 账户管理接口

### 1. 新增账户
**接口地址**: `POST /account/add`

**请求示例**:
```json
{
  "id": "1001",
  "name": "现金",
  "type": "ASSET",
  "parentId": null,
  "balance": 10000.00
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "账户创建成功",
  "data": {
    "id": "1001",
    "name": "现金",
    "type": "ASSET",
    "parentId": null,
    "balance": 10000.00,
    "createdAt": "2024-01-01T12:00:00Z",
    "updatedAt": "2024-01-01T12:00:00Z"
  }
}
```

**cURL测试**:
```bash
curl -X POST http://localhost:8080/smartaccount/account/add \
  -H "Content-Type: application/json" \
  -d '{
    "id": "1001",
    "name": "现金",
    "type": "ASSET",
    "parentId": null,
    "balance": 10000.00
  }'
```

### 2. 查询账户列表
**接口地址**: `GET /account/`

**请求参数**:
- `type` (可选): 账户类型 (ASSET/LIABILITY/EQUITY)

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": "1001",
      "name": "现金",
      "type": "ASSET",
      "parentId": null,
      "balance": 10000.00,
      "createdAt": "2024-01-01T12:00:00Z",
      "updatedAt": "2024-01-01T12:00:00Z"
    }
  ]
}
```

**cURL测试**:
```bash
# 查询所有账户
curl -X GET http://localhost:8080/smartaccount/account/

# 按类型查询
curl -X GET "http://localhost:8080/smartaccount/account/?type=ASSET"
```

### 3. 查询单个账户
**接口地址**: `GET /account/{accountId}`

**cURL测试**:
```bash
curl -X GET http://localhost:8080/smartaccount/account/1001
```

### 4. 更新账户
**接口地址**: `PUT /account/{accountId}`

**请求示例**:
```json
{
  "name": "更新后的现金",
  "balance": 15000.00
}
```

**cURL测试**:
```bash
curl -X PUT http://localhost:8080/smartaccount/account/1001 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "更新后的现金",
    "balance": 15000.00
  }'
```

### 5. 删除账户
**接口地址**: `DELETE /account/{accountId}`

**cURL测试**:
```bash
curl -X DELETE http://localhost:8080/smartaccount/account/1001
```

### 6. 获取账户层次结构
**接口地址**: `GET /account/hierarchy`

**cURL测试**:
```bash
curl -X GET http://localhost:8080/smartaccount/account/hierarchy
```

## 交易管理接口

### 1. 创建交易
**接口地址**: `POST /transaction/add`

**请求示例**:
```json
{
  "transaction": {
    "id": "TXN001",
    "bookId": "BOOK001",
    "description": "采购办公用品",
    "currency": "CNY",
    "date": "2024-01-01T12:00:00Z"
  },
  "splits": [
    {
      "accountId": "6001",
      "amount": -1000.00,
      "memo": "办公用品费用"
    },
    {
      "accountId": "1001",
      "amount": 1000.00,
      "memo": "现金支付"
    }
  ]
}
```

**cURL测试**:
```bash
curl -X POST http://localhost:8080/smartaccount/transaction/add \
  -H "Content-Type: application/json" \
  -d '{
    "transaction": {
      "id": "TXN001",
      "bookId": "BOOK001",
      "description": "采购办公用品",
      "currency": "CNY"
    },
    "splits": [
      {
        "accountId": "6001",
        "amount": -1000.00,
        "memo": "办公用品费用"
      },
      {
        "accountId": "1001",
        "amount": 1000.00,
        "memo": "现金支付"
      }
    ]
  }'
```

### 2. 查询交易列表
**接口地址**: `GET /transaction/`

**请求参数**:
- `bookId` (可选): 账本ID
- `startDate` (可选): 开始日期 (格式: yyyy-MM-dd)
- `endDate` (可选): 结束日期 (格式: yyyy-MM-dd)

**cURL测试**:
```bash
# 查询所有交易
curl -X GET http://localhost:8080/smartaccount/transaction/

# 按账本查询
curl -X GET "http://localhost:8080/smartaccount/transaction/?bookId=BOOK001"

# 按日期范围查询
curl -X GET "http://localhost:8080/smartaccount/transaction/?startDate=2024-01-01&endDate=2024-01-31"
```

### 3. 查询交易详情
**接口地址**: `GET /transaction/{transactionId}`

**cURL测试**:
```bash
curl -X GET http://localhost:8080/smartaccount/transaction/TXN001
```

### 4. 更新交易
**接口地址**: `PUT /transaction/{transactionId}`

**cURL测试**:
```bash
curl -X PUT http://localhost:8080/smartaccount/transaction/TXN001 \
  -H "Content-Type: application/json" \
  -d '{
    "transaction": {
      "description": "更新后的采购办公用品"
    },
    "splits": [
      {
        "accountId": "6001",
        "amount": -1200.00,
        "memo": "办公用品费用（更新）"
      },
      {
        "accountId": "1001",
        "amount": 1200.00,
        "memo": "现金支付（更新）"
      }
    ]
  }'
```

### 5. 删除交易
**接口地址**: `DELETE /transaction/{transactionId}`

**cURL测试**:
```bash
curl -X DELETE http://localhost:8080/smartaccount/transaction/TXN001
```

## 财务报表接口

### 1. 资产负债表
**接口地址**: `GET /balanceSheet/generate`

**请求参数**:
- `bookId` (必需): 账本ID
- `date` (可选): 报表日期 (格式: yyyy-MM-dd，默认为当前日期)

**cURL测试**:
```bash
# 生成当前日期资产负债表
curl -X GET "http://localhost:8080/smartaccount/balanceSheet/generate?bookId=BOOK001"

# 生成指定日期资产负债表
curl -X GET "http://localhost:8080/smartaccount/balanceSheet/generate?bookId=BOOK001&date=2024-01-31"
```

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "reportDate": "2024-01-31",
    "assets": [
      {
        "accountId": "1001",
        "accountName": "现金",
        "balance": 10000.00
      },
      {
        "accountId": "1002",
        "accountName": "银行存款",
        "balance": 50000.00
      }
    ],
    "liabilities": [
      {
        "accountId": "2001",
        "accountName": "应付账款",
        "balance": 15000.00
      }
    ],
    "equities": [
      {
        "accountId": "3001",
        "accountName": "实收资本",
        "balance": 45000.00
      }
    ],
    "totalAssets": 60000.00,
    "totalLiabilities": 15000.00,
    "totalEquities": 45000.00
  }
}
```

### 2. 科目余额表
**接口地址**: `GET /balanceSheet/accountBalances`

**cURL测试**:
```bash
curl -X GET "http://localhost:8080/smartaccount/balanceSheet/accountBalances?bookId=BOOK001"
```

## 测试工具

### 1. Postman测试集合

导入以下Postman集合进行批量测试：

```json
{
  "info": {
    "name": "SmartAccount API Tests",
    "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
  },
  "item": [
    {
      "name": "Account Management",
      "item": [
        {
          "name": "Create Account",
          "request": {
            "method": "POST",
            "header": [
              {
                "key": "Content-Type",
                "value": "application/json"
              }
            ],
            "body": {
              "mode": "raw",
              "raw": "{\n  \"id\": \"1001\",\n  \"name\": \"现金\",\n  \"type\": \"ASSET\",\n  \"parentId\": null,\n  \"balance\": 10000.00\n}"
            },
            "url": {
              "raw": "{{baseUrl}}/account/add",
              "host": ["{{baseUrl}}"],
              "path": ["account", "add"]
            }
          }
        }
      ]
    }
  ],
  "variable": [
    {
      "key": "baseUrl",
      "value": "http://localhost:8080/smartaccount"
    }
  ]
}
```

### 2. 自动化测试脚本

创建 `api_test.sh` 脚本进行基础功能测试：

```bash
#!/bin/bash

BASE_URL="http://localhost:8080/smartaccount"

echo "=== SmartAccount API 测试 ==="

# 测试应用是否启动
echo "1. 测试应用状态"
curl -s -o /dev/null -w "%{http_code}\n" $BASE_URL/ | grep -q "200\|404" && echo "✓ 应用正常运行" || echo "✗ 应用未启动"

# 测试创建账户
echo "2. 测试创建账户"
response=$(curl -s -X POST $BASE_URL/account/add \
  -H "Content-Type: application/json" \
  -d '{
    "id": "TEST001",
    "name": "测试现金",
    "type": "ASSET",
    "parentId": null,
    "balance": 10000.00
  }')

echo $response | grep -q '"code":200' && echo "✓ 账户创建成功" || echo "✗ 账户创建失败"

# 测试查询账户
echo "3. 测试查询账户"
response=$(curl -s -X GET $BASE_URL/account/TEST001)
echo $response | grep -q '"code":200' && echo "✓ 账户查询成功" || echo "✗ 账户查询失败"

# 测试创建交易
echo "4. 测试创建交易"
response=$(curl -s -X POST $BASE_URL/transaction/add \
  -H "Content-Type: application/json" \
  -d '{
    "transaction": {
      "id": "TXN001",
      "bookId": "BOOK001",
      "description": "测试交易",
      "currency": "CNY"
    },
    "splits": [
      {
        "accountId": "TEST001",
        "amount": -1000.00,
        "memo": "支出"
      },
      {
        "accountId": "1002",
        "amount": 1000.00,
        "memo": "收入"
      }
    ]
  }')

echo $response | grep -q '"code":200' && echo "✓ 交易创建成功" || echo "✗ 交易创建失败"

echo "=== 测试完成 ==="
```

## 测试数据准备

### 1. 基础账户数据
```sql
-- 资产类科目
INSERT INTO accounts (id, name, type, parent_id, balance) VALUES
('1001', '现金', 'ASSET', NULL, 10000.00),
('1002', '银行存款', 'ASSET', NULL, 50000.00),
('1003', '应收账款', 'ASSET', NULL, 20000.00),
('1004', '库存商品', 'ASSET', NULL, 30000.00);

-- 负债类科目
INSERT INTO accounts (id, name, type, parent_id, balance) VALUES
('2001', '应付账款', 'LIABILITY', NULL, -15000.00),
('2002', '短期借款', 'LIABILITY', NULL, -20000.00),
('2003', '应付工资', 'LIABILITY', NULL, -5000.00);

-- 权益类科目
INSERT INTO accounts (id, name, type, parent_id, balance) VALUES
('3001', '实收资本', 'EQUITY', NULL, -70000.00),
('3002', '未分配利润', 'EQUITY', NULL, 0.00);

-- 收入类科目
INSERT INTO accounts (id, name, type, parent_id, balance) VALUES
('4001', '主营业务收入', 'REVENUE', NULL, 0.00),
('4002', '其他业务收入', 'REVENUE', NULL, 0.00);

-- 费用类科目
INSERT INTO accounts (id, name, type, parent_id, balance) VALUES
('6001', '管理费用', 'EXPENSE', NULL, 0.00),
('6002', '销售费用', 'EXPENSE', NULL, 0.00);
```

### 2. 示例交易数据
```json
{
  "transaction": {
    "id": "DEMO001",
    "bookId": "BOOK001",
    "description": "收到客户货款",
    "currency": "CNY"
  },
  "splits": [
    {
      "accountId": "1002",
      "amount": 10000.00,
      "memo": "银行存款增加"
    },
    {
      "accountId": "1003",
      "amount": -10000.00,
      "memo": "应收账款减少"
    }
  ]
}
```

## 常见错误码

| 错误码 | 说明 | 解决方案 |
|--------|------|----------|
| 200 | 成功 | - |
| 400 | 请求参数错误 | 检查请求参数格式和内容 |
| 404 | 资源不存在 | 确认请求的资源ID是否正确 |
| 500 | 服务器内部错误 | 查看服务器日志，联系技术支持 |

### 业务错误信息
- `账户ID已存在`: 创建账户时ID重复
- `账户不存在`: 查询或操作的账户不存在
- `交易分录不平衡`: 创建交易时借方金额不等于贷方金额
- `账户存在交易记录，无法删除`: 账户已被交易使用
- `账户存在子账户，无法删除`: 账户下有子账户

## 性能测试

### 1. 并发测试
使用Apache Bench进行并发测试：

```bash
# 100个并发用户，总共1000次请求
ab -n 1000 -c 100 http://localhost:8080/smartaccount/account/

# 测试创建账户接口
ab -n 100 -c 10 -p account.json -T application/json \
  http://localhost:8080/smartaccount/account/add
```

### 2. 压力测试
使用JMeter进行压力测试：
- 设置线程组：100线程，循环10次
- 添加HTTP请求：选择测试接口
- 添加监听器：查看结果树、聚合报告

## 安全测试

### 1. SQL注入测试
```bash
# 测试SQL注入
curl -X GET "http://localhost:8080/smartaccount/account/'; DROP TABLE accounts; --"
```

### 2. XSS测试
```bash
# 测试XSS攻击
curl -X POST http://localhost:8080/smartaccount/account/add \
  -H "Content-Type: application/json" \
  -d '{"name":"<script>alert(\"XSS\")</script>","type":"ASSET"}'
```

## 联系支持

- 技术支持：support@smartaccount.com
- API文档：https://docs.smartaccount.com/api
- 问题反馈：https://github.com/smartaccount/issues