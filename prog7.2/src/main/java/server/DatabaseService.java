package server;

import common.models.*;
import java.io.InputStream;
import java.sql.*;
import java.sql.Date;
import java.time.LocalDate;
import java.util.*;
import java.util.logging.Logger;

/**
 * Сервис для работы с базой данных PostgreSQL.
 * Конфигурация загружается из database.properties.
 *
 * @author Ёшин Игорь Львович
 * @version 2.0
 */
public class DatabaseService {

    private static final Logger LOGGER = Logger.getLogger(DatabaseService.class.getName());

    private static String url;
    private static String user;
    private static String password;
    private static DatabaseService instance;

    // Статический блок инициализации - загрузка настроек из файла ресурсов
    static {
        try {
            Properties props = new Properties();
            try (InputStream input = DatabaseService.class.getClassLoader()
                    .getResourceAsStream("database.properties")) {

                if (input != null) {
                    props.load(input);
                    url = props.getProperty("db.url");
                    user = props.getProperty("db.user");
                    password = props.getProperty("db.password");
                }

                // Если не загрузилось - fallback
                if (url == null || url.isEmpty()) {
                    url = "jdbc:postgresql://localhost:5432/studs";
                    user = "postgres";
                    password = "postgres";  // замените на свой пароль
                }

                Class.forName("org.postgresql.Driver");
                LOGGER.info("Database driver loaded: " + url);

            }
        } catch (Exception e) {
            throw new RuntimeException("Database initialization failed", e);
        }
    }

    private DatabaseService() {
        initTables();
    }

    public static synchronized DatabaseService getInstance() {
        if (instance == null) {
            instance = new DatabaseService();
        }
        return instance;
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    private void initTables() {
        String createSequence = """
            CREATE SEQUENCE IF NOT EXISTS products_id_seq START 1
        """;

        String createUsersTable = """
            CREATE TABLE IF NOT EXISTS users (
                id SERIAL PRIMARY KEY,
                login VARCHAR(100) UNIQUE NOT NULL,
                password_hash VARCHAR(40) NOT NULL,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
        """;

        String createProductsTable = """
            CREATE TABLE IF NOT EXISTS products (
                id BIGINT PRIMARY KEY DEFAULT nextval('products_id_seq'),
                name VARCHAR(255) NOT NULL,
                x DOUBLE PRECISION NOT NULL,
                y REAL NOT NULL,
                price BIGINT NOT NULL CHECK (price > 0),
                part_number VARCHAR(50),
                unit_of_measure VARCHAR(20),
                owner_name VARCHAR(100) NOT NULL,
                birthday DATE NOT NULL,
                height BIGINT NOT NULL CHECK (height > 0),
                weight BIGINT CHECK (weight > 0),
                nationality VARCHAR(20),
                created_by VARCHAR(100) NOT NULL,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                CONSTRAINT fk_products_created_by FOREIGN KEY (created_by) REFERENCES users(login) ON DELETE CASCADE
            )
        """;

        String createIndexes = """
            CREATE INDEX IF NOT EXISTS idx_products_created_by ON products(created_by);
            CREATE INDEX IF NOT EXISTS idx_products_name ON products(name);
            CREATE INDEX IF NOT EXISTS idx_products_price ON products(price)
        """;

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute(createSequence);
            stmt.execute(createUsersTable);
            stmt.execute(createProductsTable);
            stmt.execute(createIndexes);
            LOGGER.info("Database tables initialized successfully");
        } catch (SQLException e) {
            LOGGER.severe("Error initializing tables: " + e.getMessage());
        }
    }

