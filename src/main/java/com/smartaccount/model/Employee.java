package com.smartaccount.model;

import java.util.Date;
import java.util.Objects;

/**
 * 员工实体类
 * 对应数据库表：employees
 */
public class Employee {

    private String id;              // 员工编号
    private String name;            // 员工姓名
    private String role;            // 角色（关联Role枚举）
    private String loginAccount;    // 登录账号
    private String loginPassword;   // 登录密码
    private String contactInfo;     // 联系方式
    private int permission;         // 权限等级
    private Date createdAt;         // 创建时间
    private Date updatedAt;         // 更新时间

    // 无参构造函数
    public Employee() {
    }

    // 全参构造函数
    public Employee(String id, String name, String role, String loginAccount, String loginPassword,
                   String contactInfo, int permission, Date createdAt, Date updatedAt) {
        this.id = id;
        this.name = name;
        this.role = role;
        this.loginAccount = loginAccount;
        this.loginPassword = loginPassword;
        this.contactInfo = contactInfo;
        this.permission = permission;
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

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getLoginAccount() {
        return loginAccount;
    }

    public void setLoginAccount(String loginAccount) {
        this.loginAccount = loginAccount;
    }

    public String getLoginPassword() {
        return loginPassword;
    }

    public void setLoginPassword(String loginPassword) {
        this.loginPassword = loginPassword;
    }

    public String getContactInfo() {
        return contactInfo;
    }

    public void setContactInfo(String contactInfo) {
        this.contactInfo = contactInfo;
    }

    public int getPermission() {
        return permission;
    }

    public void setPermission(int permission) {
        this.permission = permission;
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
        return "com.smartaccount.model.Employee{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", role='" + role + '\'' +
                ", loginAccount='" + loginAccount + '\'' +
                ", loginPassword='" + loginPassword + '\'' +
                ", contactInfo='" + contactInfo + '\'' +
                ", permission=" + permission +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }

    // 重写equals方法
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Employee employee = (Employee) o;
        return permission == employee.permission &&
                Objects.equals(id, employee.id) &&
                Objects.equals(name, employee.name) &&
                Objects.equals(role, employee.role) &&
                Objects.equals(loginAccount, employee.loginAccount) &&
                Objects.equals(loginPassword, employee.loginPassword) &&
                Objects.equals(contactInfo, employee.contactInfo) &&
                Objects.equals(createdAt, employee.createdAt) &&
                Objects.equals(updatedAt, employee.updatedAt);
    }

    // 重写hashCode方法
    @Override
    public int hashCode() {
        return Objects.hash(id, name, role, loginAccount, loginPassword, contactInfo,
                           permission, createdAt, updatedAt);
    }
}