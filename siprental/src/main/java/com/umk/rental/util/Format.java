package com.umk.rental.util;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/** Format tampilan rupiah dan tanggal serta parsing input. */
public final class Format {
    private static final DateTimeFormatter TGL = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private Format() {
    }

    public static String rupiah(int nilai) {
        NumberFormat nf = NumberFormat.getInstance(new Locale("id", "ID"));
        return "Rp" + nf.format(nilai);
    }

    public static String tanggal(LocalDate d) {
        return d == null ? "-" : d.format(TGL);
    }

    /** Menerima format dd-MM-yyyy; melempar IllegalArgumentException bila salah. */
    public static LocalDate parseTanggal(String teks) {
        try {
            return LocalDate.parse(teks.trim(), TGL);
        } catch (DateTimeParseException | NullPointerException e) {
            throw new IllegalArgumentException("Format tanggal harus dd-MM-yyyy, contoh 20-12-2026");
        }
    }

    /** Menerima angka bulat positif; melempar IllegalArgumentException bila salah. */
    public static int parseAngka(String teks, String namaField) {
        try {
            return Integer.parseInt(teks.trim());
        } catch (NumberFormatException | NullPointerException e) {
            throw new IllegalArgumentException(namaField + " harus berupa angka");
        }
    }
}
