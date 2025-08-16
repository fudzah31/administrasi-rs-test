package com.example.administrasirs;

import static com.example.administrasirs.PasienActivity.id_pasien;

import android.app.DatePickerDialog;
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

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class EditPasienActivity extends AppCompatActivity {

    private Koneksi koneksi;
    private EditText edtNamaPasien, edtTanggalLahir, edtAlamat, edtNoTelepon, edtTanggalDaftar;
    private Spinner spnJenisKelamin;
    private Button btnUbah;
    private String pasienId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_pasien);

        koneksi = new Koneksi(this);

        // Menghubungkan ID dari XML dengan variabel Java
        edtNamaPasien = findViewById(R.id.etnamapas);
        edtTanggalLahir = findViewById(R.id.ettglhrpas);
        edtAlamat = findViewById(R.id.etalmtpas);
        edtNoTelepon = findViewById(R.id.etnotelpas);
        edtTanggalDaftar = findViewById(R.id.etdftarpas);
        spnJenisKelamin = findViewById(R.id.spinnerpas);
        btnUbah = findViewById(R.id.btnUbah);

        // Mengambil ID Pasien dari PasienActivity
        pasienId = id_pasien;

        // Memasukkan data pasien yang dipilih ke dalam form
        populatePasienData(pasienId);

        // Menangani pemilihan tanggal lahir
        edtTanggalLahir.setOnClickListener(v -> showDatePicker(edtTanggalLahir));
        edtTanggalDaftar.setOnClickListener(v -> showDatePicker(edtTanggalDaftar));

        // Menangani klik tombol ubah data
        btnUbah.setOnClickListener(v -> updatePasienData());
    }

    // Menampilkan DatePickerDialog untuk memilih tanggal
    private void showDatePicker(final EditText editText) {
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

    // Mengisi data pasien yang sudah ada ke dalam form
    private void populatePasienData(String pasienId) {
        // Ambil data pasien dari database menggunakan ID Pasien
        SQLiteDatabase db = koneksi.getReadableDatabase();
        String query = "SELECT * FROM Pasien WHERE id_pasien = ?";
        Cursor cursor = db.rawQuery(query, new String[]{pasienId});

        if (cursor.moveToFirst()) {
            edtNamaPasien.setText(cursor.getString(1)); // Nama
            edtTanggalLahir.setText(cursor.getString(3)); // Tanggal Lahir
            edtAlamat.setText(cursor.getString(4)); // Alamat
            edtNoTelepon.setText(cursor.getString(5)); // No Telepon
            edtTanggalDaftar.setText(cursor.getString(6)); // Tanggal Daftar
            // Set Spinner jenis kelamin
            String jenisKelamin = cursor.getString(2);
            setJenisKelaminSpinner(jenisKelamin);
        }
        cursor.close();
    }

    // Menangani pemilihan jenis kelamin untuk spinner
    private void setJenisKelaminSpinner(String jenisKelamin) {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.jenis_kelamin, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnJenisKelamin.setAdapter(adapter);

        // Menyesuaikan pilihan jenis kelamin
        if (jenisKelamin.equals("Laki-laki")) {
            spnJenisKelamin.setSelection(0);  // Index pertama untuk Laki-laki
        } else if (jenisKelamin.equals("Perempuan")) {
            spnJenisKelamin.setSelection(1);  // Index kedua untuk Perempuan
        }
    }

    // Fungsi untuk memperbarui data pasien
    private void updatePasienData () {
        String nama = edtNamaPasien.getText().toString().trim();
        String tanggalLahir = edtTanggalLahir.getText().toString().trim();
        String alamat = edtAlamat.getText().toString().trim();
        String noTelepon = edtNoTelepon.getText().toString().trim();
        String jenisKelamin = spnJenisKelamin.getSelectedItem().toString();
        String tanggalDaftar = edtTanggalDaftar.getText().toString().trim();

        // Validasi input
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

        // Update data ke database
        try (SQLiteDatabase db = koneksi.getWritableDatabase()) {
            db.beginTransaction();
            try {
                ContentValues values = new ContentValues();
                values.put("nama", nama);
                values.put("jenis_kelamin", jenisKelamin);
                values.put("tanggal_lahir", tanggalLahir);
                values.put("alamat", alamat);
                values.put("no_telepon", noTelepon);
                values.put("tanggal_daftar", tanggalDaftar);

                int rowsAffected = db.update("Pasien", values, "id_pasien= ?", new String[]{String.valueOf(id_pasien)});
                if (rowsAffected == 0) {
                    Toast.makeText(this, "Gagal mengubah data pasien!", Toast.LENGTH_SHORT).show();
                } else {
                    db.setTransactionSuccessful();
                    Toast.makeText(this, "Data pasien berhasil diubah.", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                }
            } finally {
                db.endTransaction();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Terjadi kesalahan: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    }
