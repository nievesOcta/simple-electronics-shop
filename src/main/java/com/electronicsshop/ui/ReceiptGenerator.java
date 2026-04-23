package com.electronicsshop.ui;

import java.util.List;

public class ReceiptGenerator {
    private static final int W = 52;

    public static String buildSaleReceipt(int saleId, String customer, String date,
                                          List<String[]> items, double total, String notes) {
        return buildReceipt("S-" + String.format("%04d", saleId), customer, date, items, total, notes);
    }

    public static String buildQuotationReceipt(int quotId, String customer, String date,
                                               List<String[]> items, double total, String description) {
        StringBuilder sb = new StringBuilder(
            buildReceipt("Q-" + String.format("%04d", quotId), customer, date, items, total, null));
        if (description != null && !description.trim().isEmpty()) {
            sb.insert(sb.indexOf("\n", sb.indexOf("---")) + 1,
                "Reparación: " + description + "\n");
        }
        return sb.toString();
    }

    private static String buildReceipt(String ref, String customer, String date,
                                       List<String[]> items, double total, String notes) {
        String sep  = repeat('=', W);
        String dash = repeat('-', W);
        StringBuilder sb = new StringBuilder();

        sb.append(sep).append('\n');
        sb.append(center("TIENDA DE COMPONENTES ELECTRÓNICOS")).append('\n');
        sb.append(sep).append('\n');
        sb.append(String.format("%-14s %s%n", "No. Recibo:", ref));
        sb.append(String.format("%-14s %s%n", "Fecha:", date));
        if (customer != null && !customer.trim().isEmpty())
            sb.append(String.format("%-14s %s%n", "Cliente:", customer));
        if (notes != null && !notes.trim().isEmpty())
            sb.append(String.format("%-14s %s%n", "Notas:", notes));
        sb.append(dash).append('\n');
        sb.append(String.format("%-26s %4s  %8s  %9s%n", "Artículo", "Cant.", "Precio", "Subtotal"));
        sb.append(dash).append('\n');

        for (String[] row : items) {
            String name = row[0].length() > 26 ? row[0].substring(0, 23) + "..." : row[0];
            sb.append(String.format("%-26s %4s  %8s  %9s%n", name, row[1], row[2], row[3]));
        }

        sb.append(dash).append('\n');
        sb.append(String.format("%43s  $%8.2f%n", "TOTAL:", total));
        sb.append(sep).append('\n');
        sb.append(center("¡Gracias por su preferencia!")).append('\n');
        sb.append(sep).append('\n');
        return sb.toString();
    }

    private static String center(String text) {
        if (text.length() >= W) return text;
        int pad = (W - text.length()) / 2;
        return repeat(' ', pad) + text;
    }

    private static String repeat(char c, int n) {
        StringBuilder sb = new StringBuilder(n);
        for (int i = 0; i < n; i++) sb.append(c);
        return sb.toString();
    }
}
