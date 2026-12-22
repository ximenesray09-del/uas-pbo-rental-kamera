package com.umk.rental.service;

import com.umk.rental.dao.PenyewaanDao;
import com.umk.rental.dao.PerlengkapanDao;
import com.umk.rental.model.DetailPenyewaan;
import com.umk.rental.model.Penyewa;
import com.umk.rental.model.Penyewaan;
import com.umk.rental.model.Perlengkapan;
import com.umk.rental.model.Petugas;
import com.umk.rental.util.Koneksi;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Aturan bisnis transaksi sewa dan kembali. Setiap operasi berjalan dalam satu transaksi JDBC
 * (setAutoCommit(false) - commit - rollback) sehingga header, detail, dan stok selalu konsisten.
 */
public class PenyewaanService {
    private final PenyewaanDao penyewaanDao = new PenyewaanDao();
    private final PerlengkapanDao perlengkapanDao = new PerlengkapanDao();

    /**
     * Membuat transaksi sewa.
     * Ditolak (AturanBisnisException) bila item kosong, total unit melebihi batas sewa jenis penyewa,
     * atau stok tidak cukup.
     */
    public Penyewaan sewa(Penyewa penyewa, Petugas petugas, List<DetailPenyewaan> item, LocalDate tanggal)
            throws SQLException {
        if (penyewa == null) {
            throw new AturanBisnisException("Penyewa belum dipilih");
        }
        if (item == null || item.isEmpty()) {
            throw new AturanBisnisException("Daftar perlengkapan masih kosong");
        }

        try (Connection c = Koneksi.getKoneksi()) {
            try {
                c.setAutoCommit(false);

                Penyewaan p = new Penyewaan(penyewaanDao.buatNomor(c, tanggal), tanggal, penyewa, petugas);
                // gabungkan baris dengan kode yang sama, muat ulang data alat dari database
                Map<String, Integer> jumlahPerKode = new LinkedHashMap<>();
                for (DetailPenyewaan d : item) {
                    jumlahPerKode.merge(d.getPerlengkapan().getKode(), d.getJumlah(), Integer::sum);
                }
                for (Map.Entry<String, Integer> e : jumlahPerKode.entrySet()) {
                    Perlengkapan alat = perlengkapanDao.cariByKode(c, e.getKey());
                    if (alat == null) {
                        throw new AturanBisnisException("Perlengkapan " + e.getKey() + " tidak ditemukan");
                    }
                    p.tambahDetail(new DetailPenyewaan(alat, e.getValue()));
                }

                // aturan batas sewa: nilainya berasal dari subclass (polymorphism)
                if (p.getTotalUnit() > penyewa.getBatasSewa()) {
                    throw new AturanBisnisException("Jumlah unit (" + p.getTotalUnit()
                            + ") melebihi batas sewa " + penyewa.getJenis() + " (" + penyewa.getBatasSewa() + " unit)");
                }

                // kurangi stok; UPDATE ... WHERE stok >= jumlah menjamin stok tidak negatif
                for (DetailPenyewaan d : p.getDetail()) {
                    if (!perlengkapanDao.kurangiStok(c, d.getPerlengkapan().getKode(), d.getJumlah())) {
                        throw new AturanBisnisException("Stok " + d.getPerlengkapan().getNama() + " tidak cukup");
                    }
                }

                p.setTotalSewa(p.hitungTotalSewa());
                penyewaanDao.simpan(c, p);
                c.commit();
                return p;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /**
     * Memproses pengembalian semua perlengkapan pada transaksi.
     * Denda dihitung secara polimorfis, stok dikembalikan, status menjadi SELESAI.
     */
    public Penyewaan kembalikan(String no, LocalDate tglKembali) throws SQLException {
        try (Connection c = Koneksi.getKoneksi()) {
            try {
                c.setAutoCommit(false);

                Penyewaan p = penyewaanDao.cariByNo(c, no);
                if (p == null) {
                    throw new AturanBisnisException("Transaksi " + no + " tidak ditemukan");
                }
                if ("SELESAI".equals(p.getStatus())) {
                    throw new AturanBisnisException("Transaksi " + no + " sudah dikembalikan");
                }
                if (tglKembali.isBefore(p.getTanggal())) {
                    throw new AturanBisnisException("Tanggal kembali tidak boleh sebelum tanggal sewa");
                }

                p.hitungTotalDenda(tglKembali);
                for (DetailPenyewaan d : p.getDetail()) {
                    perlengkapanDao.tambahStok(c, d.getPerlengkapan().getKode(), d.getJumlah());
                }
                p.setStatus("SELESAI");
                penyewaanDao.simpanPengembalian(c, p);
                c.commit();
                return p;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }
}
