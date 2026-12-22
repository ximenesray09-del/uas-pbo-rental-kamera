package com.umk.rental.model;

/** Penyewa umum: batas 5 unit, lama 7 hari, tanpa diskon. */
public class Umum extends Penyewa {
    private String noKtp;
    private String instansi;

    public Umum() {
        super();
    }

    public Umum(int id, String nama, String noHp, String noKtp, String instansi) {
        super(id, nama, noHp);
        setNoKtp(noKtp);
        setInstansi(instansi);
    }

    @Override
    public String getJenis() {
        return "UMUM";
    }

    @Override
    public int getBatasSewa() {
        return 5;
    }

    @Override
    public int getLamaSewa() {
        return 7;
    }

    @Override
    public int getDiskonPersen() {
        return 0;
    }

    public String getNoKtp() {
        return noKtp;
    }

    public void setNoKtp(String noKtp) {
        if (noKtp == null || !noKtp.matches("\\d{16}")) {
            throw new IllegalArgumentException("No KTP harus 16 digit angka");
        }
        this.noKtp = noKtp;
    }

    public String getInstansi() {
        return instansi;
    }

    public void setInstansi(String instansi) {
        this.instansi = (instansi == null) ? "" : instansi.trim();
    }
}
