package com.smartaccount.model;

import java.util.Date;
import java.util.Objects;

/**
 * 客户实体类
 * 对应数据库表：customers
 */
public class Customer {

    private String id;              // 客户编号
    private String name;            // 客户名称
    private String contactInfo;     // 联系方式
    private String address;         // 地址
    private String description;     // 客户描述
    private Date createdAt;         // 创建时间
    private Date updatedAt;         // 更新时间

    // 无参构造函数
    public Customer() {
    }

    // 全参构造函数
    public Customer(String id, String name, String contactInfo, String address,
                   String description, Date createdAt, Date updatedAt) {
        this.id = id;
        this.name = name;
        this.contactInfo = contactInfo;
        this.address = address;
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
        return "com.smartaccount.model.Customer{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", contactInfo='" + contactInfo + '\'' +
                ", address='" + address + '\'' +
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
        Customer customer = (Customer) o;
        return Objects.equals(id, customer.id) &&
                Objects.equals(name, customer.name) &&
                Objects.equals(contactInfo, customer.contactInfo) &&
                Objects.equals(address, customer.address) &&
                Objects.equals(description, customer.description) &&
                Objects.equals(createdAt, customer.createdAt) &&
                Objects.equals(updatedAt, customer.updatedAt);
    }

    // 重写hashCode方法
    @Override
    public int hashCode() {
        return Objects.hash(id, name, contactInfo, address, description, createdAt, updatedAt);
    }
}