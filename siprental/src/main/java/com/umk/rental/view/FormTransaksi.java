package com.umk.rental.view;

import com.umk.rental.dao.PenyewaDao;
import com.umk.rental.dao.PenyewaanDao;
import com.umk.rental.dao.PerlengkapanDao;
import com.umk.rental.model.DetailPenyewaan;
import com.umk.rental.model.Penyewa;
import com.umk.rental.model.Penyewaan;
import com.umk.rental.model.Perlengkapan;
import com.umk.rental.model.Petugas;
import com.umk.rental.service.AturanBisnisException;
import com.umk.rental.service.PenyewaanService;
import com.umk.rental.util.Format;
import com.umk.rental.util.LaporanPdf;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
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

/**
 * Form transaksi master-detail. Bagian atas: membuat sewa (header + banyak detail).
 * Bagian bawah: daftar transaksi, proses kembali, dan cetak bukti (L1).
 * Seluruh aturan bisnis dan transaksi JDBC ada di PenyewaanService, bukan di form ini.
 */
public class FormTransaksi extends JFrame {
    private final PenyewaDao penyewaDao = new PenyewaDao();
    private final PerlengkapanDao perlengkapanDao = new PerlengkapanDao();
    private final PenyewaanDao penyewaanDao = new PenyewaanDao();
    private final PenyewaanService service = new PenyewaanService();
    private final Petugas petugas;

