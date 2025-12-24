package com.smartaccount.model;

import java.util.Date;
import java.util.Objects;

/**
 * 账簿实体类
 * 对应数据库表：books
 */
public class Book {

    private String id;                // 账簿编号
    private String name;              // 账簿名���
    private Date date;                // 创建日期
    private String rootAccountId;     // 根科目编号
    private Date createdAt;           // 创建时间

    // 无参构造函数
    public Book() {
    }

    // 全参构造函数
    public Book(String id, String name, Date date, String rootAccountId, Date createdAt) {
        this.id = id;
        this.name = name;
        this.date = date;
        this.rootAccountId = rootAccountId;
        this.createdAt = createdAt;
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

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public String getRootAccountId() {
        return rootAccountId;
    }

    public void setRootAccountId(String rootAccountId) {
        this.rootAccountId = rootAccountId;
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
        return "com.smartaccount.model.Book{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", date=" + date +
                ", rootAccountId='" + rootAccountId + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }

    // 重写equals方法
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Book book = (Book) o;
        return Objects.equals(id, book.id) &&
                Objects.equals(name, book.name) &&
                Objects.equals(date, book.date) &&
                Objects.equals(rootAccountId, book.rootAccountId) &&
                Objects.equals(createdAt, book.createdAt);
    }

    // 重写hashCode方法
    @Override
    public int hashCode() {
        return Objects.hash(id, name, date, rootAccountId, createdAt);
    }
}