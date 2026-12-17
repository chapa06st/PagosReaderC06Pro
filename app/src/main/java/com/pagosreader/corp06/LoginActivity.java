package com.pagosreader.corp06;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.pagosreader.corp06.database.DatabaseHelper;
import com.pagosreader.corp06.utils.SessionManager;

public class LoginActivity extends AppCompatActivity {

    EditText edtUsuario, edtPassword;
    Button btnLogin;
    TextView txtIrRegistro;
    DatabaseHelper db;
    SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        edtUsuario = findViewById(R.id.edtUsuario);
        edtPassword = findViewById(R.id.edtPassword);
        btnLogin = findViewById(R.id.btnLogin);
        txtIrRegistro = findViewById(R.id.txtIrRegistro);

        db = new DatabaseHelper(this);
        session = new SessionManager(this);

        btnLogin.setOnClickListener(v -> {
            String u = edtUsuario.getText().toString().trim();
            String p = edtPassword.getText().toString().trim();

            if (u.isEmpty() || p.isEmpty()) {
                Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
                return;
            }
            if (db.validarLogin(u, p)) {
                String rol = db.obtenerRol(u);
                session.createSession(u, rol);
                Toast.makeText(this, "Bienvenido " + u, Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, MainActivity.class));
                finish();
            } else {
                Toast.makeText(this, "Usuario o contraseña incorrectos", Toast.LENGTH_SHORT).show();
            }
        });

        txtIrRegistro.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }
}