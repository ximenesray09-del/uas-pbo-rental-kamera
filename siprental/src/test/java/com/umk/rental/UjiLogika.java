package com.umk.rental;

import com.umk.rental.model.Aksesori;
import com.umk.rental.model.DetailPenyewaan;
import com.umk.rental.model.Kamera;
import com.umk.rental.model.Mahasiswa;
import com.umk.rental.model.Penyewa;
import com.umk.rental.model.Penyewaan;
import com.umk.rental.model.Perlengkapan;
import com.umk.rental.model.Petugas;
import com.umk.rental.model.Umum;
import com.umk.rental.util.Hash;
import java.time.LocalDate;

/**
 * Uji logika tanpa database dan tanpa library tambahan.
 * Jalankan: java -cp target/classes:target/test-classes com.umk.rental.UjiLogika
 */
public class UjiLogika {
    private static int lulus = 0;
    private static int gagal = 0;

    public static void main(String[] args) {
        Penyewa mhs = new Mahasiswa(1, "Andi", "081234560001", "202351001", "Sistem Informasi");
        Penyewa umum = new Umum(2, "Rina", "081234560004", "3319010101900001", "Studio");
        Petugas petugas = new Petugas(1, "admin", "x", "Admin");

        // F4: aturan berbeda per subclass (overriding)
        cek("Mahasiswa batas 2", mhs.getBatasSewa() == 2);
        cek("Mahasiswa lama 3 hari", mhs.getLamaSewa() == 3);
        cek("Umum batas 5", umum.getBatasSewa() == 5);
        cek("Umum lama 7 hari", umum.getLamaSewa() == 7);

        // F4: denda per jenis perlengkapan
        Perlengkapan kamera = new Kamera("KMR001", "Canon", 5, 100000);
        Perlengkapan aksesori = new Aksesori("AKS001", "Tripod", 8, 20000);
        cek("Denda kamera 2 hari x1 = 50.000", kamera.hitungDenda(2, 1) == 50000);
        cek("Denda aksesori 2 hari x3 = 30.000", aksesori.hitungDenda(2, 3) == 30000);
        cek("Denda 0 bila tidak terlambat", kamera.hitungDenda(0, 2) == 0);
        cek("Denda tidak negatif", kamera.hitungDenda(-3, 2) == 0);

        // Transaksi mahasiswa: (100.000 + 20.000) x 3 hari x 80% = 288.000
        Penyewaan p1 = new Penyewaan("T1", LocalDate.of(2026, 12, 1), mhs, petugas);
        p1.tambahDetail(new DetailPenyewaan(kamera, 1));
        p1.tambahDetail(new DetailPenyewaan(aksesori, 1));
        cek("Jatuh tempo mahasiswa = tgl + 3", p1.getJatuhTempo().equals(LocalDate.of(2026, 12, 4)));
        cek("Total sewa mahasiswa 288.000", p1.hitungTotalSewa() == 288000);
        cek("Total unit 2", p1.getTotalUnit() == 2);
        cek("Tepat waktu: denda 0", p1.hitungTotalDenda(LocalDate.of(2026, 12, 4)) == 0);

        // Transaksi umum terlambat 2 hari: kamera 50.000 + aksesori 10.000
        Penyewaan p2 = new Penyewaan("T2", LocalDate.of(2026, 12, 5), umum, petugas);
        p2.tambahDetail(new DetailPenyewaan(new Kamera("KMR002", "Sony", 4, 150000), 1));
        p2.tambahDetail(new DetailPenyewaan(new Aksesori("AKS002", "Lensa", 5, 40000), 1));
        cek("Total sewa umum 1.330.000", p2.hitungTotalSewa() == 1330000);
        cek("Terlambat 2 hari", p2.hariTerlambat(LocalDate.of(2026, 12, 14)) == 2);
        cek("Total denda 60.000", p2.hitungTotalDenda(LocalDate.of(2026, 12, 14)) == 60000);
        cek("getTotalDenda konsisten", p2.getTotalDenda() == 60000);
        cek("Kembali lebih awal tidak negatif", p2.hariTerlambat(LocalDate.of(2026, 12, 6)) == 0);

        // F2: setter menolak nilai tidak sah
        tolak("Stok negatif ditolak", () -> kamera.setStok(-1));
        tolak("Nama kosong ditolak", () -> kamera.setNama("  "));
        tolak("Kode kosong ditolak", () -> kamera.setKode(""));
        tolak("Jumlah 0 ditolak", () -> new DetailPenyewaan(kamera, 0));
        tolak("Nama penyewa kosong ditolak", () -> mhs.setNama(""));
        tolak("No HP huruf ditolak", () -> mhs.setNoHp("08ab"));
        tolak("KTP bukan 16 digit ditolak", () -> new Umum(3, "X", "081234567", "123", "Y"));

        // Hash sama dengan SHA2('admin123',256) di MySQL
        cek("SHA-256 admin123", Hash.sha256("admin123")
                .equals("240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9"));

        System.out.println("\nLulus: " + lulus + ", Gagal: " + gagal);
        if (gagal > 0) {
            System.exit(1);
        }
    }

    private static void cek(String nama, boolean kondisi) {
        System.out.println((kondisi ? "[LULUS] " : "[GAGAL] ") + nama);
        if (kondisi) {
            lulus++;
        } else {
            gagal++;
        }
    }

    private static void tolak(String nama, Runnable aksi) {
        try {
            aksi.run();
            cek(nama, false);
        } catch (IllegalArgumentException e) {
            cek(nama, true);
        }
    }
}
