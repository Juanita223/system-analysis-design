package com.smartaccount.model;

import java.util.Date;
import java.util.Objects;

/**
 * 交易分录实体类
 * 对应数据库表：splits
 */
public class Split {

    private String id;              // 拆分编号
    private String transactionId;   // 交易编号
    private String accountId;       // 科目编号
    private int quantity;           // 数量
    private float price;            // 单价
    private float tax;              // 税额
    private float amount;           // 金额（数量×单价+税额）
    private String direction;       // 借贷方向（debit/credit）
    private String memo;            // 备注信息
    private Date createdAt;         // 创建时间

    // 无参构造函数
    public Split() {
    }

    // 全参构造函数
    public Split(String id, String transactionId, String accountId, int quantity,
                float price, float tax, float amount, String direction, String memo, Date createdAt) {
        this.id = id;
        this.transactionId = transactionId;
        this.accountId = accountId;
        this.quantity = quantity;
        this.price = price;
        this.tax = tax;
        this.amount = amount;
        this.direction = direction;
        this.createdAt = createdAt;
        this.memo = memo;
    }

    // Getter和Setter方法
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public String getAccountId() {
        return accountId;
    }

    public void setAccountId(String accountId) {
        this.accountId = accountId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public float getPrice() {
        return price;
    }

    public void setPrice(float price) {
        this.price = price;
    }

    public float getTax() {
        return tax;
    }

    public void setTax(float tax) {
        this.tax = tax;
    }

    public float getAmount() {
        return amount;
    }

    public void setAmount(float amount) {
        this.amount = amount;
    }

    public String getDirection() {
        return direction;
    }

    public void setDirection(String direction) {
        this.direction = direction;
    }

    public void setDescription(String s) { }

    public String getMemo() { return memo; }

    public void setMemo(String memo) { this.memo = memo; }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    // 重写toString方法
    @Override
    public String toString() {
        return "com.smartaccount.model.Split{" +
                "id='" + id + '\'' +
                ", transactionId='" + transactionId + '\'' +
                ", accountId='" + accountId + '\'' +
                ", quantity=" + quantity +
                ", price=" + price +
                ", tax=" + tax +
                ", amount=" + amount +
                ", direction='" + direction + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }

    // 重写equals方法
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Split split = (Split) o;
        return quantity == split.quantity &&
                Float.compare(split.price, price) == 0 &&
                Float.compare(split.tax, tax) == 0 &&
                Float.compare(split.amount, amount) == 0 &&
                Objects.equals(id, split.id) &&
                Objects.equals(transactionId, split.transactionId) &&
                Objects.equals(accountId, split.accountId) &&
                Objects.equals(direction, split.direction) &&
                Objects.equals(createdAt, split.createdAt);
    }

    // 重写hashCode方法
    @Override
    public int hashCode() {
        return Objects.hash(id, transactionId, accountId, quantity, price, tax, amount, direction, createdAt);
    }

}