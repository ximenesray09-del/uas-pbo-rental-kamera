package com.umk.rental.view;

import com.umk.rental.model.Petugas;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/** Menu utama: pintu masuk ke semua form. */
public class MenuUtama extends JFrame {
    public MenuUtama(Petugas petugas) {
        super("SIRental - Menu Utama");
        JPanel isi = new JPanel(new GridLayout(0, 1, 8, 8));
        isi.setBorder(new EmptyBorder(15, 25, 15, 25));
        isi.add(new JLabel("Selamat datang, " + petugas.getNama(), SwingConstants.CENTER));

        tombol(isi, "Data Penyewa", () -> new FormPenyewa().setVisible(true));
        tombol(isi, "Data Perlengkapan", () -> new FormPerlengkapan().setVisible(true));
        tombol(isi, "Transaksi Sewa / Kembali", () -> new FormTransaksi(petugas).setVisible(true));
        tombol(isi, "Laporan", () -> new FormLaporan().setVisible(true));
        tombol(isi, "Keluar", () -> {
            new LoginForm().setVisible(true);
            dispose();
        });

        add(isi);
        pack();
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private void tombol(JPanel panel, String teks, Runnable aksi) {
        JButton b = new JButton(teks);
        b.addActionListener(e -> aksi.run());
        panel.add(b);
    }
}
