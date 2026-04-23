package com.electronicsshop.dao;

import com.electronicsshop.db.DatabaseManager;
import com.electronicsshop.model.Component;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ComponentDAO {
    private final Connection conn;

    public ComponentDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    public List<Component> getAll() {
        List<Component> list = new ArrayList<>();
        try (Statement s = conn.createStatement();
             ResultSet rs = s.executeQuery("SELECT * FROM components ORDER BY name COLLATE NOCASE")) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Component> search(String query) {
        List<Component> list = new ArrayList<>();
        String sql = "SELECT * FROM components WHERE name LIKE ? OR category LIKE ? OR description LIKE ? ORDER BY name COLLATE NOCASE";
        try (PreparedStatement s = conn.prepareStatement(sql)) {
            String p = "%" + query + "%";
            s.setString(1, p); s.setString(2, p); s.setString(3, p);
            ResultSet rs = s.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public Component getById(int id) {
        try (PreparedStatement s = conn.prepareStatement("SELECT * FROM components WHERE id=?")) {
            s.setInt(1, id);
            ResultSet rs = s.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public int insert(Component c) {
        String sql = "INSERT INTO components (name, category, description, price, stock_quantity) VALUES (?,?,?,?,?)";
        try (PreparedStatement s = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            s.setString(1, c.name);
            s.setString(2, c.category);
            s.setString(3, c.description);
            s.setDouble(4, c.price);
            s.setInt(5, c.stockQuantity);
            s.executeUpdate();
            ResultSet keys = s.getGeneratedKeys();
            if (keys.next()) return keys.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    public void update(Component c) {
        String sql = "UPDATE components SET name=?, category=?, description=?, price=?, stock_quantity=? WHERE id=?";
        try (PreparedStatement s = conn.prepareStatement(sql)) {
            s.setString(1, c.name);
            s.setString(2, c.category);
            s.setString(3, c.description);
            s.setDouble(4, c.price);
            s.setInt(5, c.stockQuantity);
            s.setInt(6, c.id);
            s.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void delete(int id) {
        try (PreparedStatement s = conn.prepareStatement("DELETE FROM components WHERE id=?")) {
            s.setInt(1, id);
            s.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void adjustStock(int id, int delta) {
        try (PreparedStatement s = conn.prepareStatement(
                "UPDATE components SET stock_quantity = stock_quantity + ? WHERE id=?")) {
            s.setInt(1, delta);
            s.setInt(2, id);
            s.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private Component mapRow(ResultSet rs) throws SQLException {
        return new Component(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getString("category"),
            rs.getString("description"),
            rs.getDouble("price"),
            rs.getInt("stock_quantity")
        );
    }
}
