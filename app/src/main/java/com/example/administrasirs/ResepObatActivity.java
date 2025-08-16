package com.example.administrasirs;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.Toast;
import android.app.AlertDialog;
import android.app.Dialog;
import android.view.WindowManager;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.HashMap;

public class ResepObatActivity extends AppCompatActivity {

    private ListView listResepObat;
    private ArrayList<HashMap<String, String>> dataResepObat;
    private String id_resep; // ID Resep yang akan dihapus
    private Koneksi koneksi; // Koneksi SQLite
    private SimpleAdapter adapter; // Adapter untuk ListView

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_resep_obat);

        // Inisialisasi elemen UI
        listResepObat = findViewById(R.id.ListRobat);
        FloatingActionButton fabAddResepObat = findViewById(R.id.adres);

        // Inisialisasi data resep obat
        dataResepObat = new ArrayList<>();
        koneksi = new Koneksi(this); // Pastikan koneksi sudah benar

        // Setup Adapter hanya sekali
        adapter = new SimpleAdapter(
                this,
                dataResepObat,
                R.layout.list_resep,
                new String[]{"rekam_medis", "nama_obat", "jumlah", "dosis"},
                new int[]{R.id.lisresepdis, R.id.obtname, R.id.jlhlis, R.id.lisdosis}
        );
        listResepObat.setAdapter(adapter);

        // Tampilkan data resep obat di ListView
        tampilkanResepObat();

        // Floating Action Button untuk menambahkan resep obat baru
        fabAddResepObat.setOnClickListener(v -> {
            Intent intent = new Intent(ResepObatActivity.this, AddRobatActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        tampilkanResepObat(); // Memuat ulang data ketika kembali ke aktivitas ini
    }

    private void tampilkanResepObat() {
        dataResepObat.clear(); // Bersihkan data sebelumnya

        SQLiteDatabase db = koneksi.getReadableDatabase(); // Buka koneksi database

        // Query untuk mengambil data resep obat
        Cursor cursor = db.rawQuery(
                "SELECT ro.id_resep, rm.diagnosa AS rekam_medis, ro.nama_obat, ro.jumlah, ro.dosis " +
                        "FROM Resep_Obat ro " +
                        "JOIN Rekam_Medis rm ON ro.id_rekam_medis = rm.id_rekam_medis", null);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                HashMap<String, String> map = new HashMap<>();
                map.put("id_resep", cursor.getString(0)); // ID Resep
                map.put("rekam_medis", cursor.getString(1)); // Nama Rekam Medis
                map.put("nama_obat", cursor.getString(2)); // Nama Obat
                map.put("jumlah", cursor.getString(3)); // Jumlah Obat
                map.put("dosis", cursor.getString(4)); // Dosis
                dataResepObat.add(map);
            } while (cursor.moveToNext());
        }

        if (cursor != null) {
            cursor.close(); // Selalu tutup cursor setelah selesai digunakan
        }

        // Debug: Cek jumlah data yang diambil
        Log.d("ResepObatActivity", "Jumlah data yang ditemukan: " + dataResepObat.size());

        // Beri tahu adapter bahwa data telah berubah
        adapter.notifyDataSetChanged();

        // Klik lama untuk menghapus data resep obat
        listResepObat.setOnItemLongClickListener((parent, view, position, id) -> {
            id_resep = dataResepObat.get(position).get("id_resep");
            tampilkanMenu(); // Tampilkan dialog hapus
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
            hapusResepObat(); // Panggil fungsi hapus data
        });
    }

    private void hapusResepObat() {
        AlertDialog.Builder alert = new AlertDialog.Builder(this);
        alert.setTitle("Hapus Resep Obat");
        alert.setMessage("Yakin ingin menghapus data resep obat ini?");
        alert.setPositiveButton("Ya", (dialog, which) -> {
            SQLiteDatabase db = koneksi.getWritableDatabase();
            int rowsDeleted = db.delete("Resep_Obat", "id_resep = ?", new String[]{id_resep});
            if (rowsDeleted > 0) {
                Toast.makeText(this, "Data resep obat berhasil dihapus!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Data tidak ditemukan!", Toast.LENGTH_SHORT).show();
            }
            tampilkanResepObat(); // Refresh data setelah penghapusan
        });
        alert.setNegativeButton("Tidak", null);
        alert.show();
    }
}