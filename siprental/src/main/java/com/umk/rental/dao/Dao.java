package com.umk.rental.dao;

import java.sql.SQLException;
import java.util.List;

/** Interface generik akses data (F5). Diimplementasikan PenyewaDao dan PerlengkapanDao. */
public interface Dao<T> {
    void simpan(T obj) throws SQLException;

    void ubah(T obj) throws SQLException;

    void hapus(Object kunci) throws SQLException;

    List<T> cariSemua() throws SQLException;
}
