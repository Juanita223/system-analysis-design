package com.smartaccount.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.util.Properties;

/**
 * 数据库工具类
 * 提供数据库连接获取、资源关闭等功能
 */
public class DatabaseUtil {

    private static final String CONFIG_FILE = "jdbc.properties";
    private static Properties properties;
    private static boolean initialized = false;

    static {
        System.out.println("===== 开始初始化DatabaseUtil =====");
        try {
            initialize();
            initialized = true;
        } catch (ExceptionInInitializerError e) {
            System.err.println("========== DatabaseUtil 初始化失败 ==========");
            e.printStackTrace();
            throw e;
        } catch (Throwable t) {
            System.err.println("========== DatabaseUtil 初始化发生未预期错误 ==========");
            t.printStackTrace();
            throw new ExceptionInInitializerError(t);
        }
    }

    /**
     * 初始化数据库配置
     */
    private static void initialize() {
        InputStream input = null;
        try {
            System.out.println("========== DatabaseUtil 开始初始化 ==========");
            properties = new Properties();

            // 加载配置文件
            System.out.println("尝试加载配置文件: " + CONFIG_FILE);
            input = DatabaseUtil.class.getClassLoader().getResourceAsStream(CONFIG_FILE);

            if (input == null) {
                // 尝试使用当前线程的类加载器
                System.out.println("使用默认类加载器未找到，尝试使用线程上下文类加载器...");
                input = Thread.currentThread().getContextClassLoader().getResourceAsStream(CONFIG_FILE);
            }

            if (input == null) {
                throw new RuntimeException("无法找到数据库配置文件: " + CONFIG_FILE +
                    "\n已尝试的加载方式:" +
                    "\n1. DatabaseUtil.class.getClassLoader()" +
                    "\n2. Thread.currentThread().getContextClassLoader()");
            }

            System.out.println("配置文件找到，开始加载...");
            properties.load(input);
            System.out.println("配置文件加载成功");

            // 打印关键配置信息（隐藏密码）
            String url = properties.getProperty("jdbc.url");
            String username = properties.getProperty("jdbc.username");
            String driver = properties.getProperty("jdbc.driver", "com.mysql.cj.jdbc.Driver");
            System.out.println("数据库URL: " + url);
            System.out.println("用户名: " + username);
            System.out.println("驱动类: " + driver);

            // 加载MySQL驱动
            System.out.println("尝试加载数据库驱动: " + driver);
            Class.forName(driver);
            System.out.println("数据库驱动加载成功");

            System.out.println("========== DatabaseUtil 初始化完成 ==========");

        } catch (IOException e) {
            System.err.println("========== 配置文件读取失败 ==========");
            e.printStackTrace();
            throw new RuntimeException("初始化数据库工具类失败 - 配置文件读取错误", e);
        } catch (ClassNotFoundException e) {
            System.err.println("========== 数据库驱动加载失败 ==========");
            e.printStackTrace();
            throw new RuntimeException("初始化数据库工具类失败 - 找不到数据库驱动类", e);
        } finally {
            if (input != null) {
                try {
                    input.close();
                } catch (IOException e) {
                    System.err.println("关闭配置文件流失败: " + e.getMessage());
                }
            }
        }
    }

    /**
     * 检查是否已初始化
     */
    public static boolean isInitialized() {
        return initialized;
    }

    /**
     * 获取数据库连接
     */
    public static Connection getConnection() throws SQLException {
        String url = properties.getProperty("jdbc.url");
        String username = properties.getProperty("jdbc.username");
        String password = properties.getProperty("jdbc.password");

        return DriverManager.getConnection(url, username, password);
    }

    /**
     * 关闭资源
     */
    public static void close(Connection connection) {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                System.err.println("关闭Connection失败: " + e.getMessage());
            }
        }
    }

    public static void close(Statement statement) {
        if (statement != null) {
            try {
                statement.close();
            } catch (SQLException e) {
                System.err.println("关闭Statement失败: " + e.getMessage());
            }
        }
    }

    public static void close(ResultSet resultSet) {
        if (resultSet != null) {
            try {
                resultSet.close();
            } catch (SQLException e) {
                System.err.println("关闭ResultSet失败: " + e.getMessage());
            }
        }
    }

    public static void close(Connection connection, Statement statement, ResultSet resultSet) {
        close(resultSet);
        close(statement);
        close(connection);
    }

    public static void close(Connection connection, Statement statement) {
        close(connection, statement, null);
    }

    /**
     * 开始事务
     */
    public static void beginTransaction(Connection connection) throws SQLException {
        if (connection != null) {
            connection.setAutoCommit(false);
        }
    }

    /**
     * 提交事务
     */
    public static void commitTransaction(Connection connection) throws SQLException {
        if (connection != null) {
            connection.commit();
            connection.setAutoCommit(true);
        }
    }

    /**
     * 回滚事务
     */
    public static void rollbackTransaction(Connection connection) {
        if (connection != null) {
            try {
                connection.rollback();
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                System.err.println("回滚事务失败: " + e.getMessage());
            }
        }
    }
}