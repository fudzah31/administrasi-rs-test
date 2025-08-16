package com.example.administrasirs;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class AddRobatActivity extends AppCompatActivity {

    private EditText etNamaObat, etJumlah, etDosis;
    private Spinner spRekamMedis;
    private Button btnSave;
    private Koneksi koneksi; // Koneksi ke database

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_robat);

        // Inisialisasi elemen-elemen UI
        etNamaObat = findViewById(R.id.addobt);
        etJumlah = findViewById(R.id.adjmlh);
        etDosis = findViewById(R.id.addosis);
        spRekamMedis = findViewById(R.id.spindis);
        btnSave = findViewById(R.id.btnResep);

        koneksi = new Koneksi(this); // Inisialisasi koneksi database

        // Load data Rekam Medis ke Spinner
        loadRekamMedisToSpinner();

        // Set onClickListener untuk tombol Save
        btnSave.setOnClickListener(v -> saveResepObat());
    }

    private void loadRekamMedisToSpinner() {
        SQLiteDatabase db = koneksi.getReadableDatabase();
        ArrayList<String> rekamMedisList = new ArrayList<>();

        // Query untuk mengambil data Rekam Medis (ID dan Diagnosa)
        String query = "SELECT id_rekam_medis, diagnosa FROM Rekam_Medis";
        Cursor cursor = db.rawQuery(query, null);

        // Menambahkan data ke dalam ArrayList
        if (cursor.moveToFirst()) {
            do {
                @SuppressLint("Range") String rekamMedisId = cursor.getString(cursor.getColumnIndex("id_rekam_medis"));
                @SuppressLint("Range") String diagnosa = cursor.getString(cursor.getColumnIndex("diagnosa"));
                rekamMedisList.add(rekamMedisId + " - " + diagnosa); // Menampilkan ID dan Diagnosa
            } while (cursor.moveToNext());
        }
        cursor.close();

        // Membuat ArrayAdapter untuk spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, rekamMedisList);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spRekamMedis.setAdapter(adapter);
    }

    private void saveResepObat() {
        String namaObat = etNamaObat.getText().toString();
        String jumlah = etJumlah.getText().toString();
        String dosis = etDosis.getText().toString();
        String rekamMedisDetail = spRekamMedis.getSelectedItem().toString(); // ID Rekam Medis dan Diagnosa yang dipilih

        // Memisahkan ID Rekam Medis dan Diagnosa
        String rekamMedisId = rekamMedisDetail.split(" - ")[0]; // Ambil ID Rekam Medis dari string

        // Cek apakah input valid
        if (namaObat.isEmpty() || jumlah.isEmpty() || dosis.isEmpty() || rekamMedisId.isEmpty()) {
            Toast.makeText(this, "Semua kolom harus diisi", Toast.LENGTH_SHORT).show();
        } else {
            SQLiteDatabase db = koneksi.getWritableDatabase();

            // Menyiapkan data untuk disimpan dalam tabel Resep_Obat
            ContentValues values = new ContentValues();
            values.put("id_rekam_medis", rekamMedisId); // Simpan ID Rekam Medis yang benar
            values.put("nama_obat", namaObat);
            values.put("jumlah", Integer.parseInt(jumlah));
            values.put("dosis", dosis);

            // Menyimpan data resep obat
            long result = db.insert("Resep_Obat", null, values);

            if (result != -1) {
                Toast.makeText(this, "Resep Obat berhasil disimpan", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK); // Mengirim hasil OK ke activity sebelumnya
                finish(); // Kembali ke ResepObatActivity setelah data disimpan
            } else {
                Toast.makeText(this, "Gagal menyimpan data resep obat", Toast.LENGTH_SHORT).show();
            }
        }
    }
}