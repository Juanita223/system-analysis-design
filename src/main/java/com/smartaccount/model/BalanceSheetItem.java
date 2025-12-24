package com.smartaccount.model;

import java.util.Objects;

/**
 * 资产负债表项目实体类
 * 用于封装资产负债表中单个科目的展示数据（科目ID、名称、类型、余额等）
 */
public class BalanceSheetItem {
    // 科目ID（与Account类的id对应）
    private String accountId;
    // 科目名称（与Account类的name对应）
    private String accountName;
    // 科目类型（ASSET/LIABILITY/EQUITY，与Account类的type对应）
    private String accountType;
    // 科目余额（经过计算后的最终余额，资产为正，负债/权益为正显示）
    private float balance;
    // 科目层级（用于报表展示缩进，如1=一级科目、2=二级科目，可选）
    private int level;

    // 无参构造函数（测试用例反射创建对象需用）
    public BalanceSheetItem() {
    }

    // 全参构造函数（便于快速创建对象）
    public BalanceSheetItem(String accountId, String accountName, String accountType, float balance, int level) {
        this.accountId = accountId;
        this.accountName = accountName;
        this.accountType = accountType;
        this.balance = balance;
        this.level = level;
    }

    // Getter和Setter方法（满足测试用例中属性访问需求）
    public String getAccountId() {
        return accountId;
    }

    public void setAccountId(String accountId) {
        this.accountId = accountId;
    }

    public String getAccountName() {
        return accountName;
    }

    public void setAccountName(String accountName) {
        this.accountName = accountName;
    }

    public String getAccountType() {
        return accountType;
    }

    public void setAccountType(String accountType) {
        this.accountType = accountType;
    }

    public float getBalance() {
        return balance;
    }

    public void setBalance(float balance) {
        this.balance = balance;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    // 重写equals和hashCode（便于测试中对象比较，可选但推荐）
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BalanceSheetItem that = (BalanceSheetItem) o;
        return Float.compare(that.balance, balance) == 0 &&
                level == that.level &&
                Objects.equals(accountId, that.accountId) &&
                Objects.equals(accountName, that.accountName) &&
                Objects.equals(accountType, that.accountType);
    }

    @Override
    public int hashCode() {
        return Objects.hash(accountId, accountName, accountType, balance, level);
    }

    // 重写toString（便于日志打印和调试）
    @Override
    public String toString() {
        return "BalanceSheetItem{" +
                "accountId='" + accountId + '\'' +
                ", accountName='" + accountName + '\'' +
                ", accountType='" + accountType + '\'' +
                ", balance=" + balance +
                ", level=" + level +
                '}';
    }
}
