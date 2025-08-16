package com.example.administrasirs;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.ArrayList;
import java.util.HashMap;

public class DokterActivity extends AppCompatActivity {

    private Koneksi koneksi;
    private ArrayList<HashMap<String, String>> dataDokter = new ArrayList<>();
    private ListView listdokter;

    public static String id_dokter = ""; // ID Dokter yang dipilih

    private ActivityResultLauncher<Intent> addDokterLauncher;
    private ActivityResultLauncher<Intent> editDokterLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dokter);

        // Menyiapkan Toolbar
        Toolbar toolbar = findViewById(R.id.tooldok);
        setSupportActionBar(toolbar);

        // Inisialisasi
        koneksi = new Koneksi(this);
        listdokter = findViewById(R.id.listdokter);

        // Setup ActivityResultLauncher untuk AddDokterActivity
        addDokterLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        tampilkanDokter();
                    }
                });

        // Floating Button untuk Tambah Dokter
        findViewById(R.id.AddDok).setOnClickListener(v -> {
            Intent intent = new Intent(this, AddDokterActivity.class);
            addDokterLauncher.launch(intent);
        });

        // Tombol Pencarian
        EditText searchEditText = findViewById(R.id.searcdok);
        ImageView searchButton = findViewById(R.id.btnDok);

        searchButton.setOnClickListener(v -> {
            String query = searchEditText.getText().toString().trim();
            if (!query.isEmpty()) {
                cariDokter(query);
            } else {
                tampilkanDokter();
            }
        });

        // Menampilkan data dokter
        tampilkanDokter();
    }

    private void cariDokter(String query) {
        dataDokter.clear();
        SQLiteDatabase db = koneksi.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM Dokter WHERE nama LIKE ?", new String[]{"%" + query + "%"});
        if (cursor.moveToFirst()) {
            do {
                HashMap<String, String> map = new HashMap<>();
                map.put("id_dokter", cursor.getString(0)); // ID Dokter
                map.put("nama", cursor.getString(1)); // Nama
                map.put("jenis_kelamin", cursor.getString(2));//Jenis Kelamin
                map.put("spesialis", cursor.getString(3)); // Spesialis
                map.put("alamat", cursor.getString(5)); // Alamat
                map.put("no_telepon", cursor.getString(4)); // No Telepon
                dataDokter.add(map);
            } while (cursor.moveToNext());
        }

        cursor.close();

        SimpleAdapter adapter = new SimpleAdapter(
                this,
                dataDokter,
                R.layout.list_dokter,
                new String[]{"nama", "jenis_kelamin", "spesialis", "no_telepon", "alamat"},
                new int[]{R.id.doknama, R.id.jkdok, R.id.spsls, R.id.telpdok, R.id.almtdok}
        );

        listdokter.setAdapter(adapter);
    }

    private void tampilkanDokter() {
        dataDokter.clear();
        SQLiteDatabase db = koneksi.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM Dokter", null);

        if (cursor.moveToFirst()) {
            do {
                HashMap<String, String> map = new HashMap<>();
                map.put("id_dokter", cursor.getString(0)); // ID Dokter
                map.put("nama", cursor.getString(1)); // Nama
                map.put("jenis_kelamin", cursor.getString(2));//Jenis Kelamin
                map.put("spesialis", cursor.getString(3)); // Spesialis
                map.put("alamat", cursor.getString(5)); // Alamat
                map.put("no_telepon", cursor.getString(4)); // No Telepon
                dataDokter.add(map);
            } while (cursor.moveToNext());
        }

        cursor.close();

        SimpleAdapter adapter = new SimpleAdapter(
                this,
                dataDokter,
                R.layout.list_dokter,
                new String[]{"nama", "jenis_kelamin", "spesialis", "no_telepon", "alamat"},
                new int[]{R.id.doknama, R.id.jkdok, R.id.spsls, R.id.telpdok, R.id.almtdok}
        );

        listdokter.setAdapter(adapter);

        // Klik lama untuk membuka dialog hapus
        listdokter.setOnItemLongClickListener((parent, view, position, id) -> {
            id_dokter = dataDokter.get(position).get("id_dokter");
            tampilkanMenu(); // Dialog untuk hapus
            return true;
        });
    }

    private void tampilkanMenu() {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.select2);
        dialog.getWindow().setLayout(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.WRAP_CONTENT
        );
        dialog.show();

        Button btnDelete = dialog.findViewById(R.id.btnDelete);

        // Hapus dokter saat tombol delete diklik
        btnDelete.setOnClickListener(v -> {
            dialog.dismiss();
            hapusDokter();
        });
    }

    private void hapusDokter() {
        AlertDialog.Builder alert = new AlertDialog.Builder(this);
        alert.setTitle("Hapus Dokter");
        alert.setMessage("Yakin ingin menghapus data dokter ini?");
        alert.setPositiveButton("Ya", (dialog, which) -> {
            SQLiteDatabase db = koneksi.getWritableDatabase();
            db.execSQL("DELETE FROM Dokter WHERE id_dokter = ?", new String[]{id_dokter});
            Toast.makeText(this, "Data dokter berhasil dihapus!", Toast.LENGTH_SHORT).show();
            tampilkanDokter();
        });
        alert.setNegativeButton("Tidak", null);
        alert.show();
    }
}
