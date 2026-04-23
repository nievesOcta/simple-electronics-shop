package com.electronicsshop.ui;

import com.electronicsshop.dao.ComponentDAO;
import com.electronicsshop.dao.SaleDAO;
import com.electronicsshop.model.Sale;
import com.electronicsshop.model.SaleItem;
import com.electronicsshop.ui.ComponentSelectorDialog.ItemResult;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

// Si lees este comentario es porque al menos te importó el proyecto, espero que te guste :3 --- IGNORAAAAAAAA ---

public class SalesPanel extends JPanel {

    private final SaleDAO saleDAO = new SaleDAO();
    private final ComponentDAO compDAO = new ComponentDAO();

    private final DefaultTableModel model;
    private final JTable table;
    private final JTextField customerField;
    private final JTextField notesField;
    private final JLabel totalLabel;

    private final List<ItemResult> items = new ArrayList<>();

    private static final DateTimeFormatter FMT =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public SalesPanel() {
        setLayout(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // Header fields
        customerField = new JTextField(20);
        notesField    = new JTextField(20);
        JPanel header = new JPanel(new GridLayout(2, 2, 4, 4));
        header.add(new JLabel("Nombre del Cliente:")); header.add(customerField);
        header.add(new JLabel("Notas:"));              header.add(notesField);

        // Items table
        model = new DefaultTableModel(new String[]{"#", "Artículo", "Cant.", "Precio Unit.", "Subtotal"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setMaxWidth(40);

        // Buttons
        JButton btnAdd    = new JButton("Agregar Artículo");
        JButton btnRemove = new JButton("Eliminar");
        totalLabel = new JLabel("Total:  $0.00");
        totalLabel.setFont(totalLabel.getFont().deriveFont(Font.BOLD, 14f));

        JButton btnComplete = new JButton("Completar Venta e Imprimir Recibo");
        btnComplete.setBackground(new Color(70, 130, 180));
        btnComplete.setForeground(Color.WHITE);
        btnComplete.setOpaque(true);

        JPanel itemBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        itemBtns.add(btnAdd); itemBtns.add(btnRemove);

        JPanel southRow = new JPanel(new BorderLayout(8, 0));
        southRow.add(totalLabel, BorderLayout.WEST);
        southRow.add(btnComplete, BorderLayout.EAST);

        JPanel south = new JPanel(new BorderLayout(4, 4));
        south.add(itemBtns, BorderLayout.NORTH);
        south.add(southRow, BorderLayout.SOUTH);

        add(header, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);

        // Events
        btnAdd.addActionListener(e -> {
            ComponentSelectorDialog dlg = new ComponentSelectorDialog(getParentFrame());
            dlg.setVisible(true);
            ItemResult r = dlg.getResult();
            if (r != null) { items.add(r); refreshTable(); }
        });
        btnRemove.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) return;
            items.remove(row);
            refreshTable();
        });
        btnComplete.addActionListener(e -> completeSale());
    }

    private void completeSale() {
        if (items.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Agregue al menos un artículo antes de completar la venta.");
            return;
        }
        double total = items.stream().mapToDouble(i -> i.unitPrice * i.quantity).sum();
        String date = LocalDateTime.now().format(FMT);
        String customer = customerField.getText().trim();

        Sale sale = new Sale(customer, date, total, notesField.getText().trim());
        int saleId = saleDAO.insert(sale);

        List<String[]> receiptRows = new ArrayList<>();
        for (ItemResult ir : items) {
            SaleItem si = new SaleItem(saleId, ir.componentId, ir.itemName, ir.quantity, ir.unitPrice);
            saleDAO.addItem(si);
            if (ir.componentId != null) compDAO.adjustStock(ir.componentId, -ir.quantity);
            receiptRows.add(new String[]{
                ir.itemName, String.valueOf(ir.quantity),
                String.format("$%.2f", ir.unitPrice),
                String.format("$%.2f", ir.unitPrice * ir.quantity)
            });
        }

        String receipt = ReceiptGenerator.buildSaleReceipt(saleId, customer, date, receiptRows, total,
            notesField.getText().trim());
        new ReceiptDialog(getParentFrame(), "Recibo de Venta - S-" + String.format("%04d", saleId), receipt)
            .setVisible(true);

        // Reset form
        items.clear();
        customerField.setText("");
        notesField.setText("");
        refreshTable();
    }

    private void refreshTable() {
        model.setRowCount(0);
        double total = 0;
        int i = 1;
        for (ItemResult ir : items) {
            double sub = ir.unitPrice * ir.quantity;
            total += sub;
            model.addRow(new Object[]{i++, ir.itemName, ir.quantity,
                String.format("$%.2f", ir.unitPrice), String.format("$%.2f", sub)});
        }
        totalLabel.setText(String.format("Total:  $%.2f", total));
    }

    private JFrame getParentFrame() {
        return (JFrame) SwingUtilities.getWindowAncestor(this);
    }
}
