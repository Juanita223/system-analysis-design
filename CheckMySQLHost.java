import java.sql.*;

public class CheckMySQLHost {
    public static void main(String[] args) {
        // 测试不同的主机
        String[] hosts = {
            "localhost",
            "127.0.0.1",
            "::1",
            "localhost:3306",
            "127.0.0.1:3306"
        };

        for (String host : hosts) {
            System.out.println("\n=== 测试主机: " + host + " ===");

            try {
                String url = "jdbc:mysql://" + host + "/smartaccount?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
                Connection conn = DriverManager.getConnection(url, "JYW", "123456");
                System.out.println("连接成功！");
                System.out.println("数据库产品: " + conn.getMetaData().getDatabaseProductName());
                System.out.println("数据库版本: " + conn.getMetaData().getDatabaseProductVersion());
                System.out.println("URL: " + conn.getMetaData().getURL());
                conn.close();
                return;
            } catch (SQLException e) {
                System.out.println("失败: " + e.getMessage());
            }
        }

        // 测试连接到默认数据库（不指定数据库名）
        System.out.println("\n=== 测试不指定数据库 ===");
        try {
            String url = "jdbc:mysql://localhost:3306?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
            Connection conn = DriverManager.getConnection(url, "JYW", "123456");
            System.out.println("连接成功（未指定数据库）！");

            // 查询所有数据库
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SHOW DATABASES");
            System.out.println("\n可用的数据库:");
            while (rs.next()) {
                System.out.println("- " + rs.getString(1));
            }

            rs.close();
            stmt.close();
            conn.close();
        } catch (SQLException e) {
            System.out.println("失败: " + e.getMessage());
        }
    }
}