    public boolean registerUser(String login, String passwordHash) {
        String sql = "INSERT INTO users (login, password_hash) VALUES (?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, login);
            ps.setString(2, passwordHash);
            ps.executeUpdate();
            LOGGER.info("User registered: " + login);
            return true;
        } catch (SQLException e) {
            if (e.getMessage().contains("duplicate key") || e.getMessage().contains("unique")) {
                LOGGER.warning("User already exists: " + login);
            } else {
                LOGGER.warning("Registration error: " + e.getMessage());
            }
            return false;
        }
    }

    public boolean authenticateUser(String login, String passwordHash) {
        String sql = "SELECT id FROM users WHERE login = ? AND password_hash = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, login);
            ps.setString(2, passwordHash);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            LOGGER.warning("Authentication error: " + e.getMessage());
            return false;
        }
    }

    public long insertProduct(Product product, String ownerLogin) throws SQLException {
        String sql = """
            INSERT INTO products (name, x, y, price, part_number, unit_of_measure,
                                  owner_name, birthday, height, weight, nationality, created_by)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            RETURNING id
        """;

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, product.getName());
            ps.setDouble(2, product.getCoordinates().getX());
            ps.setFloat(3, product.getCoordinates().getY());
            ps.setLong(4, product.getPrice());
            ps.setString(5, product.getPartNumber());
            ps.setString(6, product.getUnitOfMeasure() != null ? product.getUnitOfMeasure().name() : null);
            ps.setString(7, product.getOwner().getName());
            ps.setDate(8, Date.valueOf(product.getOwner().getBirthday()));
            ps.setLong(9, product.getOwner().getHeight());
            ps.setObject(10, product.getOwner().getWeight());
            ps.setString(11, product.getOwner().getNationality() != null ?
                    product.getOwner().getNationality().name() : null);
            ps.setString(12, ownerLogin);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                long id = rs.getLong(1);
                LOGGER.info("Product inserted. ID: " + id);
                return id;
            }
            throw new SQLException("Failed to retrieve generated ID");
        }
    }

    public boolean deleteProduct(long id) throws SQLException {
        String sql = "DELETE FROM products WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            int affected = ps.executeUpdate();
            LOGGER.info("Product deleted. ID: " + id);
            return affected > 0;
        }
    }

    public boolean updateProduct(Product product) throws SQLException {
        String sql = """
            UPDATE products SET 
                name = ?, x = ?, y = ?, price = ?, part_number = ?, 
                unit_of_measure = ?, owner_name = ?, birthday = ?, 
                height = ?, weight = ?, nationality = ?
            WHERE id = ?
        """;

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, product.getName());
            ps.setDouble(2, product.getCoordinates().getX());
            ps.setFloat(3, product.getCoordinates().getY());
            ps.setLong(4, product.getPrice());
            ps.setString(5, product.getPartNumber());
            ps.setString(6, product.getUnitOfMeasure() != null ? product.getUnitOfMeasure().name() : null);
            ps.setString(7, product.getOwner().getName());
            ps.setDate(8, Date.valueOf(product.getOwner().getBirthday()));
            ps.setLong(9, product.getOwner().getHeight());
            ps.setObject(10, product.getOwner().getWeight());
            ps.setString(11, product.getOwner().getNationality() != null ?
                    product.getOwner().getNationality().name() : null);
            ps.setLong(12, product.getId());

            int affected = ps.executeUpdate();
            LOGGER.info("Product updated. ID: " + product.getId());
            return affected > 0;
        }
    }

    public List<Product> loadAllProducts() throws SQLException {
        String sql = "SELECT * FROM products ORDER BY id";
        List<Product> products = new ArrayList<>();

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Product product = new Product();
                product.setId(rs.getLong("id"));
                product.setName(rs.getString("name"));

                Coordinates coords = new Coordinates();
                coords.setX(rs.getDouble("x"));
                coords.setY(rs.getFloat("y"));
                product.setCoordinates(coords);

                product.setPrice(rs.getLong("price"));
                product.setPartNumber(rs.getString("part_number"));

                String uom = rs.getString("unit_of_measure");
                if (uom != null) {
                    product.setUnitOfMeasure(UnitOfMeasure.valueOf(uom));
                }

                Person owner = new Person();
                owner.setName(rs.getString("owner_name"));
                owner.setBirthday(rs.getDate("birthday").toLocalDate());
                owner.setHeight(rs.getLong("height"));
                Long weight = (Long) rs.getObject("weight");
                if (weight != null) owner.setWeight(weight);
                String nat = rs.getString("nationality");
                if (nat != null) owner.setNationality(Country.valueOf(nat));
                product.setOwner(owner);

                products.add(product);
            }
        }

        LOGGER.info("Loaded " + products.size() + " products from DB");
        return products;
    }

    public boolean isOwner(long productId, String login) throws SQLException {
        String sql = "SELECT created_by FROM products WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, productId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("created_by").equals(login);
            }
            return false;
        }
    }
}