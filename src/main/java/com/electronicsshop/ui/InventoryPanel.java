package com.electronicsshop.ui;

import com.electronicsshop.dao.ComponentDAO;
import com.electronicsshop.model.Component;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class InventoryPanel extends JPanel {

    private final ComponentDAO dao = new ComponentDAO();
    private final DefaultTableModel model;
    private final JTable table;
    private final JTextField searchField;

    public InventoryPanel() {
        setLayout(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // Search bar
        searchField = new JTextField(20);
        JButton btnSearch = new JButton("Buscar");
        JButton btnClear = new JButton("Limpiar");
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        top.add(new JLabel("Buscar:"));
        top.add(searchField);
        top.add(btnSearch);
        top.add(btnClear);

        // Table
        model = new DefaultTableModel(new String[]{"ID", "Nombre", "Categoría", "Descripción", "Precio ($)", "Stock"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(4).setMaxWidth(90);
        table.getColumnModel().getColumn(5).setMaxWidth(70);

        // Buttons
        JButton btnAdd  = new JButton("Agregar Componente");
        JButton btnEdit = new JButton("Editar");
        JButton btnDel  = new JButton("Eliminar");
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        btns.add(btnAdd); btns.add(btnEdit); btns.add(btnDel);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(btns, BorderLayout.SOUTH);

        // Events
        btnSearch.addActionListener(e -> loadData(searchField.getText().trim()));
        btnClear.addActionListener(e -> { searchField.setText(""); loadData(""); });
        searchField.addActionListener(e -> btnSearch.doClick());
        btnAdd.addActionListener(e -> showDialog(null));
        btnEdit.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Seleccione un componente para editar."); return; }
            showDialog(dao.getById((Integer) model.getValueAt(row, 0)));
        });
        btnDel.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Seleccione un componente para eliminar."); return; }
            int id = (Integer) model.getValueAt(row, 0);
            String name = (String) model.getValueAt(row, 1);
            int confirm = JOptionPane.showConfirmDialog(this,
                "¿Eliminar \"" + name + "\"?", "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) { dao.delete(id); loadData(""); }
        });

        loadData("");
    }

    public void refresh() { loadData(searchField.getText().trim()); }

    private void loadData(String query) {
        model.setRowCount(0);
        List<Component> list = query.isEmpty() ? dao.getAll() : dao.search(query);
        for (Component c : list) {
            model.addRow(new Object[]{c.id, c.name, c.category, c.description,
                String.format("%.2f", c.price), c.stockQuantity});
        }
    }

    private void showDialog(Component existing) {
        boolean isNew = (existing == null);
        JTextField fName  = new JTextField(existing == null ? "" : existing.name, 20);
        JTextField fCat   = new JTextField(existing == null ? "" : existing.category, 20);
        JTextField fDesc  = new JTextField(existing == null ? "" : existing.description, 20);
        JTextField fPrice = new JTextField(existing == null ? "0.00" : String.format("%.2f", existing.price), 10);
        JSpinner   fStock = new JSpinner(new SpinnerNumberModel(
            existing == null ? 0 : existing.stockQuantity, 0, Integer.MAX_VALUE, 1));

        JPanel form = new JPanel(new GridLayout(5, 2, 4, 4));
        form.add(new JLabel("Nombre *:")); form.add(fName);
        form.add(new JLabel("Categoría:")); form.add(fCat);
        form.add(new JLabel("Descripción:")); form.add(fDesc);
        form.add(new JLabel("Precio ($) *:")); form.add(fPrice);
        form.add(new JLabel("Stock:")); form.add(fStock);

        String title = isNew ? "Agregar Componente" : "Editar Componente";
        int result = JOptionPane.showConfirmDialog(this, form, title, JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) return;

        String name = fName.getText().trim();
        if (name.isEmpty()) { JOptionPane.showMessageDialog(this, "El nombre es obligatorio."); return; }
        double price;
        try { price = Double.parseDouble(fPrice.getText().trim()); }
        catch (NumberFormatException ex) { JOptionPane.showMessageDialog(this, "Precio inválido."); return; }

        Component c = isNew ? new Component() : existing;
        c.name = name;
        c.category = fCat.getText().trim();
        c.description = fDesc.getText().trim();
        c.price = price;
        c.stockQuantity = (Integer) fStock.getValue();

        if (isNew) dao.insert(c); else dao.update(c);
        loadData("");
    }
}
