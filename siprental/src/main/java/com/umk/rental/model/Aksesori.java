package com.umk.rental.model;

/** Aksesori: denda Rp5.000 per unit per hari. */
public class Aksesori extends Perlengkapan {
    public static final int TARIF_DENDA = 5000;

    public Aksesori() {
        super();
    }

    public Aksesori(String kode, String nama, int stok, int hargaSewa) {
        super(kode, nama, stok, hargaSewa);
    }

    @Override
    public String getJenis() {
        return "AKSESORI";
    }

    @Override
    public int hitungDenda(int hari, int jumlah) {
        return Math.max(hari, 0) * jumlah * TARIF_DENDA;
    }
}
