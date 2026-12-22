package com.umk.rental.dao;

import com.umk.rental.model.Mahasiswa;
import com.umk.rental.model.Penyewa;
import com.umk.rental.model.Umum;
import com.umk.rental.util.Koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** CRUD master Penyewa (tabel penyewa). Semua query memakai PreparedStatement. */
public class PenyewaDao implements Dao<Penyewa> {

    private static final String KOLOM = "id, jenis, nama, no_hp, nim, prodi, no_ktp, instansi";

    @Override
    public void simpan(Penyewa p) throws SQLException {
        String sql = "INSERT INTO penyewa (jenis, nama, no_hp, nim, prodi, no_ktp, instansi) VALUES (?,?,?,?,?,?,?)";
        try (Connection c = Koneksi.getKoneksi();
                PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            isiParameter(ps, p);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    p.setId(rs.getInt(1));
                }
            }
        }
    }

    @Override
    public void ubah(Penyewa p) throws SQLException {
        String sql = "UPDATE penyewa SET jenis=?, nama=?, no_hp=?, nim=?, prodi=?, no_ktp=?, instansi=? WHERE id=?";
        try (Connection c = Koneksi.getKoneksi(); PreparedStatement ps = c.prepareStatement(sql)) {
            isiParameter(ps, p);
            ps.setInt(8, p.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(Object kunci) throws SQLException {
        try (Connection c = Koneksi.getKoneksi();
                PreparedStatement ps = c.prepareStatement("DELETE FROM penyewa WHERE id=?")) {
            ps.setInt(1, (Integer) kunci);
            ps.executeUpdate();
        }
    }

    @Override
    public List<Penyewa> cariSemua() throws SQLException {
        return cari("");
    }

    /** F1 overloading #1: cari berdasarkan nama. */
    public List<Penyewa> cari(String kataKunci) throws SQLException {
        return cari(kataKunci, "SEMUA");
    }

    /** F1 overloading #2: cari berdasarkan nama dan jenis (MAHASISWA / UMUM / SEMUA). */
    public List<Penyewa> cari(String kataKunci, String jenis) throws SQLException {
        String sql = "SELECT " + KOLOM + " FROM penyewa WHERE nama LIKE ?";
        boolean pakaiJenis = !"SEMUA".equalsIgnoreCase(jenis);
        if (pakaiJenis) {
            sql += " AND jenis = ?";
        }
        sql += " ORDER BY id";
        List<Penyewa> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getKoneksi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, "%" + kataKunci + "%");
            if (pakaiJenis) {
                ps.setString(2, jenis.toUpperCase());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(petakan(rs));
                }
            }
        }
        return hasil;
    }

    public Penyewa cariById(int id) throws SQLException {
        try (Connection c = Koneksi.getKoneksi()) {
            return cariById(c, id);
        }
    }

    /** Versi yang memakai koneksi milik pemanggil (agar ikut transaksi). */
    public Penyewa cariById(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT " + KOLOM + " FROM penyewa WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? petakan(rs) : null;
            }
        }
    }

    private void isiParameter(PreparedStatement ps, Penyewa p) throws SQLException {
        ps.setString(1, p.getJenis());
        ps.setString(2, p.getNama());
        ps.setString(3, p.getNoHp());
        if (p instanceof Mahasiswa) { // hanya untuk memetakan kolom khusus ke tabel, bukan aturan bisnis
            Mahasiswa m = (Mahasiswa) p;
            ps.setString(4, m.getNim());
            ps.setString(5, m.getProdi());
            ps.setNull(6, java.sql.Types.VARCHAR);
            ps.setNull(7, java.sql.Types.VARCHAR);
        } else {
            Umum u = (Umum) p;
            ps.setNull(4, java.sql.Types.VARCHAR);
            ps.setNull(5, java.sql.Types.VARCHAR);
            ps.setString(6, u.getNoKtp());
            ps.setString(7, u.getInstansi());
        }
    }

    private Penyewa petakan(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String nama = rs.getString("nama");
        String hp = rs.getString("no_hp");
        if ("MAHASISWA".equals(rs.getString("jenis"))) {
            return new Mahasiswa(id, nama, hp, rs.getString("nim"), rs.getString("prodi"));
        }
        return new Umum(id, nama, hp, rs.getString("no_ktp"), rs.getString("instansi"));
    }
}
