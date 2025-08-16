package com.example.administrasirs;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.DatePickerDialog;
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

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;

public class PasienActivity extends AppCompatActivity {

    private Koneksi koneksi;
    private ArrayList<HashMap<String, String>> dataPasien = new ArrayList<>();
    private ListView listpasien;

    public static String id_pasien = ""; // ID Pasien yang dipilih

    private ActivityResultLauncher<Intent> addPasienLauncher;
    private ActivityResultLauncher<Intent> editPasienLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pasien);

        // Menyiapkan Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Inisialisasi
        koneksi = new Koneksi(this);
        listpasien = findViewById(R.id.listpasien);

        // Setup ActivityResultLauncher untuk AddPasienActivity
        addPasienLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        tampilkanPasien();
                    }
                });

        // Setup ActivityResultLauncher untuk EditPasienActivity
        editPasienLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        tampilkanPasien(); // Memuat ulang daftar pasien
                    }
                });

        // Floating Button untuk Tambah Pasien
        findViewById(R.id.fabAdd).setOnClickListener(v -> {
            Intent intent = new Intent(this, AddPasienActivity.class);
            addPasienLauncher.launch(intent);
        });

        // Tombol Pencarian
        EditText searchEditText = findViewById(R.id.etSearch);
        ImageView searchButton = findViewById(R.id.btnSearch);

        searchButton.setOnClickListener(v -> {
            String query = searchEditText.getText().toString().trim();
            if (!query.isEmpty()) {
                cariPasien(query);
            } else {
                tampilkanPasien();
            }
        });

        // Menampilkan data pasien
        tampilkanPasien();
    }

    private void cariPasien(String query) {
        dataPasien.clear();
        SQLiteDatabase db = koneksi.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM Pasien WHERE nama LIKE ?", new String[]{"%" + query + "%"});

        if (cursor.moveToFirst()) {
            do {
                HashMap<String, String> map = new HashMap<>();
                map.put("id_pasien", cursor.getString(0)); // ID Pasien
                map.put("nama", cursor.getString(1)); // Nama
                map.put("jenis_kelamin", cursor.getString(2)); // Jenis Kelamin
                map.put("tanggal_lahir", cursor.getString(3)); // Tanggal Lahir
                map.put("alamat", cursor.getString(4)); // Alamat
                map.put("no_telepon", cursor.getString(5)); // No Telepon
                map.put("tanggal_daftar", cursor.getString(6)); // Tanggal Daftar
                dataPasien.add(map);
            } while (cursor.moveToNext());
        }

        cursor.close();

        SimpleAdapter adapter = new SimpleAdapter(
                this,
                dataPasien,
                R.layout.list_pasien,
                new String[]{"nama", "jenis_kelamin", "tanggal_lahir", "alamat", "no_telepon", "tanggal_daftar"},
                new int[]{R.id.listnama, R.id.jkpasien, R.id.tglpasien, R.id.almtpasien, R.id.telppasien, R.id.daftarpasien}
        );

        listpasien.setAdapter(adapter);
    }

    private void tampilkanPasien() {
        dataPasien.clear();
        SQLiteDatabase db = koneksi.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM Pasien", null);

        if (cursor.moveToFirst()) {
            do {
                HashMap<String, String> map = new HashMap<>();
                map.put("id_pasien", cursor.getString(0)); // ID Pasien
                map.put("nama", cursor.getString(1)); // Nama
                map.put("jenis_kelamin", cursor.getString(2)); // Jenis Kelamin
                map.put("tanggal_lahir", cursor.getString(3)); // Tanggal Lahir
                map.put("alamat", cursor.getString(4)); // Alamat
                map.put("no_telepon", cursor.getString(5)); // No Telepon
                map.put("tanggal_daftar", cursor.getString(6)); // Tanggal Daftar
                dataPasien.add(map);
            } while (cursor.moveToNext());
        }

        cursor.close();

        SimpleAdapter adapter = new SimpleAdapter(
                this,
                dataPasien,
                R.layout.list_pasien,
                new String[]{"nama", "jenis_kelamin", "tanggal_lahir", "alamat", "no_telepon", "tanggal_daftar"},
                new int[]{R.id.listnama, R.id.jkpasien, R.id.tglpasien, R.id.almtpasien, R.id.telppasien, R.id.daftarpasien}
        );

        listpasien.setAdapter(adapter);

        listpasien.setOnItemClickListener((parent, view, position, id) -> {
            id_pasien = dataPasien.get(position).get("id_pasien");
            tampilkanMenu();
        });
    }

    private void tampilkanMenu() {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.select);
        dialog.getWindow().setLayout(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.WRAP_CONTENT
        );
        dialog.show();

        Button btnUpdate = dialog.findViewById(R.id.btnUpdate);
        Button btnDelete = dialog.findViewById(R.id.btnDelete);

        // Kirim ID Pasien ke EditPasienActivity saat tombol Update diklik
        btnUpdate.setOnClickListener(v -> {
            dialog.dismiss();
            Intent intent = new Intent(this, EditPasienActivity.class);
            intent.putExtra("id_pasien", id_pasien);  // Kirim ID Pasien
            startActivity(intent);
        });

        btnDelete.setOnClickListener(v -> {
            dialog.dismiss();
            hapusPasien();
        });
    }

    private void hapusPasien() {
        AlertDialog.Builder alert = new AlertDialog.Builder(this);
        alert.setTitle("Hapus Pasien");
        alert.setMessage("Yakin ingin menghapus data pasien ini?");
        alert.setPositiveButton("Ya", (dialog, which) -> {
            SQLiteDatabase db = koneksi.getWritableDatabase();
            db.execSQL("DELETE FROM Pasien WHERE id_pasien = ?", new String[]{id_pasien});
            Toast.makeText(this, "Data pasien berhasil dihapus!", Toast.LENGTH_SHORT).show();
            tampilkanPasien();
        });
        alert.setNegativeButton("Tidak", null);
        alert.show();
    }
}