package com.smartaccount.model;

import java.util.Date;
import java.util.Objects;

/**
 * 角色权限实体类
 * 对应数据库表：role_permissions
 */
public class RolePermission {

    private int permissionId;      // 权限ID
    private String roleName;       // 角色名称
    private String description;    // 描述
    private Date createdAt;        // 创建时间

    // 无参构造函数
    public RolePermission() {
    }

    // 全参构造函数
    public RolePermission(int permissionId, String roleName, String description, Date createdAt) {
        this.permissionId = permissionId;
        this.roleName = roleName;
        this.description = description;
        this.createdAt = createdAt;
    }

    // Getter和Setter方法
    public int getPermissionId() {
        return permissionId;
    }

    public void setPermissionId(int permissionId) {
        this.permissionId = permissionId;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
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

    // 重写toString方法
    @Override
    public String toString() {
        return "com.smartaccount.model.RolePermission{" +
                "permissionId=" + permissionId +
                ", roleName='" + roleName + '\'' +
                ", description='" + description + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }

    // 重写equals方法
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RolePermission that = (RolePermission) o;
        return permissionId == that.permissionId &&
                Objects.equals(roleName, that.roleName) &&
                Objects.equals(description, that.description) &&
                Objects.equals(createdAt, that.createdAt);
    }

    // 重写hashCode方法
    @Override
    public int hashCode() {
        return Objects.hash(permissionId, roleName, description, createdAt);
    }
}