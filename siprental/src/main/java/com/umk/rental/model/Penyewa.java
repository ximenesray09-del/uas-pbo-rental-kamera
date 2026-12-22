package com.umk.rental.model;

/**
 * Superclass abstract untuk aktor penyewa (F3 Inheritance, F2 Encapsulation).
 * Aturan batas sewa, lama sewa, dan diskon didefinisikan oleh subclass (F4 Overriding).
 */
public abstract class Penyewa {
    private int id;
    private String nama;
    private String noHp;

    // F1: constructor kosong dan berparameter
    public Penyewa() {
    }

    public Penyewa(int id, String nama, String noHp) {
        this.id = id;
        setNama(nama);
        setNoHp(noHp);
    }

    // ---- aturan bisnis yang di-override subclass ----
    public abstract String getJenis();

    /** Batas jumlah unit perlengkapan dalam satu transaksi. */
    public abstract int getBatasSewa();

    /** Lama sewa (hari) sejak tanggal transaksi. */
    public abstract int getLamaSewa();

    /** Diskon tarif sewa dalam persen (0-100). */
    public abstract int getDiskonPersen();

    // ---- getter / setter (F2) ----
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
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

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        if (noHp == null || !noHp.matches("\\d{8,15}")) {
            throw new IllegalArgumentException("No HP harus berupa angka 8-15 digit");
        }
        this.noHp = noHp;
    }

    @Override
    public String toString() {
        return nama + " (" + getJenis() + ")";
    }
}