    private final JComboBox<Penyewa> cmbPenyewa = new JComboBox<>();
    private final JTextField txtTanggal = new JTextField(Format.tanggal(LocalDate.now()), 10);
    private final JComboBox<Perlengkapan> cmbAlat = new JComboBox<>();
    private final JTextField txtJumlah = new JTextField("1", 5);
    private final JLabel lblInfo = new JLabel(" ");
    private final List<DetailPenyewaan> keranjang = new ArrayList<>();
    private final DefaultTableModel modelKeranjang = new DefaultTableModel(
            new String[] {"Kode", "Perlengkapan", "Jumlah", "Harga/hari"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable tabelKeranjang = new JTable(modelKeranjang);

    private final JComboBox<String> cmbStatus = new JComboBox<>(new String[] {"SEMUA", "DISEWA", "SELESAI"});
    private final JTextField txtTglKembali = new JTextField(Format.tanggal(LocalDate.now()), 10);
    private final DefaultTableModel modelDaftar = new DefaultTableModel(
            new String[] {"No", "Tanggal", "Jatuh tempo", "Penyewa", "Total sewa", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable tabelDaftar = new JTable(modelDaftar);
    private List<Penyewaan> daftar = new ArrayList<>();

    public FormTransaksi(Petugas petugas) {
        super("Transaksi Sewa dan Kembali");
        this.petugas = petugas;

        // ---- bagian atas: buat sewa ----
        JPanel form = new JPanel(new GridBagLayout());
        Tampilan.baris(form, 0, "Penyewa", cmbPenyewa);
        Tampilan.baris(form, 1, "Tanggal sewa (dd-MM-yyyy)", txtTanggal);
        JPanel barisAlat = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        barisAlat.add(cmbAlat);
        barisAlat.add(new JLabel("  Jumlah "));
        barisAlat.add(txtJumlah);
        JButton btnTambah = new JButton("Tambah");
        barisAlat.add(btnTambah);
        Tampilan.baris(form, 2, "Perlengkapan", barisAlat);

        JPanel tombolSewa = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnHapusBaris = new JButton("Hapus baris");
        JButton btnSimpanSewa = new JButton("Simpan Sewa");
        tombolSewa.add(btnHapusBaris);
        tombolSewa.add(btnSimpanSewa);
        tombolSewa.add(lblInfo);

        JPanel panelSewa = new JPanel(new BorderLayout());
        panelSewa.setBorder(javax.swing.BorderFactory.createTitledBorder("Buat transaksi sewa"));
        panelSewa.add(form, BorderLayout.NORTH);
        panelSewa.add(new JScrollPane(tabelKeranjang), BorderLayout.CENTER);
        panelSewa.add(tombolSewa, BorderLayout.SOUTH);

        // ---- bagian bawah: daftar transaksi ----
        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnMuat = new JButton("Tampilkan");
        JButton btnKembali = new JButton("Proses Kembali");
        JButton btnBukti = new JButton("Bukti PDF");
        filter.add(new JLabel("Status:"));
        filter.add(cmbStatus);
        filter.add(btnMuat);
        filter.add(new JLabel("  Tgl kembali:"));
        filter.add(txtTglKembali);
        filter.add(btnKembali);
        filter.add(btnBukti);

        JPanel panelDaftar = new JPanel(new BorderLayout());
        panelDaftar.setBorder(javax.swing.BorderFactory.createTitledBorder("Daftar transaksi"));
        panelDaftar.add(filter, BorderLayout.NORTH);
        panelDaftar.add(new JScrollPane(tabelDaftar), BorderLayout.CENTER);

        JPanel isi = new JPanel(new java.awt.GridLayout(2, 1));
        isi.add(panelSewa);
        isi.add(panelDaftar);
        add(isi);
        setSize(900, 700);
        setLocationRelativeTo(null);

        btnTambah.addActionListener(e -> tambahBaris());
        btnHapusBaris.addActionListener(e -> hapusBaris());
        btnSimpanSewa.addActionListener(e -> simpanSewa());
        btnMuat.addActionListener(e -> muatDaftar());
        btnKembali.addActionListener(e -> prosesKembali());
        btnBukti.addActionListener(e -> cetakBukti());
        cmbPenyewa.addActionListener(e -> perbaruiInfo());

        muatMaster();
        muatDaftar();
    }

    private void muatMaster() {
        try {
            cmbPenyewa.removeAllItems();
            for (Penyewa p : penyewaDao.cariSemua()) {
                cmbPenyewa.addItem(p);
            }
            cmbAlat.removeAllItems();
            for (Perlengkapan p : perlengkapanDao.cariSemua()) {
                cmbAlat.addItem(p);
            }
        } catch (SQLException ex) {
            Tampilan.galatDatabase(this, ex);
        }
    }

    private void perbaruiInfo() {
        Penyewa p = (Penyewa) cmbPenyewa.getSelectedItem();
        if (p == null) {
            lblInfo.setText(" ");
            return;
        }
        int unit = 0;
        for (DetailPenyewaan d : keranjang) {
            unit += d.getJumlah();
        }
        lblInfo.setText("Batas " + p.getBatasSewa() + " unit | lama " + p.getLamaSewa() + " hari | diskon "
                + p.getDiskonPersen() + "% | terpilih " + unit + " unit");
    }

    private void tambahBaris() {
        try {
            Perlengkapan alat = (Perlengkapan) cmbAlat.getSelectedItem();
            if (alat == null) {
                Tampilan.peringatan(this, "Pilih perlengkapan terlebih dahulu");
                return;
            }
            int jumlah = Format.parseAngka(txtJumlah.getText(), "Jumlah");
            keranjang.add(new DetailPenyewaan(alat, jumlah)); // jumlah <= 0 ditolak model
            modelKeranjang.addRow(new Object[] {alat.getKode(), alat.getNama(), jumlah,
                    Format.rupiah(alat.getHargaSewa())});
            perbaruiInfo();
        } catch (IllegalArgumentException ex) {
            Tampilan.peringatan(this, ex.getMessage());
        }
    }

    private void hapusBaris() {
        int r = tabelKeranjang.getSelectedRow();
        if (r >= 0) {
            keranjang.remove(r);
            modelKeranjang.removeRow(r);
            perbaruiInfo();
        }
    }

    private void simpanSewa() {
        try {
            Penyewa penyewa = (Penyewa) cmbPenyewa.getSelectedItem();
            LocalDate tanggal = Format.parseTanggal(txtTanggal.getText());
            Penyewaan p = service.sewa(penyewa, petugas, new ArrayList<>(keranjang), tanggal);
            Tampilan.info(this, "Transaksi " + p.getNo() + " tersimpan.\nTotal sewa: "
                    + Format.rupiah(p.getTotalSewa()) + "\nJatuh tempo: " + Format.tanggal(p.getJatuhTempo()));
            keranjang.clear();
            modelKeranjang.setRowCount(0);
            muatMaster();
            muatDaftar();
            perbaruiInfo();
        } catch (AturanBisnisException | IllegalArgumentException ex) {
            Tampilan.peringatan(this, ex.getMessage());
        } catch (SQLException ex) {
            Tampilan.galatDatabase(this, ex);
        }
    }

    private void muatDaftar() {
        try {
            daftar = penyewaanDao.cariDaftar((String) cmbStatus.getSelectedItem(), null, null);
            modelDaftar.setRowCount(0);
            for (Penyewaan p : daftar) {
                modelDaftar.addRow(new Object[] {p.getNo(), Format.tanggal(p.getTanggal()),
                        Format.tanggal(p.getJatuhTempo()), p.getPenyewa().getNama(),
                        Format.rupiah(p.getTotalSewa()), p.getStatus()});
            }
        } catch (SQLException ex) {
            Tampilan.galatDatabase(this, ex);
        }
    }

    private Penyewaan terpilih() {
        int r = tabelDaftar.getSelectedRow();
        if (r < 0) {
            Tampilan.peringatan(this, "Pilih transaksi pada daftar terlebih dahulu");
            return null;
        }
        return daftar.get(r);
    }

    private void prosesKembali() {
        Penyewaan dipilih = terpilih();
        if (dipilih == null) {
            return;
        }
        try {
            LocalDate tgl = Format.parseTanggal(txtTglKembali.getText());
            Penyewaan p = service.kembalikan(dipilih.getNo(), tgl);
            Tampilan.info(this, "Transaksi " + p.getNo() + " selesai.\nTotal denda: "
                    + Format.rupiah(p.getTotalDenda()));
            muatMaster();
            muatDaftar();
        } catch (AturanBisnisException | IllegalArgumentException ex) {
            Tampilan.peringatan(this, ex.getMessage());
        } catch (SQLException ex) {
            Tampilan.galatDatabase(this, ex);
        }
    }

    /** L1: bukti penyewaan. Dibuat sebagai PDF, dibuka untuk preview, lalu boleh disimpan. */
    private void cetakBukti() {
        Penyewaan dipilih = terpilih();
        if (dipilih == null) {
            return;
        }
        try {
            Penyewaan lengkap = penyewaanDao.cariByNo(dipilih.getNo());
            File sementara = File.createTempFile("bukti-" + lengkap.getNo() + "-", ".pdf");
            LaporanPdf.buktiPenyewaan(lengkap, sementara);
            LaporanPdf.buka(sementara);
            PdfAksi.tawarkanSimpan(this, sementara, "Bukti-" + lengkap.getNo() + ".pdf");
        } catch (SQLException ex) {
            Tampilan.galatDatabase(this, ex);
        } catch (IOException ex) {
            Tampilan.peringatan(this, ex.getMessage());
        }
    }
}
