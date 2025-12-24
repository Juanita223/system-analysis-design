import java.sql.*;
import java.util.Properties;

public class CheckPassword {
    public static void main(String[] args) {
        // 检查密码的实际值
        String password = "123456";
        System.out.println("密码长度: " + password.length());
        System.out.println("密码字节:");
        for (byte b : password.getBytes()) {
            System.out.print(b + " ");
        }
        System.out.println("\n密码字符:");
        for (char c : password.toCharArray()) {
            System.out.print(c + " (" + (int)c + ") ");
        }

        // 尝试使用 Properties 方式连接（更可靠）
        System.out.println("\n\n=== 尝试使用 Properties 连接 ===");
        try {
            String url = "jdbc:mysql://localhost:3306/smartaccount?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";

            Properties props = new Properties();
            props.setProperty("user", "JYW");
            props.setProperty("password", "123456");

            System.out.println("用户名: " + props.getProperty("user"));
            System.out.println("密码: " + props.getProperty("password"));

            Connection conn = DriverManager.getConnection(url, props);
            System.out.println("连接成功！");
            conn.close();
        } catch (SQLException e) {
            System.out.println("连接失败: " + e.getMessage());

            // 打印详细错误
            System.out.println("\n错误代码: " + e.getErrorCode());
            System.out.println("SQLState: " + e.getSQLState());
        }
    }
}
