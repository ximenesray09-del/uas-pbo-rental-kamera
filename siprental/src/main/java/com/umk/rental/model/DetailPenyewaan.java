package com.umk.rental.model;

import java.time.LocalDate;

/** Baris detail transaksi. Composition: hidup hanya di dalam Penyewaan. */
public class DetailPenyewaan {
    private Perlengkapan perlengkapan; // tipe superclass -> upcasting
    private int jumlah;
    private LocalDate tglKembali;
    private int denda;

    public DetailPenyewaan() {
    }

    public DetailPenyewaan(Perlengkapan perlengkapan, int jumlah) {
        this.perlengkapan = perlengkapan;
        setJumlah(jumlah);
    }

    /** Biaya sewa baris ini untuk sejumlah hari (sebelum diskon). */
    public int hitungSewa(int lamaHari) {
        return perlengkapan.getHargaSewa() * jumlah * lamaHari;
    }

    /** Denda baris ini; pemanggilan hitungDenda memakai dynamic binding. */
    public int hitungDenda(int hariTerlambat) {
        return perlengkapan.hitungDenda(hariTerlambat, jumlah);
    }

    public Perlengkapan getPerlengkapan() {
        return perlengkapan;
    }

    public void setPerlengkapan(Perlengkapan perlengkapan) {
        this.perlengkapan = perlengkapan;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0");
        }
        this.jumlah = jumlah;
    }

    public LocalDate getTglKembali() {
        return tglKembali;
    }

    public void setTglKembali(LocalDate tglKembali) {
        this.tglKembali = tglKembali;
    }

    public int getDenda() {
        return denda;
    }

    public void setDenda(int denda) {
        this.denda = denda;
    }
}
