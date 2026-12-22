package com.umk.rental.view;

import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import java.sql.SQLException;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/** Bantuan tampilan: dialog pesan ramah (Q1) dan penataan baris form. */
final class Tampilan {
    private Tampilan() {
    }

    static void info(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Pesan validasi/aturan bisnis (input salah) ditampilkan apa adanya. */
    static void peringatan(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Periksa input", JOptionPane.WARNING_MESSAGE);
    }

    /** Kesalahan database ditampilkan ramah, tanpa stack trace. */
    static void galatDatabase(Component induk, SQLException e) {
        JOptionPane.showMessageDialog(induk, "Terjadi kesalahan database:\n" + e.getMessage(),
                "Kesalahan database", JOptionPane.ERROR_MESSAGE);
    }

    static boolean konfirmasi(Component induk, String pesan) {
        return JOptionPane.showConfirmDialog(induk, pesan, "Konfirmasi", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }

    /** Menambah satu baris "label : komponen" pada panel ber-GridBagLayout. */
    static void baris(JPanel panel, int baris, String label, JComponent komponen) {
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(3, 5, 3, 5);
        g.gridy = baris;
        g.anchor = GridBagConstraints.WEST;
        g.gridx = 0;
        panel.add(new JLabel(label), g);
        g.gridx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;
        panel.add(komponen, g);
    }
}
