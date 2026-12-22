package com.umk.rental.dao;

import com.umk.rental.model.Aksesori;
import com.umk.rental.model.Kamera;
import com.umk.rental.model.Perlengkapan;
import com.umk.rental.util.Koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** CRUD master Perlengkapan (tabel perlengkapan) + operasi stok untuk transaksi. */
public class PerlengkapanDao implements Dao<Perlengkapan> {

    private static final String KOLOM = "kode, jenis, nama, stok, harga_sewa";

    @Override
    public void simpan(Perlengkapan p) throws SQLException {
        String sql = "INSERT INTO perlengkapan (kode, jenis, nama, stok, harga_sewa) VALUES (?,?,?,?,?)";
        try (Connection c = Koneksi.getKoneksi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getKode());
            ps.setString(2, p.getJenis());
            ps.setString(3, p.getNama());
            ps.setInt(4, p.getStok());
            ps.setInt(5, p.getHargaSewa());
            ps.executeUpdate();
        }
    }

    @Override
    public void ubah(Perlengkapan p) throws SQLException {
        String sql = "UPDATE perlengkapan SET jenis=?, nama=?, stok=?, harga_sewa=? WHERE kode=?";
        try (Connection c = Koneksi.getKoneksi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getJenis());
            ps.setString(2, p.getNama());
            ps.setInt(3, p.getStok());
            ps.setInt(4, p.getHargaSewa());
            ps.setString(5, p.getKode());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(Object kunci) throws SQLException {
        try (Connection c = Koneksi.getKoneksi();
                PreparedStatement ps = c.prepareStatement("DELETE FROM perlengkapan WHERE kode=?")) {
            ps.setString(1, (String) kunci);
            ps.executeUpdate();
        }
    }

    @Override
    public List<Perlengkapan> cariSemua() throws SQLException {
        return cari("");
    }

    /** F1 overloading #1: cari berdasarkan kode atau nama. */
    public List<Perlengkapan> cari(String kataKunci) throws SQLException {
        return cari(kataKunci, "SEMUA");
    }

    /** F1 overloading #2: cari berdasarkan kode/nama dan jenis (KAMERA / AKSESORI / SEMUA). */
    public List<Perlengkapan> cari(String kataKunci, String jenis) throws SQLException {
        String sql = "SELECT " + KOLOM + " FROM perlengkapan WHERE (kode LIKE ? OR nama LIKE ?)";
        boolean pakaiJenis = !"SEMUA".equalsIgnoreCase(jenis);
        if (pakaiJenis) {
            sql += " AND jenis = ?";
        }
        sql += " ORDER BY kode";
        List<Perlengkapan> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getKoneksi(); PreparedStatement ps = c.prepareStatement(sql)) {
            String pola = "%" + kataKunci + "%";
            ps.setString(1, pola);
            ps.setString(2, pola);
            if (pakaiJenis) {
                ps.setString(3, jenis.toUpperCase());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(petakan(rs));
                }
            }
        }
        return hasil;
    }

    public boolean kodeSudahAda(String kode) throws SQLException {
        try (Connection c = Koneksi.getKoneksi();
                PreparedStatement ps = c.prepareStatement("SELECT 1 FROM perlengkapan WHERE kode=?")) {
            ps.setString(1, kode.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public Perlengkapan cariByKode(String kode) throws SQLException {
        try (Connection c = Koneksi.getKoneksi()) {
            return cariByKode(c, kode);
        }
    }

    public Perlengkapan cariByKode(Connection c, String kode) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT " + KOLOM + " FROM perlengkapan WHERE kode=?")) {
            ps.setString(1, kode);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? petakan(rs) : null;
            }
        }
    }

    /** Mengurangi stok dalam transaksi pemanggil. Mengembalikan false bila stok tidak cukup. */
    public boolean kurangiStok(Connection c, String kode, int jumlah) throws SQLException {
        String sql = "UPDATE perlengkapan SET stok = stok - ? WHERE kode = ? AND stok >= ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, jumlah);
            ps.setString(2, kode);
            ps.setInt(3, jumlah);
            return ps.executeUpdate() == 1;
        }
    }

    public void tambahStok(Connection c, String kode, int jumlah) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE perlengkapan SET stok = stok + ? WHERE kode = ?")) {
            ps.setInt(1, jumlah);
            ps.setString(2, kode);
            ps.executeUpdate();
        }
    }

    private Perlengkapan petakan(ResultSet rs) throws SQLException {
        String kode = rs.getString("kode");
        String nama = rs.getString("nama");
        int stok = rs.getInt("stok");
        int harga = rs.getInt("harga_sewa");
        if ("KAMERA".equals(rs.getString("jenis"))) {
            return new Kamera(kode, nama, stok, harga);
        }
        return new Aksesori(kode, nama, stok, harga);
    }
}
