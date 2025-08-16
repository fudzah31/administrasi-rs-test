package com.example.administrasirs;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import androidx.annotation.Nullable;

public class Koneksi extends SQLiteOpenHelper {

    // Nama database dan versinya
    private static final String DATABASE_NAME = "AdministrasiRS";
    private static final int DATABASE_VERSION = 3;

    public Koneksi(@Nullable Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Mengaktifkan foreign keys
        db.execSQL("PRAGMA foreign_keys = ON;");

        // Tabel Pasien
        db.execSQL("CREATE TABLE Pasien (" +
                "id_pasien INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nama TEXT, " +
                "jenis_kelamin TEXT, " +
                "tanggal_lahir TEXT, " +
                "alamat TEXT, " +
                "no_telepon TEXT, " +
                "tanggal_daftar TEXT DEFAULT CURRENT_DATE)");

        // Tabel Dokter
        db.execSQL("CREATE TABLE Dokter (" +
                "id_dokter INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nama TEXT, " +
                "jenis_kelamin TEXT, " +
                "spesialis TEXT, " +
                "no_telepon TEXT, " +
                "alamat TEXT)");

        // Tabel Rekam Medis
        db.execSQL("CREATE TABLE Rekam_Medis (" +
                "id_rekam_medis INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "id_pasien INTEGER, " +
                "id_dokter INTEGER, " +
                "tanggal_kunjungan TEXT, " +
                "diagnosa TEXT, " +
                "tindakan TEXT, " +
                "catatan TEXT, " +
                "FOREIGN KEY (id_pasien) REFERENCES Pasien(id_pasien) " +
                "ON DELETE CASCADE ON UPDATE CASCADE, " +
                "FOREIGN KEY (id_dokter) REFERENCES Dokter(id_dokter) " +
                "ON DELETE CASCADE ON UPDATE CASCADE)");

        // Tabel Rawat Inap
        db.execSQL("CREATE TABLE Rawat_Inap (" +
                "id_rawat_inap INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "id_pasien INTEGER, " +
                "id_dokter INTEGER, " +
                "tanggal_masuk TEXT, " +
                "tanggal_keluar TEXT, " +
                "kamar TEXT, " +
                "status TEXT, " +
                "FOREIGN KEY (id_pasien) REFERENCES Pasien(id_pasien) " +
                "ON DELETE CASCADE ON UPDATE CASCADE, " +
                "FOREIGN KEY (id_dokter) REFERENCES Dokter(id_dokter) " +
                "ON DELETE CASCADE ON UPDATE CASCADE)");

        // Tabel Resep Obat
        db.execSQL("CREATE TABLE Resep_Obat (" +
                "id_resep INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "id_rekam_medis INTEGER, " +
                "nama_obat INTEGER, " +
                "jumlah INTEGER, " +
                "dosis TEXT, " +
                "FOREIGN KEY (id_rekam_medis) REFERENCES Rekam_Medis(id_rekam_medis) " +
                "ON DELETE CASCADE ON UPDATE CASCADE)");

        // Tabel Transaksi
        db.execSQL("CREATE TABLE Transaksi (" +
                "id_transaksi INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "id_pasien INTEGER, " +
                "total_biaya REAL, " +
                "tanggal_transaksi TEXT DEFAULT CURRENT_DATE, " +
                "metode_pembayaran TEXT, " +
                "status_pembayaran TEXT, " +
                "FOREIGN KEY (id_pasien) REFERENCES Pasien(id_pasien) " +
                "ON DELETE CASCADE ON UPDATE CASCADE)");

        // Tabel User (Tambahan)
        db.execSQL("CREATE TABLE User (" +
                "id_user INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "username TEXT UNIQUE, " +
                "no_telp TEXT, " +
                "password TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Menghapus tabel jika sudah ada, lalu membuat ulang
        db.execSQL("DROP TABLE IF EXISTS Pasien");
        db.execSQL("DROP TABLE IF EXISTS Dokter");
        db.execSQL("DROP TABLE IF EXISTS Jadwal_Dokter");
        db.execSQL("DROP TABLE IF EXISTS Rekam_Medis");
        db.execSQL("DROP TABLE IF EXISTS Rawat_Inap");
        db.execSQL("DROP TABLE IF EXISTS Manajemen_Obat");
        db.execSQL("DROP TABLE IF EXISTS Resep_Obat");
        db.execSQL("DROP TABLE IF EXISTS Transaksi");
        db.execSQL("DROP TABLE IF EXISTS User"); // Tambahan
        onCreate(db);
    }
}