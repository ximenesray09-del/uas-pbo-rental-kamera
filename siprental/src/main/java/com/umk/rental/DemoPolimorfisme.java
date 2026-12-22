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
import com.umk.rental.util.Format;
import java.time.LocalDate;
import java.util.List;

/** Demo konsol (tanpa database): polymorphism, upcasting, dan overriding. Jalankan: java ... Main demo */
public final class DemoPolimorfisme {
    private DemoPolimorfisme() {
    }

    public static void jalankan() {
        // upcasting: variabel bertipe superclass, objek bertipe subclass
        List<Penyewa> penyewa = List.of(
                new Mahasiswa(1, "Andi Pratama", "081234560001", "202351001", "Sistem Informasi"),
                new Umum(2, "Rina Wulandari", "081234560004", "3319010101900001", "Studio Foto"));
        System.out.println("== Aturan per jenis penyewa (overriding) ==");
        for (Penyewa p : penyewa) {
            System.out.println(p + " -> batas " + p.getBatasSewa() + " unit, lama " + p.getLamaSewa()
                    + " hari, diskon " + p.getDiskonPersen() + "%");
        }

        List<Perlengkapan> alat = List.of(
                new Kamera("KMR001", "Canon EOS 1500D", 5, 100000),
                new Aksesori("AKS001", "Tripod Manfrotto", 8, 20000));
        System.out.println("\n== Denda 2 hari, 1 unit (dynamic binding) ==");
        for (Perlengkapan a : alat) {
            System.out.println(a.getJenis() + " " + a.getNama() + ": " + Format.rupiah(a.hitungDenda(2, 1)));
        }

        Penyewaan sewa = new Penyewaan("DEMO-001", LocalDate.of(2026, 12, 5), penyewa.get(1),
                new Petugas(1, "admin", "-", "Admin"));
        for (Perlengkapan a : alat) {
            sewa.tambahDetail(new DetailPenyewaan(a, 1));
        }
        System.out.println("\n== Transaksi umum, kembali terlambat 2 hari ==");
        System.out.println("Jatuh tempo : " + Format.tanggal(sewa.getJatuhTempo()));
        System.out.println("Total sewa  : " + Format.rupiah(sewa.hitungTotalSewa()));
        System.out.println("Total denda : " + Format.rupiah(sewa.hitungTotalDenda(sewa.getJatuhTempo().plusDays(2))));
    }
}
