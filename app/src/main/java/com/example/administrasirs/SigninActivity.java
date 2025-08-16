package com.example.administrasirs;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class SigninActivity extends AppCompatActivity {

    private EditText etName, etPhone, etPassword, etConfirmPassword;
    private Button btnRegister;
    private TextView tvLogin;
    private SQLiteDatabase database;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_signin);

        // Menangani padding untuk inset sistem
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Inisialisasi View
        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnRegister = findViewById(R.id.btnRegister);
        tvLogin = findViewById(R.id.tvLogin);

        // Membuka koneksi database melalui kelas Koneksi
        Koneksi koneksi = new Koneksi(this);
        database = koneksi.getWritableDatabase();

        // Tombol Register
        btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = etName.getText().toString().trim();
                String phone = etPhone.getText().toString().trim();
                String password = etPassword.getText().toString().trim();
                String confirmPassword = etConfirmPassword.getText().toString().trim();

                if (validateInput(name, phone, password, confirmPassword)) {
                    // Simpan data ke database
                    if (registerUser(name, phone, password)) {
                        Toast.makeText(SigninActivity.this, "Pendaftaran berhasil!", Toast.LENGTH_SHORT).show();

                        // Navigasi ke LoginActivity
                        Intent intent = new Intent(SigninActivity.this, LoginActivity.class);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(SigninActivity.this, "Pendaftaran gagal! Nomor telepon sudah terdaftar.", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });

        // Navigasi ke LoginActivity saat klik TextView SignIn
        tvLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(SigninActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }

    // Validasi input
    private boolean validateInput(String name, String phone, String password, String confirmPassword) {
        if (name.isEmpty() || phone.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "Semua field harus diisi!", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, "Password dan Konfirmasi Password tidak cocok!", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    // Simpan user baru ke database
    private boolean registerUser(String username, String phone, String password) {
        try {
            ContentValues values = new ContentValues();
            values.put("username", username);
            values.put("no_telp", phone);
            values.put("password", password);

            // Insert ke tabel user
            long result = database.insert("user", null, values);
            return result != -1; // Berhasil jika result bukan -1
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (database != null && database.isOpen()) {
            database.close(); // Menutup database saat activity dihancurkan
        }
    }
}