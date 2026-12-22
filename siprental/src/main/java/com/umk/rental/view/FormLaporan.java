package com.umk.rental.view;

import com.umk.rental.dao.LaporanDao;
import com.umk.rental.dao.LaporanDao.RekapBaris;
import com.umk.rental.util.Format;
import com.umk.rental.util.LaporanPdf;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/** L2: rekap per periode dengan filter tanggal awal - akhir, preview di tabel dan PDF. */
public class FormLaporan extends JFrame {
    private final LaporanDao dao = new LaporanDao();
    private final JTextField txtDari = new JTextField(Format.tanggal(LocalDate.now().withDayOfMonth(1)), 10);
    private final JTextField txtSampai = new JTextField(Format.tanggal(LocalDate.now()), 10);
    private final DefaultTableModel model = new DefaultTableModel(
            new String[] {"Penyewa", "Jenis", "Jml sewa", "Jml unit", "Total denda"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private List<RekapBaris> hasil;
    private LocalDate dari;
    private LocalDate sampai;

    public FormLaporan() {
        super("Laporan Rekap Penyewaan");
        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnTampil = new JButton("Tampilkan");
        JButton btnPdf = new JButton("Preview / Ekspor PDF");
        atas.add(new JLabel("Dari (dd-MM-yyyy):"));
        atas.add(txtDari);
        atas.add(new JLabel("Sampai:"));
        atas.add(txtSampai);
        atas.add(btnTampil);
        atas.add(btnPdf);

        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);
        setSize(800, 450);
        setLocationRelativeTo(null);

        btnTampil.addActionListener(e -> tampilkan());
        btnPdf.addActionListener(e -> pdf());
    }

    private boolean tampilkan() {
        try {
            dari = Format.parseTanggal(txtDari.getText());
            sampai = Format.parseTanggal(txtSampai.getText());
            if (sampai.isBefore(dari)) {
                Tampilan.peringatan(this, "Tanggal akhir tidak boleh sebelum tanggal awal");
                return false;
            }
            hasil = dao.rekapPeriode(dari, sampai);
            model.setRowCount(0);
            for (RekapBaris r : hasil) {
                model.addRow(new Object[] {r.nama(), r.jenis(), r.jumlahSewa(), r.jumlahUnit(),
                        Format.rupiah(r.totalDenda())});
            }
            return true;
        } catch (IllegalArgumentException ex) {
            Tampilan.peringatan(this, ex.getMessage());
        } catch (SQLException ex) {
            Tampilan.galatDatabase(this, ex);
        }
        return false;
    }

    private void pdf() {
        if (!tampilkan()) {
            return;
        }
        try {
            File sementara = File.createTempFile("rekap-", ".pdf");
            LaporanPdf.rekapPeriode(hasil, dari, sampai, sementara);
            LaporanPdf.buka(sementara);
            PdfAksi.tawarkanSimpan(this, sementara, "Rekap-Penyewaan.pdf");
        } catch (IOException ex) {
            Tampilan.peringatan(this, ex.getMessage());
        }
    }
}
