package com.smartaccount.model;

import java.util.Date;
import java.util.Objects;

/**
 * 发票实体类
 * 对应数据库表：invoices
 */
public class Invoice {

    private String id;              // 发票编号
    private String customerId;      // 客户编号
    private Date issueDate;         // 开票日期
    private Date paymentDate;       // 付款��期
    private String status;          // 状态（paid/unpaid）
    private String transactionId;   // 关联交易编号
    private String description;     // 发票描述
    private Date createdAt;         // 创建时间
    private Date updatedAt;         // 更新时间

    // 无参构造函数
    public Invoice() {
    }

    // 全参构造函数
    public Invoice(String id, String customerId, Date issueDate, Date paymentDate,
                  String status, String transactionId, String description,
                  Date createdAt, Date updatedAt) {
        this.id = id;
        this.customerId = customerId;
        this.issueDate = issueDate;
        this.paymentDate = paymentDate;
        this.status = status;
        this.transactionId = transactionId;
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

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public Date getIssueDate() {
        return issueDate;
    }

    public void setIssueDate(Date issueDate) {
        this.issueDate = issueDate;
    }

    public Date getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(Date paymentDate) {
        this.paymentDate = paymentDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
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
        return "com.smartaccount.model.Invoice{" +
                "id='" + id + '\'' +
                ", customerId='" + customerId + '\'' +
                ", issueDate=" + issueDate +
                ", paymentDate=" + paymentDate +
                ", status='" + status + '\'' +
                ", transactionId='" + transactionId + '\'' +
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
        Invoice invoice = (Invoice) o;
        return Objects.equals(id, invoice.id) &&
                Objects.equals(customerId, invoice.customerId) &&
                Objects.equals(issueDate, invoice.issueDate) &&
                Objects.equals(paymentDate, invoice.paymentDate) &&
                Objects.equals(status, invoice.status) &&
                Objects.equals(transactionId, invoice.transactionId) &&
                Objects.equals(description, invoice.description) &&
                Objects.equals(createdAt, invoice.createdAt) &&
                Objects.equals(updatedAt, invoice.updatedAt);
    }

    // 重写hashCode方法
    @Override
    public int hashCode() {
        return Objects.hash(id, customerId, issueDate, paymentDate, status,
                           transactionId, description, createdAt, updatedAt);
    }
}