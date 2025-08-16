package com.example.administrasirs;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.view.Menu;
import android.view.MenuItem;
import androidx.appcompat.app.AlertDialog;

public class DashboardActivity extends AppCompatActivity {

    // Deklarasi LinearLayout sebagai variabel private
    private LinearLayout menu_pasien, menu_dokter, menu_redis,
            menu_rinap, menu_robat, menu_transaksi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Ambil SharedPreferences untuk status login
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        boolean isLoggedIn = prefs.getBoolean("isLoggedIn", false);

        if (!isLoggedIn) {
            // Jika belum login, redirect ke LoginActivity
            Intent intent = new Intent(DashboardActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        } else {
            // Jika sudah login, tampilkan layout dashboard
            setContentView(R.layout.activity_dashboard);

            // Setup Toolbar
            Toolbar toolbar = findViewById(R.id.toolbar);
            setSupportActionBar(toolbar);

            // Ambil username dari SharedPreferences
            String username = prefs.getString("username", "User");

            // Temukan TextView untuk menampilkan ucapan selamat datang
            TextView textViewWelcome = findViewById(R.id.subtitle);
            textViewWelcome.setText("Selamat Datang, " + username);

            // Menambahkan onClickListener untuk masing-masing menu
            initializeViews();
            addMenuListeners();
        }
    }

    // Menampilkan menu di Toolbar
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_toolbar, menu);
        return true;
    }

    // Menangani klik item menu
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.menu_logout) {
            showLogoutConfirmationDialog();
            return true;
        } else {
            return super.onOptionsItemSelected(item);
        }
    }

    // Dialog konfirmasi logout
    private void showLogoutConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setMessage("Apakah Anda yakin ingin logout?")
                .setCancelable(false)
                .setPositiveButton("Ya", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int id) {
                        logout();
                    }
                })
                .setNegativeButton("Tidak", null)
                .show();
    }

    // Fungsi logout
    private void logout() {
        // Hapus status login dan username dari SharedPreferences
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean("isLoggedIn", false);
        editor.remove("username");
        editor.apply();

        // Pindah ke LoginActivity setelah logout
        Intent logoutIntent = new Intent(DashboardActivity.this, LoginActivity.class);
        startActivity(logoutIntent);
        finish();
    }

    // Inisialisasi LinearLayout
    private void initializeViews() {
        menu_pasien = findViewById(R.id.menu_pasien);
        menu_dokter = findViewById(R.id.menu_dokter);
        menu_redis = findViewById(R.id.menu_redis);
        menu_rinap = findViewById(R.id.menu_rinap);
        menu_robat = findViewById(R.id.menu_robat);
        menu_transaksi = findViewById(R.id.menu_transaksi);
    }

    // Menambahkan Intent untuk masing-masing menu
    private void addMenuListeners() {
        menu_pasien.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DashboardActivity.this, PasienActivity.class);
                startActivity(intent);
            }
        });

        menu_dokter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DashboardActivity.this, DokterActivity.class);
                startActivity(intent);
            }
        });


        menu_redis.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DashboardActivity.this, RekMedisActivity.class);
                startActivity(intent);
            }
        });

        menu_rinap.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DashboardActivity.this, RawatInapActivity.class);
                startActivity(intent);
            }
        });

        menu_robat.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DashboardActivity.this, ResepObatActivity.class);
                startActivity(intent);
            }
        });

        menu_transaksi.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DashboardActivity.this, TransaksiActivity.class);
                startActivity(intent);
            }
        });
    }
}