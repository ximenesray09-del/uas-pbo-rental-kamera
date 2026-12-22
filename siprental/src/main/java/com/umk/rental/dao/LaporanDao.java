package com.umk.rental.dao;

import com.umk.rental.util.Koneksi;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Query laporan: JOIN 3 tabel + agregasi (L2). */
public class LaporanDao {

    /** Satu baris rekap per penyewa. */
    public record RekapBaris(String nama, String jenis, int jumlahSewa, int jumlahUnit, int totalDenda) {
    }

    /**
     * Rekap periode: jumlah transaksi, jumlah unit, dan total denda per penyewa.
     * JOIN penyewaan - penyewa - detail_penyewaan, dikelompokkan per penyewa.
     * COUNT(DISTINCT p.no) dipakai agar transaksi tidak terhitung ganda akibat JOIN ke detail.
     */
    public List<RekapBaris> rekapPeriode(LocalDate dari, LocalDate sampai) throws SQLException {
        String sql = "SELECT py.nama, py.jenis, COUNT(DISTINCT p.no) AS jml_sewa, "
                + "SUM(d.jumlah) AS jml_unit, SUM(d.denda) AS total_denda "
                + "FROM penyewaan p "
                + "JOIN penyewa py ON py.id = p.id_penyewa "
                + "JOIN detail_penyewaan d ON d.no_penyewaan = p.no "
                + "WHERE p.tanggal BETWEEN ? AND ? "
                + "GROUP BY py.id, py.nama, py.jenis "
                + "ORDER BY jml_sewa DESC, py.nama";
        List<RekapBaris> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getKoneksi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(dari));
            ps.setDate(2, Date.valueOf(sampai));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new RekapBaris(rs.getString("nama"), rs.getString("jenis"),
                            rs.getInt("jml_sewa"), rs.getInt("jml_unit"), rs.getInt("total_denda")));
                }
            }
        }
        return hasil;
    }
}
