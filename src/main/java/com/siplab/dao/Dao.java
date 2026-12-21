package com.siplab.dao;

import java.sql.SQLException;
import java.util.List;

/** Kontrak akses data generik (F5). Dipakai ulang oleh AnggotaDao, AlatDao, dan seterusnya. */
public interface Dao<T> {
    void simpan(T t) throws SQLException;

    void ubah(T t) throws SQLException;

    void hapus(T t) throws SQLException;

    List<T> cariSemua() throws SQLException;
}
