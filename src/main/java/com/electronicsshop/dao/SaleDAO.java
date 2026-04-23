package com.electronicsshop.dao;

import com.electronicsshop.db.DatabaseManager;
import com.electronicsshop.model.Sale;
import com.electronicsshop.model.SaleItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SaleDAO {
    private final Connection conn;

    public SaleDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    public List<Sale> getAll() {
        List<Sale> list = new ArrayList<>();
        try (Statement s = conn.createStatement();
             ResultSet rs = s.executeQuery("SELECT * FROM sales ORDER BY sale_date DESC")) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public Sale getById(int id) {
        try (PreparedStatement s = conn.prepareStatement("SELECT * FROM sales WHERE id=?")) {
            s.setInt(1, id);
            ResultSet rs = s.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public int insert(Sale sale) {
        String sql = "INSERT INTO sales (customer_name, sale_date, total_amount, notes) VALUES (?,?,?,?)";
        try (PreparedStatement s = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            s.setString(1, sale.customerName);
            s.setString(2, sale.saleDate);
            s.setDouble(3, sale.totalAmount);
            s.setString(4, sale.notes);
            s.executeUpdate();
            ResultSet keys = s.getGeneratedKeys();
            if (keys.next()) return keys.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    public void addItem(SaleItem item) {
        String sql = "INSERT INTO sale_items (sale_id, component_id, item_name, quantity, unit_price) VALUES (?,?,?,?,?)";
        try (PreparedStatement s = conn.prepareStatement(sql)) {
            s.setInt(1, item.saleId);
            if (item.componentId != null) s.setInt(2, item.componentId);
            else s.setNull(2, Types.INTEGER);
            s.setString(3, item.itemName);
            s.setInt(4, item.quantity);
            s.setDouble(5, item.unitPrice);
            s.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public List<SaleItem> getItems(int saleId) {
        List<SaleItem> list = new ArrayList<>();
        try (PreparedStatement s = conn.prepareStatement(
                "SELECT * FROM sale_items WHERE sale_id=?")) {
            s.setInt(1, saleId);
            ResultSet rs = s.executeQuery();
            while (rs.next()) {
                SaleItem item = new SaleItem();
                item.id = rs.getInt("id");
                item.saleId = rs.getInt("sale_id");
                int cid = rs.getInt("component_id");
                item.componentId = rs.wasNull() ? null : cid;
                item.itemName = rs.getString("item_name");
                item.quantity = rs.getInt("quantity");
                item.unitPrice = rs.getDouble("unit_price");
                list.add(item);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    private Sale mapRow(ResultSet rs) throws SQLException {
        Sale s = new Sale();
        s.id = rs.getInt("id");
        s.customerName = rs.getString("customer_name");
        s.saleDate = rs.getString("sale_date");
        s.totalAmount = rs.getDouble("total_amount");
        s.notes = rs.getString("notes");
        return s;
    }
}
