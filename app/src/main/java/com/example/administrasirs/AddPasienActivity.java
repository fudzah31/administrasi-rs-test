package com.example.administrasirs;

import android.app.DatePickerDialog;
import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AddPasienActivity extends AppCompatActivity {

    private EditText edtNamaPasien, edtTanggalLahir, edtAlamat, edtNoTelepon, edtTanggalDaftar;
    private Spinner spnJenisKelamin;
    private Button btnSimpan;

    private Koneksi koneksi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_pasien);

        koneksi = new Koneksi(this);

        edtNamaPasien = findViewById(R.id.addnamapas);
        edtTanggalLahir = findViewById(R.id.adtglahirpas);
        edtAlamat = findViewById(R.id.addalmtpas);
        edtNoTelepon = findViewById(R.id.addnotelpas);
        edtTanggalDaftar = findViewById(R.id.adddftrpas);
        spnJenisKelamin = findViewById(R.id.addjkpas);
        btnSimpan = findViewById(R.id.btnSimpan);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.jenis_kelamin, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnJenisKelamin.setAdapter(adapter);

        edtTanggalLahir.setOnClickListener(v -> showDatePicker(edtTanggalLahir));
        edtTanggalDaftar.setOnClickListener(v -> showDatePicker(edtTanggalDaftar));
        btnSimpan.setOnClickListener(v -> simpanDataPasien());
    }

    private void showDatePicker(EditText editText) {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                    calendar.set(year, month, dayOfMonth);
                    editText.setText(dateFormat.format(calendar.getTime()));
                },
                calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    private void simpanDataPasien() {
        String nama = edtNamaPasien.getText().toString().trim();
        String tanggalLahir = edtTanggalLahir.getText().toString().trim();
        String alamat = edtAlamat.getText().toString().trim();
        String noTelepon = edtNoTelepon.getText().toString().trim();
        String jenisKelamin = spnJenisKelamin.getSelectedItem().toString();
        String tanggalDaftar = edtTanggalDaftar.getText().toString().trim();

        if (nama.isEmpty() || tanggalLahir.isEmpty() || alamat.isEmpty() || noTelepon.isEmpty() || tanggalDaftar.isEmpty()) {
            Toast.makeText(this, "Semua data harus diisi!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (jenisKelamin.equalsIgnoreCase("Pilih jenis kelamin")) {
            Toast.makeText(this, "Pilih jenis kelamin terlebih dahulu!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!noTelepon.matches("\\d{10,}")) {
            Toast.makeText(this, "Nomor telepon minimal 10 digit angka!", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = koneksi.getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues values = new ContentValues();
            values.put("nama", nama);
            values.put("jenis_kelamin", jenisKelamin);
            values.put("tanggal_lahir", tanggalLahir);
            values.put("alamat", alamat);
            values.put("no_telepon", noTelepon);
            values.put("tanggal_daftar", tanggalDaftar);

            long result = db.insert("Pasien", null, values);
            if (result == -1) {
                Toast.makeText(this, "Gagal menambahkan pasien!", Toast.LENGTH_SHORT).show();
            } else {
                db.setTransactionSuccessful();
                Toast.makeText(this, "Pasien berhasil ditambahkan.", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            }
        } finally {
            db.endTransaction();
            db.close();
        }

    }
}
