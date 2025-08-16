package com.example.administrasirs;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.ContentValues;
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

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;

public class AddRekDisActivity extends AppCompatActivity {

    private Koneksi koneksi;
    private EditText etTanggal, etDiagnosa, etTindakan, etCatatan;
    private Spinner spPasien, spDokter;
    private Button btnSave;
    private ArrayList<String> pasienList, dokterList;
    private int selectedPasienId, selectedDokterId;
    private Calendar calendar; // Untuk menyimpan tanggal dan waktu yang dipilih

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_rek_dis);

        // Inisialisasi koneksi database dan view
        koneksi = new Koneksi(this);

        spPasien = findViewById(R.id.addrekpas); // Spinner untuk memilih Pasien
        spDokter = findViewById(R.id.addrekdok); // Spinner untuk memilih Dokter
        etTanggal = findViewById(R.id.tglkunjungan); // Input untuk tanggal kunjungan
        etDiagnosa = findViewById(R.id.addiagnosa); // Input untuk diagnosa
        etTindakan = findViewById(R.id.adtindakan); // Input untuk tindakan
        etCatatan = findViewById(R.id.adcatatan); // Input untuk catatan
        btnSave = findViewById(R.id.btnrekdis); // Tombol simpan

        // Menyiapkan data untuk spinner Pasien
        pasienList = new ArrayList<>();
        loadPasienData(); // Memuat data Pasien ke dalam spinner
        ArrayAdapter<String> pasienAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, pasienList);
        pasienAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spPasien.setAdapter(pasienAdapter);

        // Menyiapkan data untuk spinner Dokter
        dokterList = new ArrayList<>();
        loadDokterData(); // Memuat data Dokter ke dalam spinner
        ArrayAdapter<String> dokterAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, dokterList);
        dokterAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spDokter.setAdapter(dokterAdapter);

        // Spinner untuk memilih Pasien
        spPasien.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parentView, View selectedItemView, int position, long id) {
                selectedPasienId = position + 1; // ID Pasien yang dipilih
            }

            @Override
            public void onNothingSelected(AdapterView<?> parentView) {
                // Do nothing
            }
        });

        // Spinner untuk memilih Dokter
        spDokter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parentView, View selectedItemView, int position, long id) {
                selectedDokterId = position + 1; // ID Dokter yang dipilih
            }

            @Override
            public void onNothingSelected(AdapterView<?> parentView) {
                // Do nothing
            }
        });

        // Kalender untuk memilih tanggal
        calendar = Calendar.getInstance();
        etTanggal.setOnClickListener(v -> {
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH);

            // Membuka DatePickerDialog
            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    AddRekDisActivity.this,
                    (view, year1, month1, dayOfMonth1) -> {
                        calendar.set(year1, month1, dayOfMonth1);
                        // Setelah memilih tanggal, buka TimePickerDialog
                        openTimePickerDialog();
                    },
                    year, month, dayOfMonth
            );
            datePickerDialog.show();
        });

        // Tombol untuk menyimpan data rekam medis
        btnSave.setOnClickListener(v -> {
            String tanggal = etTanggal.getText().toString().trim();
            String diagnosa = etDiagnosa.getText().toString().trim();
            String tindakan = etTindakan.getText().toString().trim();
            String catatan = etCatatan.getText().toString().trim();

            // Validasi input
            if (tanggal.isEmpty() || diagnosa.isEmpty() || tindakan.isEmpty() || catatan.isEmpty() || selectedPasienId == 0 || selectedDokterId == 0) {
                Toast.makeText(this, "Semua kolom harus diisi!", Toast.LENGTH_SHORT).show();
            } else {
                simpanRekamMedis(tanggal, diagnosa, tindakan, catatan);
            }
        });
    }

    private void loadPasienData() {
        // Mengambil daftar pasien dari database
        // Gantilah dengan logika untuk mengambil data dari database Anda
        pasienList.add("Pasien 1");
        pasienList.add("Pasien 2");
        pasienList.add("Pasien 3");
    }

    private void loadDokterData() {
        // Mengambil daftar dokter dari database
        // Gantilah dengan logika untuk mengambil data dari database Anda
        dokterList.add("Dokter A");
        dokterList.add("Dokter B");
        dokterList.add("Dokter C");
    }

    private void openTimePickerDialog() {
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        // Membuka TimePickerDialog
        TimePickerDialog timePickerDialog = new TimePickerDialog(
                AddRekDisActivity.this,
                (view, hourOfDay, minute1) -> {
                    calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    calendar.set(Calendar.MINUTE, minute1);
                    updateDateTimeField();
                },
                hour, minute, true
        );
        timePickerDialog.show();
    }

    private void updateDateTimeField() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        etTanggal.setText(sdf.format(calendar.getTime()));
    }

    private void simpanRekamMedis(String tanggal, String diagnosa, String tindakan, String catatan) {
        SQLiteDatabase db = koneksi.getWritableDatabase();

        // Menyimpan data rekam medis ke dalam database
        ContentValues values = new ContentValues();
        values.put("id_pasien", selectedPasienId);  // ID Pasien yang dipilih
        values.put("id_dokter", selectedDokterId); // ID Dokter yang dipilih
        values.put("tanggal_kunjungan", tanggal);
        values.put("diagnosa", diagnosa);
        values.put("tindakan", tindakan);
        values.put("catatan", catatan);

        long id = db.insert("Rekam_Medis", null, values); // Menyimpan rekam medis

        if (id > 0) {
            // Jika data berhasil disimpan, tampilkan pesan dan kembali ke RekMedisActivity
            Toast.makeText(this, "Rekam Medis berhasil ditambahkan!", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK); // Mengembalikan hasil ke RekMedisActivity
            finish(); // Menutup AddRekDisActivity
        } else {
            // Jika terjadi error saat menyimpan
            Toast.makeText(this, "Gagal menyimpan data!", Toast.LENGTH_SHORT).show();
        }
    }
}