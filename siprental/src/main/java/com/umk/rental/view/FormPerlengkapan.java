package com.umk.rental.view;

import com.umk.rental.dao.PerlengkapanDao;
import com.umk.rental.model.Aksesori;
import com.umk.rental.model.Kamera;
import com.umk.rental.model.Perlengkapan;
import com.umk.rental.util.Format;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/** CRUD master Perlengkapan: validasi, tolak kode duplikat, cari berdasarkan kode/nama. */
public class FormPerlengkapan extends JFrame {
    private final PerlengkapanDao dao = new PerlengkapanDao();
    private List<Perlengkapan> data;

    private final JTextField txtKode = new JTextField(20);
    private final JComboBox<String> cmbJenis = new JComboBox<>(new String[] {"KAMERA", "AKSESORI"});
    private final JTextField txtNama = new JTextField(20);
    private final JTextField txtStok = new JTextField(20);
    private final JTextField txtHarga = new JTextField(20);

    private final JTextField txtCari = new JTextField(15);
    private final JComboBox<String> cmbFilter = new JComboBox<>(new String[] {"SEMUA", "KAMERA", "AKSESORI"});
    private final DefaultTableModel model = new DefaultTableModel(
            new String[] {"Kode", "Jenis", "Nama", "Stok", "Harga sewa/hari"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);
    private boolean modeUbah = false;

    public FormPerlengkapan() {
        super("Data Perlengkapan");
        JPanel form = new JPanel(new GridBagLayout());
        Tampilan.baris(form, 0, "Kode", txtKode);
        Tampilan.baris(form, 1, "Jenis", cmbJenis);
        Tampilan.baris(form, 2, "Nama", txtNama);
        Tampilan.baris(form, 3, "Stok", txtStok);
        Tampilan.baris(form, 4, "Harga sewa/hari", txtHarga);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnSimpan = new JButton("Simpan");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBersih = new JButton("Bersihkan");
        tombol.add(btnSimpan);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnBersih);

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(form, BorderLayout.CENTER);
        atas.add(tombol, BorderLayout.SOUTH);

        JPanel cari = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnCari = new JButton("Cari");
        cari.add(new JLabel("Kode/Nama:"));
        cari.add(txtCari);
        cari.add(new JLabel("Jenis:"));
        cari.add(cmbFilter);
        cari.add(btnCari);

        JPanel tengah = new JPanel(new BorderLayout());
        tengah.add(cari, BorderLayout.NORTH);
        tengah.add(new JScrollPane(tabel), BorderLayout.CENTER);

        add(atas, BorderLayout.NORTH);
        add(tengah, BorderLayout.CENTER);
        setSize(700, 520);
        setLocationRelativeTo(null);

        btnSimpan.addActionListener(e -> simpan());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnBersih.addActionListener(e -> bersihkan());
        btnCari.addActionListener(e -> muat());
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                pilihBaris();
            }
        });
        muat();
    }

    private Perlengkapan bacaForm() {
        String kode = txtKode.getText();
        String nama = txtNama.getText();
        int stok = Format.parseAngka(txtStok.getText(), "Stok");
        int harga = Format.parseAngka(txtHarga.getText(), "Harga sewa");
        if ("KAMERA".equals(cmbJenis.getSelectedItem())) {
            return new Kamera(kode, nama, stok, harga);
        }
        return new Aksesori(kode, nama, stok, harga);
    }

    private void simpan() {
        try {
            Perlengkapan p = bacaForm();
            if (dao.kodeSudahAda(p.getKode())) {
                Tampilan.peringatan(this, "Kode " + p.getKode() + " sudah dipakai");
                return;
            }
            dao.simpan(p);
            Tampilan.info(this, "Data perlengkapan disimpan");
            bersihkan();
            muat();
        } catch (IllegalArgumentException ex) {
            Tampilan.peringatan(this, ex.getMessage());
        } catch (SQLException ex) {
            Tampilan.galatDatabase(this, ex);
        }
    }

    private void ubah() {
        if (!modeUbah) {
            Tampilan.peringatan(this, "Pilih data pada tabel terlebih dahulu");
            return;
        }
        try {
            dao.ubah(bacaForm());
            Tampilan.info(this, "Data perlengkapan diubah");
            bersihkan();
            muat();
        } catch (IllegalArgumentException ex) {
            Tampilan.peringatan(this, ex.getMessage());
        } catch (SQLException ex) {
            Tampilan.galatDatabase(this, ex);
        }
    }

    private void hapus() {
        if (!modeUbah) {
            Tampilan.peringatan(this, "Pilih data pada tabel terlebih dahulu");
            return;
        }
        if (!Tampilan.konfirmasi(this, "Hapus perlengkapan ini?")) {
            return;
        }
        try {
            dao.hapus(txtKode.getText().trim().toUpperCase());
            bersihkan();
            muat();
        } catch (SQLException ex) {
            Tampilan.peringatan(this, "Perlengkapan tidak dapat dihapus karena sudah dipakai pada transaksi.");
        }
    }

    private void bersihkan() {
        modeUbah = false;
        txtKode.setEditable(true);
        txtKode.setText("");
        txtNama.setText("");
        txtStok.setText("");
        txtHarga.setText("");
        tabel.clearSelection();
    }

    private void muat() {
        try {
            data = dao.cari(txtCari.getText().trim(), (String) cmbFilter.getSelectedItem());
            model.setRowCount(0);
            for (Perlengkapan p : data) {
                model.addRow(new Object[] {p.getKode(), p.getJenis(), p.getNama(), p.getStok(),
                        Format.rupiah(p.getHargaSewa())});
            }
        } catch (SQLException ex) {
            Tampilan.galatDatabase(this, ex);
        }
    }

    private void pilihBaris() {
        int r = tabel.getSelectedRow();
        if (r < 0) {
            return;
        }
        Perlengkapan p = data.get(r);
        modeUbah = true;
        txtKode.setText(p.getKode());
        txtKode.setEditable(false); // kode adalah kunci, tidak boleh diubah
        cmbJenis.setSelectedItem(p.getJenis());
        txtNama.setText(p.getNama());
        txtStok.setText(String.valueOf(p.getStok()));
        txtHarga.setText(String.valueOf(p.getHargaSewa()));
    }
}
