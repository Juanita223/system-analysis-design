package com.smartaccount.model;

import java.util.Date;
import java.util.Objects;

/**
 * 交易实体类
 * 对应数据库表：transactions
 */
public class Transaction {

    private String id;              // 交易编号
    private String description;     // 交易描述
    private Date date;              // 交易日期
    private Date paymentDate;       // 付款日期
    private String status;          // 状态（paid/unpaid）
    private String bookId;          // 所属账簿编号
    private Date createdAt;         // 创建时间
    private Date updatedAt;         // 更新时间

    // 无参构造函数
    public Transaction() {
    }

    // 全参构造函数
    public Transaction(String id, String description, Date date, Date paymentDate,
                      String status, String bookId, Date createdAt, Date updatedAt) {
        this.id = id;
        this.description = description;
        this.date = date;
        this.paymentDate = paymentDate;
        this.status = status;
        this.bookId = bookId;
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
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

    public String getBookId() {
        return bookId;
    }

    public void setBookId(String bookId) {
        this.bookId = bookId;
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
        return "com.smartaccount.model.Transaction{" +
                "id='" + id + '\'' +
                ", description='" + description + '\'' +
                ", date=" + date +
                ", paymentDate=" + paymentDate +
                ", status='" + status + '\'' +
                ", bookId='" + bookId + '\'' +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }

    // 重写equals方法
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Transaction that = (Transaction) o;
        return Objects.equals(id, that.id) &&
                Objects.equals(description, that.description) &&
                Objects.equals(date, that.date) &&
                Objects.equals(paymentDate, that.paymentDate) &&
                Objects.equals(status, that.status) &&
                Objects.equals(bookId, that.bookId) &&
                Objects.equals(createdAt, that.createdAt) &&
                Objects.equals(updatedAt, that.updatedAt);
    }

    // 重写hashCode方法
    @Override
    public int hashCode() {
        return Objects.hash(id, description, date, paymentDate, status, bookId, createdAt, updatedAt);
    }
}