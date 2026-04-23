package com.electronicsshop.ui;

import com.electronicsshop.dao.QuotationDAO;
import com.electronicsshop.dao.SaleDAO;
import com.electronicsshop.model.Quotation;
import com.electronicsshop.model.QuotationItem;
import com.electronicsshop.model.Sale;
import com.electronicsshop.model.SaleItem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class HistoryPanel extends JPanel {

    private final SaleDAO saleDAO = new SaleDAO();
    private final QuotationDAO quotDAO = new QuotationDAO();

    private final DefaultTableModel model;
    private final JTable table;

    // "S:<id>" or "Q:<id>" para cada fila
    private final List<String> rowRefs = new ArrayList<>();

    public HistoryPanel() {
        setLayout(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        model = new DefaultTableModel(new String[]{"Ref #", "Tipo", "Cliente", "Fecha", "Total ($)"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setMaxWidth(80);
        table.getColumnModel().getColumn(1).setMaxWidth(120);
        table.getColumnModel().getColumn(4).setMaxWidth(100);

        JButton btnView    = new JButton("Ver Recibo");
        JButton btnRefresh = new JButton("Actualizar");
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        btns.add(btnView); btns.add(btnRefresh);

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(btns, BorderLayout.SOUTH);

        btnView.addActionListener(e -> viewSelected());
        btnRefresh.addActionListener(e -> loadData());
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) viewSelected();
            }
        });

        loadData();
    }

    public void refresh() { loadData(); }

    private void loadData() {
        model.setRowCount(0);
        rowRefs.clear();

        for (Sale s : saleDAO.getAll()) {
            model.addRow(new Object[]{
                "S-" + String.format("%04d", s.id), "Venta",
                s.customerName,
                s.saleDate.length() > 10 ? s.saleDate.substring(0, 10) : s.saleDate,
                String.format("%.2f", s.totalAmount)
            });
            rowRefs.add("S:" + s.id);
        }
        for (Quotation q : quotDAO.getAll()) {
            model.addRow(new Object[]{
                "Q-" + String.format("%04d", q.id),
                "Cot./" + q.status,
                q.customerName,
                q.createdDate.length() > 10 ? q.createdDate.substring(0, 10) : q.createdDate,
                String.format("%.2f", quotDAO.getTotal(q.id))
            });
            rowRefs.add("Q:" + q.id);
        }
    }

    private void viewSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Seleccione una fila para ver."); return; }
        String ref = rowRefs.get(row);
        String receipt;
        String title;

        if (ref.startsWith("S:")) {
            int id = Integer.parseInt(ref.substring(2));
            Sale s = saleDAO.getById(id);
            List<SaleItem> items = saleDAO.getItems(id);
            List<String[]> rows = new ArrayList<>();
            for (SaleItem it : items)
                rows.add(new String[]{it.itemName, String.valueOf(it.quantity),
                    String.format("$%.2f", it.unitPrice),
                    String.format("$%.2f", it.getSubtotal())});
            receipt = ReceiptGenerator.buildSaleReceipt(id, s.customerName, s.saleDate, rows, s.totalAmount, s.notes);
            title = "Recibo de Venta - S-" + String.format("%04d", id);
        } else {
            int id = Integer.parseInt(ref.substring(2));
            Quotation q = quotDAO.getById(id);
            List<QuotationItem> items = quotDAO.getItems(id);
            double total = quotDAO.getTotal(id);
            List<String[]> rows = new ArrayList<>();
            for (QuotationItem it : items)
                rows.add(new String[]{it.itemName, String.valueOf(it.quantity),
                    String.format("$%.2f", it.unitPrice),
                    String.format("$%.2f", it.getSubtotal())});
            receipt = ReceiptGenerator.buildQuotationReceipt(id, q.customerName, q.createdDate, rows, total, q.description);
            title = "Cotización Q-" + String.format("%04d", id);
        }
        new ReceiptDialog(getParentFrame(), title, receipt).setVisible(true);
    }

    private JFrame getParentFrame() {
        return (JFrame) SwingUtilities.getWindowAncestor(this);
    }
}
