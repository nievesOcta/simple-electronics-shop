package com.electronicsshop.ui;

import javax.swing.*;
import java.awt.*;

public class ReceiptDialog extends JDialog {

    public ReceiptDialog(JFrame parent, String title, String content) {
        super(parent, title, true);
        setLayout(new BorderLayout(8, 8));

        JTextArea area = new JTextArea(content);
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        area.setBackground(Color.WHITE);
        area.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(560, 420));

        JButton btnClose = new JButton("Cerrar");
        btnClose.addActionListener(e -> dispose());

        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        south.add(btnClose);

        add(scroll, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);

        pack();
        setResizable(true);
        setLocationRelativeTo(parent);
    }
}
