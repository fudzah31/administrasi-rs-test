package com.example.administrasirs;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AddDokterActivity extends AppCompatActivity {

    private EditText addNamaDok, addSpesialis, addNoTelpDok, addAlmtDok;
    private Spinner addJkDok;
    private Button btnSimpanD;
    private Koneksi koneksi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_dokter);

        // Inisialisasi elemen UI
        addNamaDok = findViewById(R.id.addnamadok);
        addJkDok = findViewById(R.id.addjkdok);
        addSpesialis = findViewById(R.id.addspesialis);
        addNoTelpDok = findViewById(R.id.addnoteldok);
        addAlmtDok = findViewById(R.id.addalmtdok);
        btnSimpanD = findViewById(R.id.btnSimpanD);

        koneksi = new Koneksi(this); // Inisialisasi database helper

        // Tombol Simpan Data
        btnSimpanD.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                simpanDataDokter();
            }
        });
    }

    private void simpanDataDokter() {
        // Ambil input dari pengguna
        String nama = addNamaDok.getText().toString().trim();
        String jk = addJkDok.getSelectedItem().toString();
        String spesialis = addSpesialis.getText().toString().trim();
        String noTelp = addNoTelpDok.getText().toString().trim();
        String alamat = addAlmtDok.getText().toString().trim();

        // Validasi input
        if (nama.isEmpty() || spesialis.isEmpty() || noTelp.isEmpty() || alamat.isEmpty()) {
            Toast.makeText(this, "Semua field wajib diisi!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Simpan data ke database
        SQLiteDatabase db = koneksi.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("nama", nama);
        values.put("jenis_kelamin", jk);
        values.put("spesialis", spesialis);
        values.put("no_telepon", noTelp);
        values.put("alamat", alamat);

        long result = db.insert("Dokter", null, values);

        if (result != -1) {
            Toast.makeText(this, "Data berhasil disimpan!", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK); // Berikan hasil OK ke activity sebelumnya
            finish(); // Tutup aktivitas ini
        } else {
            Toast.makeText(this, "Terjadi kesalahan saat menyimpan data!", Toast.LENGTH_SHORT).show();
        }
    }
}