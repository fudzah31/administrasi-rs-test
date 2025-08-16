package com.example.administrasirs;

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

import java.util.ArrayList;
import java.util.HashMap;

public class RekMedisActivity extends AppCompatActivity {

    private Koneksi koneksi;
    private ArrayList<HashMap<String, String>> dataRekamMedis = new ArrayList<>();
    private ListView listRekamMedis;

    public static String id_rekam = ""; // ID Rekam Medis yang dipilih

    private ActivityResultLauncher<Intent> addRekamLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rek_medis); // Ganti dengan nama file XML Anda

        // Inisialisasi
        koneksi = new Koneksi(this);
        listRekamMedis = findViewById(R.id.listmedis);

        // Setup ActivityResultLauncher untuk AddRekamMedisActivity
        addRekamLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        tampilkanRekamMedis(); // Menampilkan data setelah kembali dari AddRekDisActivity
                    }
                });

        // Floating Button untuk Tambah Rekam Medis
        findViewById(R.id.adRek).setOnClickListener(v -> {
            Intent intent = new Intent(this, AddRekDisActivity.class);
            addRekamLauncher.launch(intent);
        });

        // Tombol Pencarian
        EditText searchEditText = findViewById(R.id.CarRek);
        ImageView searchButton = findViewById(R.id.btnrek);

        searchButton.setOnClickListener(v -> {
            String query = searchEditText.getText().toString().trim();
            if (!query.isEmpty()) {
                cariRekamMedis(query); // Mencari data sesuai query
            } else {
                tampilkanRekamMedis(); // Menampilkan semua data jika query kosong
            }
        });

        // Menampilkan data rekam medis
        tampilkanRekamMedis();
    }

    private void cariRekamMedis(String query) {
        dataRekamMedis.clear();
        SQLiteDatabase db = koneksi.getReadableDatabase();

        // Query pencarian rekam medis berdasarkan nama pasien atau dokter
        Cursor cursor = db.rawQuery("SELECT rm.id_rekam_medis, p.nama AS pasien, d.nama AS dokter, " +
                "rm.tanggal_kunjungan, rm.diagnosa, rm.tindakan, rm.catatan " +
                "FROM Rekam_Medis rm " +
                "JOIN Pasien p ON rm.id_pasien = p.id_pasien " +
                "JOIN Dokter d ON rm.id_dokter = d.id_dokter " +
                "WHERE p.nama LIKE ? OR d.nama LIKE ?", new String[]{"%" + query + "%", "%" + query + "%"});

        // Iterate over the results and add them to the list
        if (cursor.moveToFirst()) {
            do {
                HashMap<String, String> map = new HashMap<>();
                map.put("id_rekam", cursor.getString(0)); // ID Rekam Medis
                map.put("pasien", cursor.getString(1)); // Nama Pasien
                map.put("dokter", cursor.getString(2)); // Nama Dokter
                map.put("tanggal", cursor.getString(3)); // Tanggal Kunjungan
                map.put("diagnosa", cursor.getString(4)); // Diagnosa
                map.put("tindakan", cursor.getString(5)); // Tindakan
                map.put("catatan", cursor.getString(6)); // Catatan
                dataRekamMedis.add(map);
            } while (cursor.moveToNext());
        }

        cursor.close();

        // Update ListView dengan data hasil pencarian
        SimpleAdapter adapter = new SimpleAdapter(
                this,
                dataRekamMedis,
                R.layout.list_rekdis, // Layout untuk daftar rekam medis
                new String[]{"pasien", "dokter", "tanggal", "diagnosa", "tindakan", "catatan"},
                new int[]{R.id.pasrek, R.id.dokrek, R.id.tglpasrek, R.id.diagrek, R.id.tindakan, R.id.cttn}
        );

        listRekamMedis.setAdapter(adapter);
    }

    private void tampilkanRekamMedis() {
        dataRekamMedis.clear();
        SQLiteDatabase db = koneksi.getReadableDatabase();

        // Query untuk menampilkan semua Rekam Medis
        Cursor cursor = db.rawQuery("SELECT rm.id_rekam_medis, p.nama AS pasien, d.nama AS dokter, " +
                "rm.tanggal_kunjungan, rm.diagnosa, rm.tindakan, rm.catatan " +
                "FROM Rekam_Medis rm " +
                "JOIN Pasien p ON rm.id_pasien = p.id_pasien " +
                "JOIN Dokter d ON rm.id_dokter = d.id_dokter", null);

        // Iterate over the results and add them to the list
        if (cursor.moveToFirst()) {
            do {
                HashMap<String, String> map = new HashMap<>();
                map.put("id_rekam", cursor.getString(0)); // ID Rekam Medis
                map.put("pasien", cursor.getString(1)); // Nama Pasien
                map.put("dokter", cursor.getString(2)); // Nama Dokter
                map.put("tanggal", cursor.getString(3)); // Tanggal Kunjungan
                map.put("diagnosa", cursor.getString(4)); // Diagnosa
                map.put("tindakan", cursor.getString(5)); // Tindakan
                map.put("catatan", cursor.getString(6)); // Catatan
                dataRekamMedis.add(map);
            } while (cursor.moveToNext());
        }

        cursor.close();

        // Update ListView dengan data rekam medis
        SimpleAdapter adapter = new SimpleAdapter(
                this,
                dataRekamMedis,
                R.layout.list_rekdis, // Layout untuk daftar rekam medis
                new String[]{"pasien", "dokter", "tanggal", "diagnosa", "tindakan", "catatan"},
                new int[]{R.id.pasrek, R.id.dokrek, R.id.tglpasrek, R.id.diagrek, R.id.tindakan, R.id.cttn}
        );

        listRekamMedis.setAdapter(adapter);

        // Klik lama untuk membuka dialog hapus
        listRekamMedis.setOnItemLongClickListener((parent, view, position, id) -> {
            id_rekam = dataRekamMedis.get(position).get("id_rekam");
            tampilkanMenu(); // Dialog untuk hapus
            return true;
        });
    }

    private void tampilkanMenu() {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.select2); // Layout untuk dialog
        dialog.getWindow().setLayout(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.WRAP_CONTENT
        );
        dialog.show();

        Button btnDelete = dialog.findViewById(R.id.btnDelete);

        // Hapus rekam medis saat tombol delete diklik
        btnDelete.setOnClickListener(v -> {
            dialog.dismiss();
            hapusRekamMedis();
        });
    }

    private void hapusRekamMedis() {
        AlertDialog.Builder alert = new AlertDialog.Builder(this);
        alert.setTitle("Hapus Rekam Medis");
        alert.setMessage("Yakin ingin menghapus data rekam medis ini?");
        alert.setPositiveButton("Ya", (dialog, which) -> {
            SQLiteDatabase db = koneksi.getWritableDatabase();
            db.execSQL("DELETE FROM Rekam_Medis WHERE id_rekam_medis = ?", new String[]{id_rekam});
            Toast.makeText(this, "Data rekam medis berhasil dihapus!", Toast.LENGTH_SHORT).show();
            tampilkanRekamMedis();
        });
        alert.setNegativeButton("Tidak", null);
        alert.show();
    }
}