package com.smartaccount.model;

import java.util.Date;
import java.util.Objects;

/**
 * 供应商实体类
 * 对应数据库表：suppliers
 */
public class Supplier {

    private String id;              // 供应商编号
    private String name;            // 供应商名称
    private String contactInfo;     // 联系方式
    private String address;         // 地址
    private String description;     // 描述
    private String bankAccount;     // 银行账户
    private String contactPerson;   // 联系人
    private String email;           // 邮箱
    private Date createdAt;         // 创建时间
    private Date updatedAt;         // 更新时间

    // 无参构造函数
    public Supplier() {
    }

    // 全参构造函数
    public Supplier(String id, String name, String contactInfo, String address,
                   String description, String bankAccount, String contactPerson,
                   String email, Date createdAt, Date updatedAt) {
        this.id = id;
        this.name = name;
        this.contactInfo = contactInfo;
        this.address = address;
        this.description = description;
        this.bankAccount = bankAccount;
        this.contactPerson = contactPerson;
        this.email = email;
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

    public String getContactInfo() {
        return contactInfo;
    }

    public void setContactInfo(String contactInfo) {
        this.contactInfo = contactInfo;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getBankAccount() {
        return bankAccount;
    }

    public void setBankAccount(String bankAccount) {
        this.bankAccount = bankAccount;
    }

    public String getContactPerson() {
        return contactPerson;
    }

    public void setContactPerson(String contactPerson) {
        this.contactPerson = contactPerson;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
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
        return "com.smartaccount.model.Supplier{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", contactInfo='" + contactInfo + '\'' +
                ", address='" + address + '\'' +
                ", description='" + description + '\'' +
                ", bankAccount='" + bankAccount + '\'' +
                ", contactPerson='" + contactPerson + '\'' +
                ", email='" + email + '\'' +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }

    // 重写equals方法
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Supplier supplier = (Supplier) o;
        return Objects.equals(id, supplier.id) &&
                Objects.equals(name, supplier.name) &&
                Objects.equals(contactInfo, supplier.contactInfo) &&
                Objects.equals(address, supplier.address) &&
                Objects.equals(description, supplier.description) &&
                Objects.equals(bankAccount, supplier.bankAccount) &&
                Objects.equals(contactPerson, supplier.contactPerson) &&
                Objects.equals(email, supplier.email) &&
                Objects.equals(createdAt, supplier.createdAt) &&
                Objects.equals(updatedAt, supplier.updatedAt);
    }

    // 重写hashCode方法
    @Override
    public int hashCode() {
        return Objects.hash(id, name, contactInfo, address, description, bankAccount,
                           contactPerson, email, createdAt, updatedAt);
    }
}