import java.sql.DriverManager;
import java.sql.SQLException;


public static void main(final String[] args) {
    final String url = "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1";
    final String username = "sa";
    final String password = "";

    try (DriverManager.getConnection(url,username,password)){
      System.out.println("H2 연결 성공")
    }

}