package com.electronicsshop;

import com.electronicsshop.db.DatabaseManager;
import com.electronicsshop.db.DataSeeder;
import com.electronicsshop.ui.MainFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Inicia la DB y la conexión
        DatabaseManager db = DatabaseManager.getInstance();

        for (String arg : args) {
            if ("--seed".equals(arg)) {
                try {
                    DataSeeder.seed(db.getConnection());
                } catch (Exception e) {
                    System.err.println("[Seeder] Error al poblar la base de datos: " + e.getMessage());
                    e.printStackTrace();
                }
                break;
            }
        }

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
