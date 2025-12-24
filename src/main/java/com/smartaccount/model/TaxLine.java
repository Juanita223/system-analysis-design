package com.smartaccount.model;

import java.util.Date;
import java.util.Objects;

/**
 * 税务明细实体类
 * 对应数据库表：tax_lines
 */
public class TaxLine {

    private String id;          // 税种明细编号
    private String taxId;       // 税种编号
    private String name;        // 税种明细名称
    private float taxRate;      // 税率
    private Date createdAt;     // 创建时间

    // 无参构造函数
    public TaxLine() {
    }

    // 全参构造函数
    public TaxLine(String id, String taxId, String name, float taxRate, Date createdAt) {
        this.id = id;
        this.taxId = taxId;
        this.name = name;
        this.taxRate = taxRate;
        this.createdAt = createdAt;
    }

    // Getter和Setter方法
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTaxId() {
        return taxId;
    }

    public void setTaxId(String taxId) {
        this.taxId = taxId;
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

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    // 重写toString方法
    @Override
    public String toString() {
        return "com.smartaccount.model.TaxLine{" +
                "id='" + id + '\'' +
                ", taxId='" + taxId + '\'' +
                ", name='" + name + '\'' +
                ", taxRate=" + taxRate +
                ", createdAt=" + createdAt +
                '}';
    }

    // 重写equals方法
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TaxLine taxLine = (TaxLine) o;
        return Float.compare(taxLine.taxRate, taxRate) == 0 &&
                Objects.equals(id, taxLine.id) &&
                Objects.equals(taxId, taxLine.taxId) &&
                Objects.equals(name, taxLine.name) &&
                Objects.equals(createdAt, taxLine.createdAt);
    }

    // 重写hashCode方法
    @Override
    public int hashCode() {
        return Objects.hash(id, taxId, name, taxRate, createdAt);
    }
}