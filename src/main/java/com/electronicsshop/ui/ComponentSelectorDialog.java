package com.electronicsshop.ui;

import com.electronicsshop.dao.ComponentDAO;
import com.electronicsshop.model.Component;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Diálogo del modal para seleccionar un componente del inventario o agregar un artículo personalizado.
 * Resultado disponible mediante getResult() después de cerrar el diálogo.
 */
public class ComponentSelectorDialog extends JDialog {

    public static class ItemResult {
        public final Integer componentId;
        public final String itemName;
        public final double unitPrice;
        public final int quantity;

        ItemResult(Integer componentId, String itemName, double unitPrice, int quantity) {
            this.componentId = componentId;
            this.itemName = itemName;
            this.unitPrice = unitPrice;
            this.quantity = quantity;
        }
    }

    private ItemResult result;
    private final ComponentDAO dao = new ComponentDAO();

    private final JTable table;
    private final DefaultTableModel tableModel;
    private final JTextField searchField;
    private final JSpinner qtySpinner;
    private final JTextField customNameField;
    private final JTextField customPriceField;
    private final JTabbedPane tabs;

    public ComponentSelectorDialog(JFrame parent) {
        super(parent, "Agregar Artículo", true);
        setLayout(new BorderLayout(6, 6));

        // --- Inventory tab ---
        searchField = new JTextField(20);
        JButton searchBtn = new JButton("Buscar");

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
        searchRow.add(new JLabel("Buscar:"));
        searchRow.add(searchField);
        searchRow.add(searchBtn);

        tableModel = new DefaultTableModel(new String[]{"ID", "Nombre", "Categoría", "Precio", "Stock"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(3).setMaxWidth(80);
        table.getColumnModel().getColumn(4).setMaxWidth(70);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(480, 220));

        JPanel invPanel = new JPanel(new BorderLayout(4, 4));
        invPanel.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        invPanel.add(searchRow, BorderLayout.NORTH);
        invPanel.add(scroll, BorderLayout.CENTER);

        // --- Custom tab ---
        customNameField = new JTextField(24);
        customPriceField = new JTextField("0.00", 10);

        JPanel customPanel = new JPanel(new GridBagLayout());
        customPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(4, 4, 4, 4);
        gc.anchor = GridBagConstraints.WEST;

        gc.gridx = 0; gc.gridy = 0; customPanel.add(new JLabel("Nombre del Artículo:"), gc);
        gc.gridx = 1; customPanel.add(customNameField, gc);
        gc.gridx = 0; gc.gridy = 1; customPanel.add(new JLabel("Precio Unit. ($):"), gc);
        gc.gridx = 1; customPanel.add(customPriceField, gc);

        tabs = new JTabbedPane();
        tabs.addTab("Del Inventario", invPanel);
        tabs.addTab("Artículo Personalizado", customPanel);

        // --- Quantity ---
        qtySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 99999, 1));
        JPanel qtyRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
        qtyRow.add(new JLabel("Cantidad:"));
        qtyRow.add(qtySpinner);

        // --- Buttons ---
        JButton btnAdd = new JButton("Agregar");
        JButton btnCancel = new JButton("Cancelar");
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 4));
        btnPanel.add(btnCancel);
        btnPanel.add(btnAdd);

        JPanel south = new JPanel(new BorderLayout());
        south.add(qtyRow, BorderLayout.WEST);
        south.add(btnPanel, BorderLayout.EAST);

        add(tabs, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);

        // Eventos Wire
        Runnable loadAll = () -> loadComponents(dao.getAll());
        loadAll.run();
        searchBtn.addActionListener(e -> {
            String q = searchField.getText().trim();
            loadComponents(q.isEmpty() ? dao.getAll() : dao.search(q));
        });
        searchField.addActionListener(e -> searchBtn.doClick());

        btnCancel.addActionListener(e -> dispose());
        btnAdd.addActionListener(e -> handleAdd());
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) handleAdd();
            }
        });

        pack();
        setLocationRelativeTo(parent);
    }

    private void loadComponents(List<Component> components) {
        tableModel.setRowCount(0);
        for (Component c : components) {
            tableModel.addRow(new Object[]{
                c.id, c.name, c.category,
                String.format("$%.2f", c.price),
                c.stockQuantity
            });
        }
    }

    private void handleAdd() {
        int qty = (Integer) qtySpinner.getValue();
        if (tabs.getSelectedIndex() == 0) {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Seleccione un componente de la tabla.");
                return;
            }
            int id = (Integer) tableModel.getValueAt(row, 0);
            Component c = dao.getById(id);
            if (c == null) return;
            result = new ItemResult(c.id, c.name, c.price, qty);
        } else {
            String name = customNameField.getText().trim();
            String priceText = customPriceField.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Ingrese el nombre del artículo.");
                return;
            }
            double price;
            try {
                price = Double.parseDouble(priceText);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Valor de precio inválido.");
                return;
            }
            result = new ItemResult(null, name, price, qty);
        }
        dispose();
    }

    public ItemResult getResult() {
        return result;
    }
}
