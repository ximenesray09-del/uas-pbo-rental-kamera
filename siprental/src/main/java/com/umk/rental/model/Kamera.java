package com.umk.rental.model;

/** Kamera: denda Rp25.000 per unit per hari. */
public class Kamera extends Perlengkapan {
    public static final int TARIF_DENDA = 25000;

    public Kamera() {
        super();
    }

    public Kamera(String kode, String nama, int stok, int hargaSewa) {
        super(kode, nama, stok, hargaSewa);
    }

    @Override
    public String getJenis() {
        return "KAMERA";
    }

    @Override
    public int hitungDenda(int hari, int jumlah) {
        return Math.max(hari, 0) * jumlah * TARIF_DENDA;
    }
}
