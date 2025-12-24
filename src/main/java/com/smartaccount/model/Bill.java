package com.smartaccount.model;

import java.util.Date;
import java.util.Objects;

/**
 * 账单实体类
 * 对应数据库表：bills
 */
public class Bill {

    private String id;              // 账单编号
    private String supplierId;      // 供应商编号
    private Date issueDate;         // 账单日期
    private Date paymentDate;       // 付款日期
    private String status;          // 状态（paid/unpaid）
    private String transactionId;   // 关联交易编号
    private String description;     // 账单描述
    private Date createdAt;         // 创建时间
    private Date updatedAt;         // 更新时间

    // 无参构造函数
    public Bill() {
    }

    // 全参构造函数
    public Bill(String id, String supplierId, Date issueDate, Date paymentDate,
               String status, String transactionId, String description,
               Date createdAt, Date updatedAt) {
        this.id = id;
        this.supplierId = supplierId;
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

    public String getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(String supplierId) {
        this.supplierId = supplierId;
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
        return "com.smartaccount.model.Bill{" +
                "id='" + id + '\'' +
                ", supplierId='" + supplierId + '\'' +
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
        Bill bill = (Bill) o;
        return Objects.equals(id, bill.id) &&
                Objects.equals(supplierId, bill.supplierId) &&
                Objects.equals(issueDate, bill.issueDate) &&
                Objects.equals(paymentDate, bill.paymentDate) &&
                Objects.equals(status, bill.status) &&
                Objects.equals(transactionId, bill.transactionId) &&
                Objects.equals(description, bill.description) &&
                Objects.equals(createdAt, bill.createdAt) &&
                Objects.equals(updatedAt, bill.updatedAt);
    }

    // 重写hashCode方法
    @Override
    public int hashCode() {
        return Objects.hash(id, supplierId, issueDate, paymentDate, status,
                           transactionId, description, createdAt, updatedAt);
    }
}