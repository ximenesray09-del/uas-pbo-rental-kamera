# SIRental - Sistem Informasi Rental Kamera

UAS Praktek Pemrograman Berorientasi Objek (SOB213), Universitas Muria Kudus.
Varian kasus: digit akhir NIM 6/7 = **Rental Kamera** (Penyewa: Mahasiswa/Umum, Perlengkapan: Kamera/Aksesori, Transaksi: Penyewaan + Detail).

## Kebutuhan
- JDK 17 atau lebih baru
- MySQL 8 (atau MariaDB setara), engine InnoDB
- Visual Studio Code + **Extension Pack for Java**
- Maven (disarankan; dependensi: `mysql-connector-j`, `openpdf`)

## Konfigurasi MySQL
1. Jalankan MySQL, lalu impor database dan data contoh:
   ```
   mysql -u root -p < sql/si_rental.sql
   ```
   (script membuat database `si_rental`, 5 tabel, 6 penyewa, 6 perlengkapan, 3 transaksi contoh, 2 petugas)
2. Sesuaikan `src/main/resources/db.properties` bila user/password MySQL berbeda:
   ```
   db.url=jdbc:mysql://localhost:3306/si_rental?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta
   db.user=root
   db.password=
   ```

## Menjalankan
Dari VS Code: buka folder proyek, tunggu Maven selesai mengunduh dependensi, buka `Main.java`, klik **Run**.

Dari terminal:
```
mvn compile exec:java          # jalankan aplikasi GUI
mvn package                    # build jar
java -jar target/siprental-1.0-jar-with-dependencies.jar
```

Demo konsol polymorphism (tanpa database, bukti Hari 1):
```
mvn compile exec:java -Dexec.args="demo"
```

Uji logika tanpa database (tanpa library tambahan):
```
mvn compile
javac -d target/test-classes -cp target/classes src/test/java/com/umk/rental/UjiLogika.java
java -cp target/classes:target/test-classes com.umk.rental.UjiLogika
```

## Akun login contoh
| Username | Password |
|---|---|
| admin | admin123 |
| petugas | petugas123 |

## Aturan bisnis
| Kelas | Batas sewa | Lama sewa | Diskon sewa |
|---|---|---|---|
| Mahasiswa | 2 unit | 3 hari | 20% |
| Umum | 5 unit | 7 hari | 0% |

| Kelas | Denda keterlambatan |
|---|---|
| Kamera | Rp25.000 per unit per hari |
| Aksesori | Rp5.000 per unit per hari |

Total sewa = jumlah (harga sewa x jumlah x lama sewa) x (100 - diskon) / 100.

## Struktur package
```
com.umk.rental
 |- Main, DemoPolimorfisme
 |- model    Penyewa (abstract) <- Mahasiswa, Umum
 |           Perlengkapan (abstract) <- Kamera, Aksesori
 |           Petugas, Penyewaan, DetailPenyewaan
 |- dao      Dao<T> (interface), PenyewaDao, PerlengkapanDao, PetugasDao, PenyewaanDao, LaporanDao
 |- service  PenyewaanService (aturan bisnis + transaksi commit/rollback), AturanBisnisException
 |- util     Koneksi (db.properties), Hash, Format, LaporanPdf (OpenPDF)
 |- view     LoginForm, MenuUtama, FormPenyewa, FormPerlengkapan, FormTransaksi, FormLaporan
```
Form tidak berisi SQL; semua akses data lewat DAO dan aturan bisnis lewat service.

## Git: commit harian
Commit minimal sekali setiap hari dengan pesan `hari-1`, `hari-2`, ... lalu `uas-live` pada Hari 6:
```
git init
git add .
git commit -m "hari-1"
git remote add origin <URL repositori privat>
git push -u origin main
```
