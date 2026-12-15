package com.mycompany.kasirraflyjayaban;

import javax.swing.SwingUtilities;
import view.FormLogin;

public class KasirRaflyJayaBan {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FormLogin().setVisible(true));
    }
}