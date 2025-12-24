package com.smartaccount.model;

import java.util.Date;
import java.util.Objects;

/**
 * 账户实体类
 * 对应数据库表：accounts
 */
public class Account {

    private String id;          // 科目编号
    private String name;        // 科目名称
    private String type;        // 科目类型
    private String parentId;    // 父级科目编号
    private float balance;      // 科目余额
    private String description; // 科目描述
    private Date createdAt;     // 创建时间
    private Date updatedAt;     // 更新时间

    // 无参构造函数
    public Account() {
    }

    // 全参构造函数
    public Account(String id, String name, String type, String parentId, float balance,
                   String description, Date createdAt, Date updatedAt) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.parentId = parentId;
        this.balance = balance;
        this.description = description;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getter和Setter方法
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getParentId() {
        return parentId;
    }

    public void setParentId(String parentId) {
        this.parentId = parentId;
    }

    public float getBalance() {
        return balance;
    }

    public void setBalance(float balance) {
        this.balance = balance;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = (description == null) ? "" : description.trim();
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    // 重写toString方法
    @Override
    public String toString() {
        return "com.smartaccount.model.Account{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", type='" + type + '\'' +
                ", parentId='" + parentId + '\'' +
                ", balance=" + balance +
                ", description='" + description + '\'' +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }

    // 重写equals方法
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Account account = (Account) o;
        return Float.compare(account.balance, balance) == 0 &&
                Objects.equals(id, account.id) &&
                Objects.equals(name, account.name) &&
                Objects.equals(type, account.type) &&
                Objects.equals(parentId, account.parentId) &&
                Objects.equals(description, account.description) &&
                Objects.equals(createdAt, account.createdAt) &&
                Objects.equals(updatedAt, account.updatedAt);
    }

    // 重写hashCode方法
    @Override
    public int hashCode() {
        return Objects.hash(id, name, type, parentId, balance, description, createdAt, updatedAt);
    }
}