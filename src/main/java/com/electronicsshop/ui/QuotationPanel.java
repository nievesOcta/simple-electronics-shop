package com.electronicsshop.ui;

import com.electronicsshop.dao.QuotationDAO;
import com.electronicsshop.model.Quotation;
import com.electronicsshop.model.QuotationItem;
import com.electronicsshop.ui.ComponentSelectorDialog.ItemResult;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class QuotationPanel extends JPanel {

    private final QuotationDAO dao = new QuotationDAO();

    private final DefaultTableModel quotModel;
    private final JTable quotTable;
    private final DefaultTableModel itemModel;
    private final JTable itemTable;
    private final JLabel totalLabel;
    private final JLabel statusLabel;

    private int selectedQuotId = -1;

    private static final DateTimeFormatter FMT =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public QuotationPanel() {
        setLayout(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // Izquierda: lista de cotizaciones
        quotModel = new DefaultTableModel(new String[]{"ID", "Cliente", "Estado", "Fecha"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        quotTable = new JTable(quotModel);
        quotTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        quotTable.getColumnModel().getColumn(0).setMaxWidth(45);
        quotTable.getColumnModel().getColumn(2).setMaxWidth(90);

        JButton btnNew = new JButton("Nueva Cotización");
        JButton btnDel = new JButton("Eliminar");
        JPanel leftBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        leftBtns.add(btnNew); leftBtns.add(btnDel);

        JPanel leftPanel = new JPanel(new BorderLayout(4, 4));
        leftPanel.add(new JLabel("Cotizaciones:"), BorderLayout.NORTH);
        leftPanel.add(new JScrollPane(quotTable), BorderLayout.CENTER);
        leftPanel.add(leftBtns, BorderLayout.SOUTH);

        // Derecha: detalles de la cotización seleccionada
        itemModel = new DefaultTableModel(new String[]{"#", "Artículo", "Cant.", "Precio Unit.", "Subtotal"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        itemTable = new JTable(itemModel);
        itemTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        itemTable.getColumnModel().getColumn(0).setMaxWidth(40);

        statusLabel = new JLabel("Ninguna cotización seleccionada");
        statusLabel.setFont(statusLabel.getFont().deriveFont(Font.ITALIC));

        totalLabel = new JLabel("Total:  $0.00");
        totalLabel.setFont(totalLabel.getFont().deriveFont(Font.BOLD, 14f));

        JButton btnAddItem = new JButton("Agregar Artículo");
        JButton btnRemItem = new JButton("Eliminar Artículo");
        JButton btnReceipt = new JButton("Generar Recibo");
        btnReceipt.setBackground(new Color(70, 130, 180));
        btnReceipt.setForeground(Color.WHITE);
        btnReceipt.setOpaque(true);

        JPanel rightBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        rightBtns.add(btnAddItem); rightBtns.add(btnRemItem); rightBtns.add(btnReceipt);

        JPanel rightSouth = new JPanel(new BorderLayout());
        rightSouth.add(totalLabel, BorderLayout.WEST);
        rightSouth.add(rightBtns, BorderLayout.EAST);

        JPanel rightPanel = new JPanel(new BorderLayout(4, 4));
        rightPanel.add(statusLabel, BorderLayout.NORTH);
        rightPanel.add(new JScrollPane(itemTable), BorderLayout.CENTER);
        rightPanel.add(rightSouth, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        split.setDividerLocation(280);
        add(split, BorderLayout.CENTER);

        // Eventps
        quotTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) selectQuotation();
        });
        btnNew.addActionListener(e -> createQuotation());
        btnDel.addActionListener(e -> deleteQuotation());
        btnAddItem.addActionListener(e -> addItem());
        btnRemItem.addActionListener(e -> removeItem());
        btnReceipt.addActionListener(e -> generateReceipt());

        loadQuotations();
    }

    public void refresh() { loadQuotations(); }

    private void loadQuotations() {
        quotModel.setRowCount(0);
        for (Quotation q : dao.getAll()) {
            quotModel.addRow(new Object[]{q.id, q.customerName, q.status,
                q.createdDate.length() > 10 ? q.createdDate.substring(0, 10) : q.createdDate});
        }
    }

    private void selectQuotation() {
        int row = quotTable.getSelectedRow();
        if (row < 0) { selectedQuotId = -1; return; }
        selectedQuotId = (Integer) quotModel.getValueAt(row, 0);
        String customer = (String) quotModel.getValueAt(row, 1);
        String status   = (String) quotModel.getValueAt(row, 2);
        statusLabel.setText("Cliente: " + customer + "   |   Estado: " + status);
        loadItems();
    }

    private void loadItems() {
        itemModel.setRowCount(0);
        if (selectedQuotId < 0) return;
        List<QuotationItem> items = dao.getItems(selectedQuotId);
        double total = 0;
        int i = 1;
        for (QuotationItem it : items) {
            double sub = it.getSubtotal();
            total += sub;
            itemModel.addRow(new Object[]{i++, it.itemName, it.quantity,
                String.format("$%.2f", it.unitPrice), String.format("$%.2f", sub)});
        }
        totalLabel.setText(String.format("Total:  $%.2f", total));
    }

    private void createQuotation() {
        JTextField fCustomer = new JTextField(20);
        JTextField fDesc     = new JTextField(20);
        JPanel form = new JPanel(new GridLayout(2, 2, 4, 4));
        form.add(new JLabel("Nombre del Cliente *:")); form.add(fCustomer);
        form.add(new JLabel("Reparación / Notas:"));   form.add(fDesc);

        int res = JOptionPane.showConfirmDialog(this, form, "Nueva Cotización", JOptionPane.OK_CANCEL_OPTION);
        if (res != JOptionPane.OK_OPTION) return;
        String name = fCustomer.getText().trim();
        if (name.isEmpty()) { JOptionPane.showMessageDialog(this, "El nombre del cliente es obligatorio."); return; }

        Quotation q = new Quotation();
        q.customerName = name;
        q.description  = fDesc.getText().trim();
        q.status       = "BORRADOR";
        q.createdDate  = LocalDateTime.now().format(FMT);
        dao.insert(q);
        loadQuotations();
    }

    private void deleteQuotation() {
        int row = quotTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Seleccione una cotización para eliminar."); return; }
        int id = (Integer) quotModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
            "¿Eliminar la cotización y todos sus artículos?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            dao.delete(id);
            selectedQuotId = -1;
            itemModel.setRowCount(0);
            totalLabel.setText("Total:  $0.00");
            statusLabel.setText("Ninguna cotización seleccionada");
            loadQuotations();
        }
    }

    private void addItem() {
        if (selectedQuotId < 0) { JOptionPane.showMessageDialog(this, "Seleccione una cotización primero."); return; }
        ComponentSelectorDialog dlg = new ComponentSelectorDialog(getParentFrame());
        dlg.setVisible(true);
        ItemResult r = dlg.getResult();
        if (r == null) return;
        QuotationItem item = new QuotationItem(selectedQuotId, r.componentId, r.itemName, r.quantity, r.unitPrice);
        dao.addItem(item);
        loadItems();
    }

    private void removeItem() {
        int row = itemTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Seleccione un artículo para eliminar."); return; }
        List<QuotationItem> items = dao.getItems(selectedQuotId);
        dao.removeItem(items.get(row).id);
        loadItems();
    }

    private void generateReceipt() {
        if (selectedQuotId < 0) { JOptionPane.showMessageDialog(this, "Seleccione una cotización primero."); return; }
        Quotation q = dao.getById(selectedQuotId);
        List<QuotationItem> items = dao.getItems(selectedQuotId);
        if (items.isEmpty()) { JOptionPane.showMessageDialog(this, "La cotización no tiene artículos."); return; }

        double total = dao.getTotal(selectedQuotId);
        java.util.List<String[]> rows = new java.util.ArrayList<>();
        for (QuotationItem it : items) {
            rows.add(new String[]{it.itemName, String.valueOf(it.quantity),
                String.format("$%.2f", it.unitPrice),
                String.format("$%.2f", it.getSubtotal())});
        }

        String receipt = ReceiptGenerator.buildQuotationReceipt(q.id, q.customerName, q.createdDate, rows, total, q.description);
        new ReceiptDialog(getParentFrame(), "Cotización Q-" + String.format("%04d", q.id), receipt).setVisible(true);

        // Mark as finalized if it was DRAFT
        if ("BORRADOR".equals(q.status)) {
            q.status = "FINALIZADO";
            dao.update(q);
            loadQuotations();
        }
    }

    private JFrame getParentFrame() {
        return (JFrame) SwingUtilities.getWindowAncestor(this);
    }
}
