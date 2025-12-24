import java.sql.*;

public class MySQLUserCheck {
    public static void main(String[] args) {
        String[] users = {"root", "JYW"};
        String[] passwords = {"", "123456", "root", "password"};

        for (String user : users) {
            for (String pass : passwords) {
                try {
                    Connection conn = DriverManager.getConnection(
                        "jdbc:mysql://localhost:3306/smartaccount?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true",
                        user, pass);
                    System.out.println("SUCCESS: user=" + user + ", password=" + (pass.isEmpty() ? "(empty)" : pass));

                    // 查询所有用户
                    Statement stmt = conn.createStatement();
                    ResultSet rs = stmt.executeQuery("SELECT user, host FROM mysql.user");
                    System.out.println("\n=== MySQL Users ===");
                    while (rs.next()) {
                        System.out.println("User: " + rs.getString("user") + " @ " + rs.getString("host"));
                    }
                    rs.close();
                    stmt.close();
                    conn.close();
                    return;
                } catch (Exception e) {
                    System.out.println("FAILED: user=" + user + ", password=" + (pass.isEmpty() ? "(empty)" : pass) + " - " + e.getMessage());
                }
            }
        }
        System.out.println("\nAll attempts failed!");
    }
}
