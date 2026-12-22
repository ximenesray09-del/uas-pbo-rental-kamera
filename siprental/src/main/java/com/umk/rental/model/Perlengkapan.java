package com.umk.rental.model;

/**
 * Superclass abstract untuk objek yang disewa (F3, F4 Polymorphism).
 * Rumus denda berbeda per jenis dan ditentukan oleh subclass.
 */
public abstract class Perlengkapan {
    private String kode;
    private String nama;
    private int stok;
    private int hargaSewa; // per unit per hari

    public Perlengkapan() {
    }

    public Perlengkapan(String kode, String nama, int stok, int hargaSewa) {
        setKode(kode);
        setNama(nama);
        setStok(stok);
        setHargaSewa(hargaSewa);
    }

    public abstract String getJenis();

    /** Denda keterlambatan: hari terlambat x jumlah unit x tarif denda jenis ini. */
    public abstract int hitungDenda(int hari, int jumlah);

    public String getKode() {
        return kode;
    }

    public void setKode(String kode) {
        if (kode == null || kode.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode tidak boleh kosong");
        }
        this.kode = kode.trim().toUpperCase();
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama tidak boleh kosong");
        }
        this.nama = nama.trim();
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        if (stok < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif");
        }
        this.stok = stok;
    }

    public int getHargaSewa() {
        return hargaSewa;
    }

    public void setHargaSewa(int hargaSewa) {
        if (hargaSewa < 0) {
            throw new IllegalArgumentException("Harga sewa tidak boleh negatif");
        }
        this.hargaSewa = hargaSewa;
    }

    @Override
    public String toString() {
        return kode + " - " + nama;
    }
}
