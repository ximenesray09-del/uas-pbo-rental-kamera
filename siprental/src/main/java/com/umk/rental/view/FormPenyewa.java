package com.umk.rental.view;

import com.umk.rental.dao.PenyewaDao;
import com.umk.rental.model.Mahasiswa;
import com.umk.rental.model.Penyewa;
import com.umk.rental.model.Umum;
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

/** CRUD master Penyewa + pencarian nama/jenis. Form tidak berisi SQL: semua lewat PenyewaDao. */
public class FormPenyewa extends JFrame {
    private final PenyewaDao dao = new PenyewaDao();
    private List<Penyewa> data;

    private final JComboBox<String> cmbJenis = new JComboBox<>(new String[] {"MAHASISWA", "UMUM"});
    private final JTextField txtNama = new JTextField(20);
    private final JTextField txtHp = new JTextField(20);
    private final JTextField txtNim = new JTextField(20);
    private final JTextField txtProdi = new JTextField(20);
    private final JTextField txtKtp = new JTextField(20);
    private final JTextField txtInstansi = new JTextField(20);

    private final JTextField txtCari = new JTextField(15);
    private final JComboBox<String> cmbFilter = new JComboBox<>(new String[] {"SEMUA", "MAHASISWA", "UMUM"});
    private final DefaultTableModel model = new DefaultTableModel(
            new String[] {"ID", "Jenis", "Nama", "No HP", "NIM / KTP", "Prodi / Instansi"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);
    private int idTerpilih = 0;

    public FormPenyewa() {
        super("Data Penyewa");
        JPanel form = new JPanel(new GridBagLayout());
        Tampilan.baris(form, 0, "Jenis", cmbJenis);
        Tampilan.baris(form, 1, "Nama", txtNama);
        Tampilan.baris(form, 2, "No HP", txtHp);
        Tampilan.baris(form, 3, "NIM (mahasiswa)", txtNim);
        Tampilan.baris(form, 4, "Prodi (mahasiswa)", txtProdi);
        Tampilan.baris(form, 5, "No KTP (umum)", txtKtp);
        Tampilan.baris(form, 6, "Instansi (umum)", txtInstansi);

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
        cari.add(new JLabel("Nama:"));
        cari.add(txtCari);
        cari.add(new JLabel("Jenis:"));
        cari.add(cmbFilter);
        cari.add(btnCari);

        JPanel tengah = new JPanel(new BorderLayout());
        tengah.add(cari, BorderLayout.NORTH);
        tengah.add(new JScrollPane(tabel), BorderLayout.CENTER);

        add(atas, BorderLayout.NORTH);
        add(tengah, BorderLayout.CENTER);
        setSize(760, 560);
        setLocationRelativeTo(null);

        cmbJenis.addActionListener(e -> aturKolomAktif());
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
        aturKolomAktif();
        muat();
    }

    private void aturKolomAktif() {
        boolean mhs = "MAHASISWA".equals(cmbJenis.getSelectedItem());
        txtNim.setEnabled(mhs);
        txtProdi.setEnabled(mhs);
        txtKtp.setEnabled(!mhs);
        txtInstansi.setEnabled(!mhs);
    }

    /** Membangun objek model dari input; setter melempar IllegalArgumentException bila input tidak sah. */
    private Penyewa bacaForm() {
        String nama = txtNama.getText();
        String hp = txtHp.getText().trim();
        if ("MAHASISWA".equals(cmbJenis.getSelectedItem())) {
            return new Mahasiswa(idTerpilih, nama, hp, txtNim.getText(), txtProdi.getText());
        }
        return new Umum(idTerpilih, nama, hp, txtKtp.getText().trim(), txtInstansi.getText());
    }

    private void simpan() {
        try {
            idTerpilih = 0;
            Penyewa p = bacaForm();
            dao.simpan(p);
            Tampilan.info(this, "Data penyewa disimpan");
            bersihkan();
            muat();
        } catch (IllegalArgumentException ex) {
            Tampilan.peringatan(this, ex.getMessage());
        } catch (SQLException ex) {
            Tampilan.galatDatabase(this, ex);
        }
    }

    private void ubah() {
        if (idTerpilih == 0) {
            Tampilan.peringatan(this, "Pilih data pada tabel terlebih dahulu");
            return;
        }
        try {
            dao.ubah(bacaForm());
            Tampilan.info(this, "Data penyewa diubah");
            bersihkan();
            muat();
        } catch (IllegalArgumentException ex) {
            Tampilan.peringatan(this, ex.getMessage());
        } catch (SQLException ex) {
            Tampilan.galatDatabase(this, ex);
        }
    }

    private void hapus() {
        if (idTerpilih == 0) {
            Tampilan.peringatan(this, "Pilih data pada tabel terlebih dahulu");
            return;
        }
        if (!Tampilan.konfirmasi(this, "Hapus penyewa ini?")) {
            return;
        }
        try {
            dao.hapus(idTerpilih);
            bersihkan();
            muat();
        } catch (SQLException ex) {
            Tampilan.peringatan(this, "Penyewa tidak dapat dihapus karena sudah dipakai pada transaksi.");
        }
    }

    private void bersihkan() {
        idTerpilih = 0;
        txtNama.setText("");
        txtHp.setText("");
        txtNim.setText("");
        txtProdi.setText("");
        txtKtp.setText("");
        txtInstansi.setText("");
        tabel.clearSelection();
    }

    private void muat() {
        try {
            data = dao.cari(txtCari.getText().trim(), (String) cmbFilter.getSelectedItem());
            model.setRowCount(0);
            for (Penyewa p : data) {
                String id1;
                String id2;
                if (p instanceof Mahasiswa) {
                    id1 = ((Mahasiswa) p).getNim();
                    id2 = ((Mahasiswa) p).getProdi();
                } else {
                    id1 = ((Umum) p).getNoKtp();
                    id2 = ((Umum) p).getInstansi();
                }
                model.addRow(new Object[] {p.getId(), p.getJenis(), p.getNama(), p.getNoHp(), id1, id2});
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
        Penyewa p = data.get(r);
        idTerpilih = p.getId();
        cmbJenis.setSelectedItem(p.getJenis());
        txtNama.setText(p.getNama());
        txtHp.setText(p.getNoHp());
        if (p instanceof Mahasiswa) {
            txtNim.setText(((Mahasiswa) p).getNim());
            txtProdi.setText(((Mahasiswa) p).getProdi());
        } else {
            txtKtp.setText(((Umum) p).getNoKtp());
            txtInstansi.setText(((Umum) p).getInstansi());
        }
    }
}
