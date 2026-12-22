package com.umk.rental.dao;

import com.umk.rental.model.DetailPenyewaan;
import com.umk.rental.model.Penyewa;
import com.umk.rental.model.Penyewaan;
import com.umk.rental.model.Perlengkapan;
import com.umk.rental.model.Petugas;
import com.umk.rental.util.Koneksi;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Akses data transaksi (header + detail). Metode yang mengubah data menerima Connection
 * dari PenyewaanService agar semuanya berjalan dalam satu transaksi JDBC.
 */
public class PenyewaanDao {
    private final PenyewaDao penyewaDao = new PenyewaDao();
    private final PerlengkapanDao perlengkapanDao = new PerlengkapanDao();

    /** Nomor transaksi: RNT-yyyyMMdd-urut (urut per hari, mulai 001). */
    public String buatNomor(Connection c, LocalDate tanggal) throws SQLException {
        String awalan = "RNT-" + tanggal.format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "-";
        try (PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM penyewaan WHERE no LIKE ?")) {
            ps.setString(1, awalan + "%");
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return awalan + String.format("%03d", rs.getInt(1) + 1);
            }
        }
    }

    /** Menyimpan header dan semua detail (dipanggil di dalam transaksi). */
    public void simpan(Connection c, Penyewaan p) throws SQLException {
        String sqlHeader = "INSERT INTO penyewaan (no, tanggal, jatuh_tempo, id_penyewa, id_petugas, total_sewa, status) "
                + "VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sqlHeader)) {
            ps.setString(1, p.getNo());
            ps.setDate(2, Date.valueOf(p.getTanggal()));
            ps.setDate(3, Date.valueOf(p.getJatuhTempo()));
            ps.setInt(4, p.getPenyewa().getId());
            ps.setInt(5, p.getPetugas().getId());
            ps.setInt(6, p.getTotalSewa());
            ps.setString(7, p.getStatus());
            ps.executeUpdate();
        }
        String sqlDetail = "INSERT INTO detail_penyewaan (no_penyewaan, kode_alat, jumlah, denda) VALUES (?,?,?,0)";
        try (PreparedStatement ps = c.prepareStatement(sqlDetail)) {
            for (DetailPenyewaan d : p.getDetail()) {
                ps.setString(1, p.getNo());
                ps.setString(2, d.getPerlengkapan().getKode());
                ps.setInt(3, d.getJumlah());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    /** Menyimpan hasil pengembalian: tanggal kembali + denda tiap detail, lalu status SELESAI. */
    public void simpanPengembalian(Connection c, Penyewaan p) throws SQLException {
        String sql = "UPDATE detail_penyewaan SET tgl_kembali=?, denda=? WHERE no_penyewaan=? AND kode_alat=?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (DetailPenyewaan d : p.getDetail()) {
                ps.setDate(1, Date.valueOf(d.getTglKembali()));
                ps.setInt(2, d.getDenda());
                ps.setString(3, p.getNo());
                ps.setString(4, d.getPerlengkapan().getKode());
                ps.addBatch();
            }
            ps.executeBatch();
        }
        try (PreparedStatement ps = c.prepareStatement("UPDATE penyewaan SET status='SELESAI' WHERE no=?")) {
            ps.setString(1, p.getNo());
            ps.executeUpdate();
        }
    }

    public Penyewaan cariByNo(String no) throws SQLException {
        try (Connection c = Koneksi.getKoneksi()) {
            return cariByNo(c, no);
        }
    }

    /** Memuat header, penyewa, petugas, dan seluruh detail. Mengembalikan null bila tidak ada. */
    public Penyewaan cariByNo(Connection c, String no) throws SQLException {
        Penyewaan p = null;
        String sql = "SELECT no, tanggal, jatuh_tempo, id_penyewa, id_petugas, total_sewa, status "
                + "FROM penyewaan WHERE no=?";
        int idPenyewa;
        int idPetugas;
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, no);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                p = petakanHeader(rs);
                idPenyewa = rs.getInt("id_penyewa");
                idPetugas = rs.getInt("id_petugas");
            }
        }
        Penyewa penyewa = penyewaDao.cariById(c, idPenyewa);
        p.setPenyewa(penyewa);
        p.setPetugas(ambilPetugas(c, idPetugas));

        String sqlDetail = "SELECT kode_alat, jumlah, tgl_kembali, denda FROM detail_penyewaan "
                + "WHERE no_penyewaan=? ORDER BY id";
        try (PreparedStatement ps = c.prepareStatement(sqlDetail)) {
            ps.setString(1, no);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Perlengkapan alat = perlengkapanDao.cariByKode(c, rs.getString("kode_alat"));
                    DetailPenyewaan d = new DetailPenyewaan(alat, rs.getInt("jumlah"));
                    Date tgl = rs.getDate("tgl_kembali");
                    d.setTglKembali(tgl == null ? null : tgl.toLocalDate());
                    d.setDenda(rs.getInt("denda"));
                    p.tambahDetail(d);
                }
            }
        }
        return p;
    }

    /** Daftar transaksi (header saja) dengan filter gabungan status dan rentang tanggal; null = tanpa filter. */
    public List<Penyewaan> cariDaftar(String status, LocalDate dari, LocalDate sampai) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT p.no, p.tanggal, p.jatuh_tempo, p.total_sewa, p.status, py.nama "
                + "FROM penyewaan p JOIN penyewa py ON py.id = p.id_penyewa WHERE 1=1");
        List<Object> param = new ArrayList<>();
        if (status != null && !status.equalsIgnoreCase("SEMUA")) {
            sql.append(" AND p.status = ?");
            param.add(status.toUpperCase());
        }
        if (dari != null) {
            sql.append(" AND p.tanggal >= ?");
            param.add(Date.valueOf(dari));
        }
        if (sampai != null) {
            sql.append(" AND p.tanggal <= ?");
            param.add(Date.valueOf(sampai));
        }
        sql.append(" ORDER BY p.tanggal DESC, p.no DESC");

        List<Penyewaan> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getKoneksi(); PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < param.size(); i++) {
                ps.setObject(i + 1, param.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Penyewaan p = petakanHeader(rs);
                    // daftar hanya butuh nama penyewa, jadi dipakai Penyewa ringan
                    p.setPenyewa(new NamaSaja(rs.getString("nama")));
                    hasil.add(p);
                }
            }
        }
        return hasil;
    }

    /** Memetakan kolom header penyewaan dari ResultSet (dipakai cariByNo dan cariDaftar). */
    private Penyewaan petakanHeader(ResultSet rs) throws SQLException {
        Penyewaan p = new Penyewaan();
        p.setNo(rs.getString("no"));
        p.setTanggal(rs.getDate("tanggal").toLocalDate());
        p.setJatuhTempo(rs.getDate("jatuh_tempo").toLocalDate());
        p.setTotalSewa(rs.getInt("total_sewa"));
        p.setStatus(rs.getString("status"));
        return p;
    }

    private Petugas ambilPetugas(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT id, username, password, nama FROM petugas WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Petugas(rs.getInt("id"), rs.getString("username"), rs.getString("password"),
                            rs.getString("nama"));
                }
                return null;
            }
        }
    }

    /** Penyewa ringan untuk tampilan daftar (hanya nama). */
    private static class NamaSaja extends Penyewa {
        NamaSaja(String nama) {
            super();
            setNama(nama);
        }

        @Override
        public String getJenis() {
            return "-";
        }

        @Override
        public int getBatasSewa() {
            return 0;
        }

        @Override
        public int getLamaSewa() {
            return 0;
        }

        @Override
        public int getDiskonPersen() {
            return 0;
        }
    }
}
