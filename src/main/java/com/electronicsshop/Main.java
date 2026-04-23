package com.electronicsshop;

import com.electronicsshop.db.DatabaseManager;
import com.electronicsshop.ui.MainFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Inicia la DB y la conexión
        DatabaseManager.getInstance();

        // Usa Nimbus si está disponible, sino Exception del sistema
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored2) {}
        }

        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
