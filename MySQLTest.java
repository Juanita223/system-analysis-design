import java.sql.*;

public class MySQLTest {
    public static void main(String[] args) {
        String[] users = {"root", "JYW"};
        String[] passwords = {"", "123456", "root", "password"};

        for (String user : users) {
            for (String pass : passwords) {
                try {
                    System.out.println("Testing: user=" + user + ", password=" + pass);
                    Connection conn = DriverManager.getConnection(
                        "jdbc:mysql://localhost:3306/mysql?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true",
                        user, pass);
                    System.out.println("SUCCESS: user=" + user + ", password=" + pass);

                    // Check if smartaccount database exists
                    ResultSet rs = conn.createStatement().executeQuery("SHOW DATABASES LIKE 'smartaccount'");
                    if (rs.next()) {
                        System.out.println("Database 'smartaccount' EXISTS");
                    } else {
                        System.out.println("Database 'smartaccount' DOES NOT EXIST");
                    }
                    rs.close();
                    conn.close();
                    return;
                } catch (Exception e) {
                    System.out.println("FAILED: " + e.getMessage());
                }
            }
        }
        System.out.println("All credentials failed!");
    }
}
