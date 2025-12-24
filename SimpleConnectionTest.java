import java.sql.*;

public class SimpleConnectionTest {
    public static void main(String[] args) {
        System.out.println("开始测试...");

        // 先加载驱动
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("驱动加载成功");
        } catch (ClassNotFoundException e) {
            System.out.println("驱动加载失败: " + e.getMessage());
            return;
        }

        // 测试不同的 URL
        String[] urls = {
            "jdbc:mysql://localhost:3306/smartaccount?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true",
            "jdbc:mysql://localhost:3306/smartaccount?useSSL=false&serverTimezone=UTC",
            "jdbc:mysql://127.0.0.1:3306/smartaccount?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true"
        };

        for (String url : urls) {
            System.out.println("\n测试 URL: " + url);
            try {
                Connection conn = DriverManager.getConnection(url, "JYW", "123456");
                System.out.println("连接成功！");
                System.out.println("数据库: " + conn.getMetaData().getDatabaseProductName());
                System.out.println("版本: " + conn.getMetaData().getDatabaseProductVersion());
                conn.close();
                System.exit(0);
            } catch (SQLException e) {
                System.out.println("失败: " + e.getMessage());
                System.out.println("  错误代码: " + e.getErrorCode());
                System.out.println("  SQLState: " + e.getSQLState());
            }
        }
    }
}
