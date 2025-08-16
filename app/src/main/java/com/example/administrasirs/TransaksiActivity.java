package com.example.administrasirs;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class TransaksiActivity extends AppCompatActivity {

    private Spinner spinnerPasien;
    private EditText edtTotalBiaya, edtMetodePembayaran, edtStatusPembayaran;
    private Button btnSimpanTransaksi;
    private Koneksi koneksi;
    private SQLiteDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transaksi);  // Sesuaikan dengan layout Anda

        // Inisialisasi UI components
        spinnerPasien = findViewById(R.id.spinnerPasien);
        edtTotalBiaya = findViewById(R.id.edtTotalBiaya);
        edtMetodePembayaran = findViewById(R.id.edtMetodePembayaran);
        edtStatusPembayaran = findViewById(R.id.edtStatusPembayaran);
        btnSimpanTransaksi = findViewById(R.id.btnSubmitTransaksi);  // Sesuaikan ID button Anda

        // Inisialisasi koneksi database
        koneksi = new Koneksi(this);
        db = koneksi.getWritableDatabase(); // Membuka database untuk membaca dan menulis

        // Memuat data pasien ke spinner
        loadPasienToSpinner();

        // Event klik tombol simpan transaksi
        btnSimpanTransaksi.setOnClickListener(v -> {
            String totalBiaya = edtTotalBiaya.getText().toString();
            String metodePembayaran = edtMetodePembayaran.getText().toString();
            String statusPembayaran = edtStatusPembayaran.getText().toString();

            if (totalBiaya.isEmpty() || metodePembayaran.isEmpty() || statusPembayaran.isEmpty()) {
                Toast.makeText(TransaksiActivity.this, "Isi semua field!", Toast.LENGTH_SHORT).show();
            } else {
                // Simpan transaksi ke database
                boolean isSaved = addTransaksi(totalBiaya, metodePembayaran, statusPembayaran);

                if (isSaved) {
                    Toast.makeText(TransaksiActivity.this, "Transaksi berhasil disimpan!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(TransaksiActivity.this, "Gagal menyimpan transaksi!", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    // Memuat data pasien ke spinner
    @SuppressLint("Range")
    private void loadPasienToSpinner() {
        Cursor cursor = db.rawQuery("SELECT * FROM Pasien", null);
        if (cursor != null && cursor.moveToFirst()) {
            // Mengambil nama pasien dari database
            String[] pasienList = new String[cursor.getCount()];
            int i = 0;
            do {
                pasienList[i] = cursor.getString(cursor.getColumnIndex("nama"));
                i++;
            } while (cursor.moveToNext());

            // Menampilkan data pasien di spinner
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, pasienList);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerPasien.setAdapter(adapter);

            cursor.close();  // Menutup cursor setelah selesai
        }
    }

    // Menambahkan transaksi ke database
    @SuppressLint("Range")
    private boolean addTransaksi(String totalBiaya, String metodePembayaran, String statusPembayaran) {
        String selectedPasien = spinnerPasien.getSelectedItem().toString();

        // Ambil ID pasien yang dipilih dari spinner
        Cursor cursor = db.rawQuery("SELECT id_pasien FROM Pasien WHERE nama = ?", new String[]{selectedPasien});
        int pasienId = -1;

        if (cursor != null && cursor.moveToFirst()) {
            pasienId = cursor.getInt(cursor.getColumnIndex("id_pasien"));
            cursor.close();
        }

        if (pasienId != -1) {
            // Simpan data transaksi ke dalam database
            ContentValues values = new ContentValues();
            values.put("id_pasien", pasienId);
            values.put("total_biaya", totalBiaya);
            values.put("metode_pembayaran", metodePembayaran);
            values.put("status_pembayaran", statusPembayaran);

            long result = db.insert("Transaksi", null, values);
            return result != -1; // Return true jika berhasil disimpan
        } else {
            return false; // ID pasien tidak ditemukan
        }
    }
}