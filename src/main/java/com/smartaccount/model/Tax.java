package com.smartaccount.model;

import java.util.Date;
import java.util.Objects;

/**
 * 税种实体类
 * 对应数据库表：taxes
 */
public class Tax {

    private String id;          // 税种编号
    private String name;        // 税种名称
    private float taxRate;      // 税率
    private Date date;          // 生效日期
    private Date createdAt;     // 创建时间
    private Date updatedAt;     // 更新时间

    // 无参构造函数
    public Tax() {
    }

    // 全参构造函数
    public Tax(String id, String name, float taxRate, Date date, Date createdAt, Date updatedAt) {
        this.id = id;
        this.name = name;
        this.taxRate = taxRate;
        this.date = date;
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

    public float getTaxRate() {
        return taxRate;
    }

    public void setTaxRate(float taxRate) {
        this.taxRate = taxRate;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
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
        return "com.smartaccount.model.Tax{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", taxRate=" + taxRate +
                ", date=" + date +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }

    // 重写equals方法
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Tax tax = (Tax) o;
        return Float.compare(tax.taxRate, taxRate) == 0 &&
                Objects.equals(id, tax.id) &&
                Objects.equals(name, tax.name) &&
                Objects.equals(date, tax.date) &&
                Objects.equals(createdAt, tax.createdAt) &&
                Objects.equals(updatedAt, tax.updatedAt);
    }

    // 重写hashCode方法
    @Override
    public int hashCode() {
        return Objects.hash(id, name, taxRate, date, createdAt, updatedAt);
    }
}