import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class TestConnection {
    public static void main(String[] args) {
        String url = "jdbc:postgresql://localhost:5432/studs";
        String user = "postgres";
        String password = "OmAgad45GG";  // пароль, который задали при установке

        try {
            Class.forName("org.postgresql.Driver");
            Connection conn = DriverManager.getConnection(url, user, password);
            System.out.println("✓ Подключение к studs УСПЕШНО!");

            // Проверка создания таблиц
            Statement stmt = conn.createStatement();
            stmt.execute("CREATE TABLE IF NOT EXISTS test_table (id int)");
            System.out.println("✓ Таблицы создаются успешно!");

            stmt.close();
            conn.close();

        } catch (Exception e) {
            System.err.println("✗ Ошибка: " + e.getMessage());
        }
    }
}