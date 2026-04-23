package com.electronicsshop.dao;

import com.electronicsshop.db.DatabaseManager;
import com.electronicsshop.model.Quotation;
import com.electronicsshop.model.QuotationItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class QuotationDAO {
    private final Connection conn;

    public QuotationDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    public List<Quotation> getAll() {
        List<Quotation> list = new ArrayList<>();
        try (Statement s = conn.createStatement();
             ResultSet rs = s.executeQuery("SELECT * FROM quotations ORDER BY created_date DESC")) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public Quotation getById(int id) {
        try (PreparedStatement s = conn.prepareStatement("SELECT * FROM quotations WHERE id=?")) {
            s.setInt(1, id);
            ResultSet rs = s.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public int insert(Quotation q) {
        String sql = "INSERT INTO quotations (customer_name, description, status, created_date) VALUES (?,?,?,?)";
        try (PreparedStatement s = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            s.setString(1, q.customerName);
            s.setString(2, q.description);
            s.setString(3, q.status);
            s.setString(4, q.createdDate);
            s.executeUpdate();
            ResultSet keys = s.getGeneratedKeys();
            if (keys.next()) return keys.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    public void update(Quotation q) {
        String sql = "UPDATE quotations SET customer_name=?, description=?, status=? WHERE id=?";
        try (PreparedStatement s = conn.prepareStatement(sql)) {
            s.setString(1, q.customerName);
            s.setString(2, q.description);
            s.setString(3, q.status);
            s.setInt(4, q.id);
            s.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void delete(int id) {
        try (PreparedStatement s = conn.prepareStatement("DELETE FROM quotation_items WHERE quotation_id=?")) {
            s.setInt(1, id);
            s.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
        try (PreparedStatement s = conn.prepareStatement("DELETE FROM quotations WHERE id=?")) {
            s.setInt(1, id);
            s.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public List<QuotationItem> getItems(int quotationId) {
        List<QuotationItem> list = new ArrayList<>();
        try (PreparedStatement s = conn.prepareStatement(
                "SELECT * FROM quotation_items WHERE quotation_id=?")) {
            s.setInt(1, quotationId);
            ResultSet rs = s.executeQuery();
            while (rs.next()) list.add(mapItemRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public int addItem(QuotationItem item) {
        String sql = "INSERT INTO quotation_items (quotation_id, component_id, item_name, quantity, unit_price) VALUES (?,?,?,?,?)";
        try (PreparedStatement s = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            s.setInt(1, item.quotationId);
            if (item.componentId != null) s.setInt(2, item.componentId);
            else s.setNull(2, Types.INTEGER);
            s.setString(3, item.itemName);
            s.setInt(4, item.quantity);
            s.setDouble(5, item.unitPrice);
            s.executeUpdate();
            ResultSet keys = s.getGeneratedKeys();
            if (keys.next()) return keys.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    public void removeItem(int itemId) {
        try (PreparedStatement s = conn.prepareStatement("DELETE FROM quotation_items WHERE id=?")) {
            s.setInt(1, itemId);
            s.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public double getTotal(int quotationId) {
        try (PreparedStatement s = conn.prepareStatement(
                "SELECT COALESCE(SUM(quantity * unit_price), 0) FROM quotation_items WHERE quotation_id=?")) {
            s.setInt(1, quotationId);
            ResultSet rs = s.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    private Quotation mapRow(ResultSet rs) throws SQLException {
        return new Quotation(
            rs.getInt("id"),
            rs.getString("customer_name"),
            rs.getString("description"),
            rs.getString("status"),
            rs.getString("created_date")
        );
    }

    private QuotationItem mapItemRow(ResultSet rs) throws SQLException {
        QuotationItem item = new QuotationItem();
        item.id = rs.getInt("id");
        item.quotationId = rs.getInt("quotation_id");
        int cid = rs.getInt("component_id");
        item.componentId = rs.wasNull() ? null : cid;
        item.itemName = rs.getString("item_name");
        item.quantity = rs.getInt("quantity");
        item.unitPrice = rs.getDouble("unit_price");
        return item;
    }
}
