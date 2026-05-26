package vanhauluonsuy.neyuOrder.database.impl;

import org.bukkit.inventory.ItemStack;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;
import org.yaml.snakeyaml.external.biz.base64Coder.Base64Coder;
import vanhauluonsuy.neyuOrder.core.CurrencyType;
import vanhauluonsuy.neyuOrder.core.Order;
import vanhauluonsuy.neyuOrder.core.OrderStatus;
import vanhauluonsuy.neyuOrder.database.DatabaseManager;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import java.util.logging.Logger;

public class SQLiteDatabase implements DatabaseManager {
    private final File file;
    private final Logger logger;
    private Connection connection;

    public SQLiteDatabase(File file, Logger logger) {
        this.file = file;
        this.logger = logger;
    }

    @Override
    public CompletableFuture<Void> connect() {
        return CompletableFuture.runAsync(() -> {
            try {
                if (connection != null && !connection.isClosed()) return;
                Class.forName("org.sqlite.JDBC");
                connection = DriverManager.getConnection("jdbc:sqlite:" + file.getAbsolutePath());
                createTables();
            } catch (Exception e) {
                logger.log(Level.SEVERE, "Could not connect to SQLite database", e);
            }
        });
    }

    private void createTables() throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute("CREATE TABLE IF NOT EXISTS orders (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "owner TEXT NOT NULL," +
                    "item TEXT NOT NULL," +
                    "amount INTEGER NOT NULL," +
                    "price REAL NOT NULL," +
                    "currency TEXT NOT NULL," +
                    "created_at BIGINT NOT NULL," +
                    "expire_at BIGINT NOT NULL," +
                    "status TEXT NOT NULL," +
                    "received INTEGER DEFAULT 0," +
                    "paid REAL DEFAULT 0" +
                    ")");
        }
    }

    @Override
    public void disconnect() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error closing SQLite connection", e);
        }
    }

    @Override
    public CompletableFuture<Integer> saveOrder(Order order) {
        return CompletableFuture.supplyAsync(() -> {
            String query = "INSERT INTO orders (owner, item, amount, price, currency, created_at, expire_at, status, received, paid) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, order.getOwner().toString());
                ps.setString(2, serializeItem(order.getItem()));
                ps.setInt(3, order.getAmount());
                ps.setDouble(4, order.getPrice());
                ps.setString(5, order.getCurrency().name());
                ps.setLong(6, order.getCreatedAt());
                ps.setLong(7, order.getExpireAt());
                ps.setString(8, order.getStatus().name());
                ps.setInt(9, order.getReceived());
                ps.setDouble(10, order.getPaid());
                ps.executeUpdate();
                
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) return rs.getInt(1);
                }
            } catch (SQLException e) {
                logger.log(Level.SEVERE, "Error saving order", e);
            }
            return -1;
        });
    }

    @Override
    public CompletableFuture<Void> updateOrder(Order order) {
        return CompletableFuture.runAsync(() -> {
            String query = "UPDATE orders SET amount = ?, status = ?, received = ?, paid = ? WHERE id = ?";
            try (PreparedStatement ps = connection.prepareStatement(query)) {
                ps.setInt(1, order.getAmount());
                ps.setString(2, order.getStatus().name());
                ps.setInt(3, order.getReceived());
                ps.setDouble(4, order.getPaid());
                ps.setInt(5, order.getId());
                ps.executeUpdate();
            } catch (SQLException e) {
                logger.log(Level.SEVERE, "Error updating order", e);
            }
        });
    }

    @Override
    public CompletableFuture<List<Order>> loadOrders() {
        return CompletableFuture.supplyAsync(() -> {
            List<Order> orders = new ArrayList<>();
            String query = "SELECT * FROM orders";
            try (Statement statement = connection.createStatement();
                 ResultSet rs = statement.executeQuery(query)) {
                while (rs.next()) {
                    Order order = new Order(
                            rs.getInt("id"),
                            UUID.fromString(rs.getString("owner")),
                            deserializeItem(rs.getString("item")),
                            rs.getInt("amount"),
                            rs.getDouble("price"),
                            CurrencyType.valueOf(rs.getString("currency")),
                            rs.getLong("created_at"),
                            rs.getLong("expire_at"),
                            OrderStatus.valueOf(rs.getString("status"))
                    );
                    order.setReceived(rs.getInt("received"));
                    order.setPaid(rs.getDouble("paid"));
                    orders.add(order);
                }
            } catch (SQLException e) {
                logger.log(Level.SEVERE, "Error loading orders", e);
            }
            return orders;
        });
    }

    @Override
    public CompletableFuture<Void> deleteOrder(int orderId) {
        return CompletableFuture.runAsync(() -> {
            String query = "DELETE FROM orders WHERE id = ?";
            try (PreparedStatement ps = connection.prepareStatement(query)) {
                ps.setInt(1, orderId);
                ps.executeUpdate();
            } catch (SQLException e) {
                logger.log(Level.SEVERE, "Error deleting order", e);
            }
        });
    }

    private String serializeItem(ItemStack item) {
        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            BukkitObjectOutputStream dataOutput = new BukkitObjectOutputStream(outputStream);
            dataOutput.writeObject(item);
            dataOutput.close();
            return Base64Coder.encodeLines(outputStream.toByteArray());
        } catch (Exception e) {
            throw new IllegalStateException("Unable to save item stacks.", e);
        }
    }

    private ItemStack deserializeItem(String data) {
        try {
            ByteArrayInputStream inputStream = new ByteArrayInputStream(Base64Coder.decodeLines(data));
            BukkitObjectInputStream dataInput = new BukkitObjectInputStream(inputStream);
            ItemStack item = (ItemStack) dataInput.readObject();
            dataInput.close();
            return item;
        } catch (Exception e) {
            throw new IllegalStateException("Unable to decode item stacks.", e);
        }
    }
}
