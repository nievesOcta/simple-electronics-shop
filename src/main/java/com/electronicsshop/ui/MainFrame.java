package com.electronicsshop.ui;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private final InventoryPanel inventoryPanel;
    private final SalesPanel     salesPanel;
    private final QuotationPanel quotationPanel;
    private final HistoryPanel   historyPanel;

    public MainFrame() {
        super("Administrador de Tienda de Componentes Electrónicos");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(780, 520));
        setPreferredSize(new Dimension(900, 600));

        inventoryPanel = new InventoryPanel();
        salesPanel     = new SalesPanel();
        quotationPanel = new QuotationPanel();
        historyPanel   = new HistoryPanel();

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Inventario",   inventoryPanel);
        tabs.addTab("Nueva Venta",  salesPanel);
        tabs.addTab("Cotizaciones", quotationPanel);
        tabs.addTab("Historial",    historyPanel);

        // Refresca al cambiar de pestaña, para mostrar cambios recientes
        tabs.addChangeListener(e -> {
            int i = tabs.getSelectedIndex();
            if (i == 0) inventoryPanel.refresh();
            else if (i == 2) quotationPanel.refresh();
            else if (i == 3) historyPanel.refresh();
        });

        add(tabs);
        pack();
        setLocationRelativeTo(null);
    }
}
