package com.example.administrasirs;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText usernameEditText, passwordEditText;
    private Button btnlogin;
    private TextView tvSignIn;
    private SQLiteDatabase database;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Inisialisasi View
        usernameEditText = findViewById(R.id.usernameEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        btnlogin = findViewById(R.id.btnlogin);
        tvSignIn = findViewById(R.id.tvSignIn);

        // Membuka koneksi database melalui kelas Koneksi
        Koneksi koneksi = new Koneksi(this);
        database = koneksi.getReadableDatabase();

        // Tombol Login
        btnlogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String username = usernameEditText.getText().toString().trim();
                String password = passwordEditText.getText().toString().trim();

                if (validateInput(username, password)) {
                    if (checkUser(username, password)) {
                        // Jika login berhasil, simpan status login dan username
                        saveLoginStatus(true, username);

                        // Navigasi ke Dashboard
                        Intent intent = new Intent(LoginActivity.this, DashboardActivity.class);
                        startActivity(intent);
                        finish();
                    } else {
                        // Login gagal
                        Toast.makeText(LoginActivity.this, "Username atau password salah!", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });

        // Navigasi ke SigninActivity
        tvSignIn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this, SigninActivity.class);
                startActivity(intent);
            }
        });
    }

    // Validasi input
    private boolean validateInput(String username, String password) {
        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Username dan password harus diisi!", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    // Mengecek keberadaan user di database
    private boolean checkUser(String username, String password) {
        String query = "SELECT * FROM User WHERE username = ? AND password = ?";
        Cursor cursor = database.rawQuery(query, new String[]{username, password});

        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    // Menyimpan status login dan username di SharedPreferences
    private void saveLoginStatus(boolean isLoggedIn, String username) {
        getSharedPreferences("UserPrefs", MODE_PRIVATE)
                .edit()
                .putBoolean("isLoggedIn", isLoggedIn)
                .putString("username", username)  // Menyimpan username untuk ditampilkan di Dashboard
                .apply();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (database != null && database.isOpen()) {
            database.close(); // Menutup database saat activity dihancurkan
        }
    }
}