import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

record Product(int id, String name, String category, BigDecimal price) {}

interface MenuStore {
    List<Product> list() throws SQLException;
    void add(String name, String category, BigDecimal price) throws SQLException;
    void delete(int id) throws SQLException;
}

class DemoStore implements MenuStore {
    private final List<Product> items = new ArrayList<>();
    private int nextId = 1;

    DemoStore() {
        add("Cappuccino", "Coffee", new BigDecimal("3.50"));
        add("Almond croissant", "Bakery", new BigDecimal("2.80"));
    }
    public List<Product> list() { return List.copyOf(items); }
    public void add(String name, String category, BigDecimal price) {
        items.add(new Product(nextId++, name, category, price));
    }
    public void delete(int id) { items.removeIf(product -> product.id() == id); }
}

class SqlStore implements MenuStore {
    private Connection connect() throws SQLException {
        return DriverManager.getConnection(System.getenv("BEAN_DB_URL"),
                System.getenv("BEAN_DB_USER"), System.getenv("BEAN_DB_PASSWORD"));
    }
    public List<Product> list() throws SQLException {
        List<Product> items = new ArrayList<>();
        String sql = "SELECT id, name, category, price FROM dbo.MenuItem ORDER BY id";
        try (Connection db = connect(); Statement query = db.createStatement();
             ResultSet rows = query.executeQuery(sql)) {
            while (rows.next()) {
                items.add(new Product(rows.getInt("id"), rows.getString("name"),
                        rows.getString("category"), rows.getBigDecimal("price")));
            }
        }
        return items;
    }
    public void add(String name, String category, BigDecimal price) throws SQLException {
        String sql = "INSERT INTO dbo.MenuItem (name, category, price) VALUES (?, ?, ?)";
        try (Connection db = connect(); PreparedStatement query = db.prepareStatement(sql)) {
            query.setString(1, name);
            query.setString(2, category);
            query.setBigDecimal(3, price);
            query.executeUpdate();
        }
    }
    public void delete(int id) throws SQLException {
        try (Connection db = connect(); PreparedStatement query =
                db.prepareStatement("DELETE FROM dbo.MenuItem WHERE id = ?")) {
            query.setInt(1, id);
            if (query.executeUpdate() == 0) throw new SQLException("Item already removed. Refresh the menu.");
        }
    }
}
