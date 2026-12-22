package com.umk.rental.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/** Header transaksi sewa. Aggregation ke Penyewa, association ke Petugas, composition ke detail. */
public class Penyewaan {
    private String no;
    private LocalDate tanggal;
    private LocalDate jatuhTempo;
    private Penyewa penyewa;   // aggregation
    private Petugas petugas;   // association
    private String status = "DISEWA";
    private int totalSewa;
    private final List<DetailPenyewaan> detail = new ArrayList<>(); // composition

    public Penyewaan() {
    }

    public Penyewaan(String no, LocalDate tanggal, Penyewa penyewa, Petugas petugas) {
        this.no = no;
        this.tanggal = tanggal;
        this.penyewa = penyewa;
        this.petugas = petugas;
        // lama sewa ditentukan secara polimorfis oleh jenis penyewa
        this.jatuhTempo = tanggal.plusDays(penyewa.getLamaSewa());
    }

    public void tambahDetail(DetailPenyewaan d) {
        detail.add(d);
    }

    public int getTotalUnit() {
        int total = 0;
        for (DetailPenyewaan d : detail) {
            total += d.getJumlah();
        }
        return total;
    }

    /** Total sewa = jumlah biaya detail x (100 - diskon)/100. Diskon berasal dari subclass Penyewa. */
    public int hitungTotalSewa() {
        int lama = penyewa.getLamaSewa();
        int subtotal = 0;
        for (DetailPenyewaan d : detail) {
            subtotal += d.hitungSewa(lama);
        }
        return subtotal * (100 - penyewa.getDiskonPersen()) / 100;
    }

    public int hariTerlambat(LocalDate tglKembali) {
        long selisih = ChronoUnit.DAYS.between(jatuhTempo, tglKembali);
        return (int) Math.max(selisih, 0);
    }

    /**
     * Menghitung denda semua detail pada tanggal kembali tertentu.
     * Loop atas daftar detail (upcasting ke Perlengkapan), TANPA instanceof / if jenis (F4).
     */
    public int hitungTotalDenda(LocalDate tglKembali) {
        int hari = hariTerlambat(tglKembali);
        int total = 0;
        for (DetailPenyewaan d : detail) {
            d.setTglKembali(tglKembali);
            d.setDenda(d.hitungDenda(hari));
            total += d.getDenda();
        }
        return total;
    }

    /** Total denda dari nilai yang sudah tersimpan di detail. */
    public int getTotalDenda() {
        int total = 0;
        for (DetailPenyewaan d : detail) {
            total += d.getDenda();
        }
        return total;
    }

    public String getNo() {
        return no;
    }

    public void setNo(String no) {
        this.no = no;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDate tanggal) {
        this.tanggal = tanggal;
    }

    public LocalDate getJatuhTempo() {
        return jatuhTempo;
    }

    public void setJatuhTempo(LocalDate jatuhTempo) {
        this.jatuhTempo = jatuhTempo;
    }

    public Penyewa getPenyewa() {
        return penyewa;
    }

    public void setPenyewa(Penyewa penyewa) {
        this.penyewa = penyewa;
    }

    public Petugas getPetugas() {
        return petugas;
    }

    public void setPetugas(Petugas petugas) {
        this.petugas = petugas;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getTotalSewa() {
        return totalSewa;
    }

    public void setTotalSewa(int totalSewa) {
        this.totalSewa = totalSewa;
    }

    public List<DetailPenyewaan> getDetail() {
        return detail;
    }
}
