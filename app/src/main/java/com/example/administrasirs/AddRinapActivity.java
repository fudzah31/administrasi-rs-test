package com.example.administrasirs;

import android.app.DatePickerDialog;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Calendar;

public class AddRinapActivity extends AppCompatActivity {

    private Spinner spinPasien, spinDokter;
    private EditText tanggalMasuk, tanggalKeluar, kamar, status;
    private Koneksi koneksi;
    private String selectedPasienId, selectedDokterId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_rinap); // Pastikan layout ini benar

        koneksi = new Koneksi(this); // Koneksi ke SQLite

        // Inisialisasi elemen UI
        spinPasien = findViewById(R.id.spinpas);
        spinDokter = findViewById(R.id.spinter);
        tanggalMasuk = findViewById(R.id.addtglmsk);
        tanggalKeluar = findViewById(R.id.addtglklr);
        kamar = findViewById(R.id.addkamar);
        status = findViewById(R.id.addstatus);
        Button btnSimpan = findViewById(R.id.btnrinap);

        // Setup Spinner untuk Pasien dan Dokter
        setupSpinnerPasien();
        setupSpinnerDokter();

        // Set OnClickListener untuk tanggal Masuk
        tanggalMasuk.setOnClickListener(v -> showDatePickerDialog(tanggalMasuk));

        // Set OnClickListener untuk tanggal Keluar
        tanggalKeluar.setOnClickListener(v -> showDatePickerDialog(tanggalKeluar));

        // Tombol Simpan Data
        btnSimpan.setOnClickListener(v -> tambahRawatInap());
    }

    private void setupSpinnerPasien() {
        ArrayList<String> pasienList = new ArrayList<>();
        ArrayList<String> pasienIdList = new ArrayList<>(); // Menyimpan ID Pasien
        SQLiteDatabase db = koneksi.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT id_pasien, nama FROM Pasien", null);
        if (cursor.moveToFirst()) {
            do {
                pasienList.add(cursor.getString(1));  // Menambahkan nama pasien ke list
                pasienIdList.add(cursor.getString(0)); // Menyimpan ID Pasien
            } while (cursor.moveToNext());
        }
        cursor.close();

        ArrayAdapter<String> pasienAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, pasienList);
        spinPasien.setAdapter(pasienAdapter);

        // Listener untuk memilih Pasien
        spinPasien.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parentView, View selectedItemView, int position, long id) {
                selectedPasienId = pasienIdList.get(position);  // Ambil ID Pasien yang dipilih
            }

            @Override
            public void onNothingSelected(AdapterView<?> parentView) {
            }
        });
    }

    private void setupSpinnerDokter() {
        ArrayList<String> dokterList = new ArrayList<>();
        ArrayList<String> dokterIdList = new ArrayList<>(); // Menyimpan ID Dokter
        SQLiteDatabase db = koneksi.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT id_dokter, nama FROM Dokter", null);
        if (cursor.moveToFirst()) {
            do {
                dokterList.add(cursor.getString(1));  // Menambahkan nama dokter ke list
                dokterIdList.add(cursor.getString(0)); // Menyimpan ID Dokter
            } while (cursor.moveToNext());
        }
        cursor.close();

        ArrayAdapter<String> dokterAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, dokterList);
        spinDokter.setAdapter(dokterAdapter);

        // Listener untuk memilih Dokter
        spinDokter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parentView, View selectedItemView, int position, long id) {
                selectedDokterId = dokterIdList.get(position);  // Ambil ID Dokter yang dipilih
            }

            @Override
            public void onNothingSelected(AdapterView<?> parentView) {
            }
        });
    }

    private void showDatePickerDialog(EditText editText) {
        // Membuat instance Calendar untuk tanggal saat ini
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        // Membuka DatePickerDialog
        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    // Format tanggal menjadi YYYY-MM-DD
                    String date = selectedYear + "-" + (selectedMonth + 1) + "-" + selectedDay;
                    editText.setText(date); // Set tanggal yang dipilih ke EditText
                }, year, month, day);

        datePickerDialog.show();  // Menampilkan DatePickerDialog
    }

    private void tambahRawatInap() {
        SQLiteDatabase db = koneksi.getWritableDatabase();

        // SQL untuk menyimpan data ke database Rawat_Inap
        String sql = "INSERT INTO Rawat_Inap (id_pasien, id_dokter, tanggal_masuk, tanggal_keluar, kamar, status) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        db.execSQL(sql, new String[]{
                selectedPasienId,  // ID Pasien
                selectedDokterId,  // ID Dokter
                tanggalMasuk.getText().toString(),
                tanggalKeluar.getText().toString(),
                kamar.getText().toString(),
                status.getText().toString()
        });

        // Menampilkan pesan konfirmasi
        Toast.makeText(this, "Data berhasil ditambahkan!", Toast.LENGTH_SHORT).show();
        finish(); // Kembali ke aktivitas sebelumnya setelah data disimpan
    }
}