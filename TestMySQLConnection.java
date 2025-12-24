import java.sql.*;

public class TestMySQLConnection {
    public static void main(String[] args) {
        // 测试不同的连接方式
        String[] testUrls = {
            // 方式1: 使用 allowPublicKeyRetrieval=true
            "jdbc:mysql://localhost:3306/smartaccount?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true",
            // 方式2: 不使用 allowPublicKeyRetrieval
            "jdbc:mysql://localhost:3306/smartaccount?useSSL=false&serverTimezone=UTC",
            // 方式3: 使用 useSSL=true
            "jdbc:mysql://localhost:3306/smartaccount?useSSL=true&serverTimezone=UTC&allowPublicKeyRetrieval=true",
            // 方式4: 添加更多认证参数
            "jdbc:mysql://localhost:3306/smartaccount?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&useServerPrepStmts=false"
        };

        for (int i = 0; i < testUrls.length; i++) {
            System.out.println("\n=== 测试方式 " + (i + 1) + " ===");
            System.out.println("URL: " + testUrls[i]);

            try {
                Connection conn = DriverManager.getConnection(testUrls[i], "JYW", "123456");
                System.out.println("连接成功！");
                System.out.println("数据库: " + conn.getMetaData().getDatabaseProductName());
                System.out.println("版本: " + conn.getMetaData().getDatabaseProductVersion());
                conn.close();
                return; // 成功就退出
            } catch (SQLException e) {
                System.out.println("连接失败: " + e.getMessage());
            }
        }

        System.out.println("\n所有方式都失败了！");

        // 尝试先加载驱动再连接
        System.out.println("\n=== 尝试先加载驱动 ===");
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("驱动加载成功");

            Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/smartaccount?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true",
                "JYW", "123456");
            System.out.println("连接成功！");
            conn.close();
        } catch (Exception e) {
            System.out.println("仍然失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
