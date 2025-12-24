package com.smartaccount.test;

import com.smartaccount.util.DatabaseUtil;
import java.sql.Connection;
import java.sql.SQLException;

public class DatabaseConnectionTest {
    public static void main(String[] args) {
        Connection connection = null;
        try {
            // 获取连接
            connection = DatabaseUtil.getConnection();
            
            // 验证连接状态
            if (connection != null && !connection.isClosed()) {
                System.out.println("数据库连接成功！");
                System.out.println("连接信息：");
                System.out.println("URL: " + connection.getMetaData().getURL());
                System.out.println("用户名: " + connection.getMetaData().getUserName());
                System.out.println("数据库产品: " + connection.getMetaData().getDatabaseProductName());
                System.out.println("数据库版本: " + connection.getMetaData().getDatabaseProductVersion());
            } else {
                System.out.println("数据库连接失败：连接为空或已关闭");
            }
        } catch (SQLException e) {
            System.err.println("数据库连接失败！错误信息：" + e.getMessage());
            e.printStackTrace();
        } finally {
            // 关闭连接
            DatabaseUtil.close(connection);
        }
    }
}