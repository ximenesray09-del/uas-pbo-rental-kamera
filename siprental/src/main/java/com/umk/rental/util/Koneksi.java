package com.umk.rental.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Satu-satunya class yang membuat koneksi JDBC. Konfigurasi dibaca dari db.properties. */
public final class Koneksi {
    private static final Properties PROP = new Properties();

    static {
        try (InputStream in = Koneksi.class.getResourceAsStream("/db.properties")) {
            if (in != null) {
                PROP.load(in);
            }
        } catch (IOException e) {
            System.err.println("Gagal membaca db.properties: " + e.getMessage());
        }
    }

    private Koneksi() {
    }

    /** Membuat koneksi baru; pemanggil wajib menutupnya (try-with-resources). */
    public static Connection getKoneksi() throws SQLException {
        String url = PROP.getProperty("db.url");
        if (url == null) {
            throw new SQLException("File db.properties tidak ditemukan atau db.url kosong");
        }
        try {
            return DriverManager.getConnection(url, PROP.getProperty("db.user"), PROP.getProperty("db.password", ""));
        } catch (SQLException e) {
            throw new SQLException("Tidak dapat terhubung ke MySQL. Pastikan MySQL berjalan dan "
                    + "konfigurasi db.properties benar. (" + e.getMessage() + ")", e);
        }
    }
}
