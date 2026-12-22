package com.umk.rental.model;

/** Penyewa mahasiswa: batas 2 unit, lama 3 hari, diskon 20%. */
public class Mahasiswa extends Penyewa {
    private String nim;
    private String prodi;

    public Mahasiswa() {
        super();
    }

    public Mahasiswa(int id, String nama, String noHp, String nim, String prodi) {
        super(id, nama, noHp); // F3: super(...)
        setNim(nim);
        setProdi(prodi);
    }

    @Override
    public String getJenis() {
        return "MAHASISWA";
    }

    @Override
    public int getBatasSewa() {
        return 2;
    }

    @Override
    public int getLamaSewa() {
        return 3;
    }

    @Override
    public int getDiskonPersen() {
        return 20;
    }

    public String getNim() {
        return nim;
    }

    public void setNim(String nim) {
        if (nim == null || nim.trim().isEmpty()) {
            throw new IllegalArgumentException("NIM tidak boleh kosong");
        }
        this.nim = nim.trim();
    }

    public String getProdi() {
        return prodi;
    }

    public void setProdi(String prodi) {
        if (prodi == null || prodi.trim().isEmpty()) {
            throw new IllegalArgumentException("Prodi tidak boleh kosong");
        }
        this.prodi = prodi.trim();
    }
}
