package com.example.administrasirs;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.Toast;
import android.app.AlertDialog;
import android.app.Dialog;
import android.view.WindowManager;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.HashMap;

public class RawatInapActivity extends AppCompatActivity {

    private ListView listRawatInap;
    private ArrayList<HashMap<String, String>> dataRawatInap;
    private String id_rawat_inap; // Untuk menyimpan ID Rawat Inap yang akan dihapus
    private Koneksi koneksi; // Koneksi SQLite

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rawat_inap);

        // Inisialisasi elemen-elemen UI
        listRawatInap = findViewById(R.id.ListRinap);
        dataRawatInap = new ArrayList<>();

        // Inisialisasi koneksi ke SQLite
        koneksi = new Koneksi(this);

        // Sesuaikan padding untuk menghindari tumpang tindih dengan sistem bar
        View rootView = findViewById(R.id.main);
        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Tampilkan data rawat inap di ListView
        tampilkanRawatInap();

        // Floating Action Button untuk menambahkan data rawat inap
        FloatingActionButton fabAddRawatInap = findViewById(R.id.adnap);
        fabAddRawatInap.setOnClickListener(v -> {
            Intent intent = new Intent(RawatInapActivity.this, AddRinapActivity.class);
            startActivity(intent);
        });
    }

    // Menambahkan kode untuk memastikan data diperbarui ketika kembali ke activity
    @Override
    protected void onResume() {
        super.onResume();
        tampilkanRawatInap(); // Memanggil fungsi untuk memuat ulang data
    }

    private void tampilkanRawatInap() {
        dataRawatInap.clear(); // Bersihkan data sebelumnya agar tidak ada data ganda

        // Buka koneksi database
        SQLiteDatabase db = koneksi.getReadableDatabase();

        // Query untuk mendapatkan data rawat inap
        Cursor cursor = db.rawQuery(
                "SELECT ri.id_rawat_inap, p.nama AS pasien, d.nama AS dokter, " +
                        "ri.tanggal_masuk, ri.tanggal_keluar, ri.kamar, ri.status " +
                        "FROM Rawat_Inap ri " +
                        "JOIN Pasien p ON ri.id_pasien = p.id_pasien " +
                        "JOIN Dokter d ON ri.id_dokter = d.id_dokter", null);

        // Masukkan data ke dalam ArrayList
        if (cursor.moveToFirst()) {
            do {
                HashMap<String, String> map = new HashMap<>();
                map.put("id_rawat_inap", cursor.getString(0)); // ID Rawat Inap
                map.put("pasien", cursor.getString(1));   // Nama Pasien
                map.put("dokter", cursor.getString(2));   // Nama Dokter
                map.put("tanggal_masuk", cursor.getString(3)); // Tanggal Masuk
                map.put("tanggal_keluar", cursor.getString(4)); // Tanggal Keluar
                map.put("kamar", cursor.getString(5));    // Kamar
                map.put("status", cursor.getString(6));   // Status
                dataRawatInap.add(map);
            } while (cursor.moveToNext());
        }
        cursor.close();

        // Update ListView dengan data rawat inap
        SimpleAdapter adapter = new SimpleAdapter(
                this,
                dataRawatInap,
                R.layout.list_rinap,
                new String[]{"pasien", "dokter", "tanggal_masuk", "tanggal_keluar", "kamar", "status"},
                new int[]{R.id.pasnip, R.id.doknip, R.id.tglmsknip, R.id.tglklrnip, R.id.kmrnip, R.id.sttsnip}
        );
        listRawatInap.setAdapter(adapter);

        // Klik lama untuk menghapus data
        listRawatInap.setOnItemLongClickListener((parent, view, position, id) -> {
            id_rawat_inap = dataRawatInap.get(position).get("id_rawat_inap");
            tampilkanMenu(); // Tampilkan menu hapus
            return true;
        });
    }

    private void tampilkanMenu() {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.select2); // Layout menu hapus
        dialog.getWindow().setLayout(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.WRAP_CONTENT
        );
        dialog.show();

        Button btnDelete = dialog.findViewById(R.id.btnDelete);
        btnDelete.setOnClickListener(v -> {
            dialog.dismiss();
            hapusRawatInap(); // Hapus data rawat inap
        });
    }

    private void hapusRawatInap() {
        AlertDialog.Builder alert = new AlertDialog.Builder(this);
        alert.setTitle("Hapus Rawat Inap");
        alert.setMessage("Yakin ingin menghapus data rawat inap ini?");
        alert.setPositiveButton("Ya", (dialog, which) -> {
            SQLiteDatabase db = koneksi.getWritableDatabase();
            db.execSQL("DELETE FROM Rawat_Inap WHERE id_rawat_inap = ?", new String[]{id_rawat_inap});
            Toast.makeText(this, "Data rawat inap berhasil dihapus!", Toast.LENGTH_SHORT).show();
            tampilkanRawatInap(); // Refresh data
        });
        alert.setNegativeButton("Tidak", null);
        alert.show();
    }
}