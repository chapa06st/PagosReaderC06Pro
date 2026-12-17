package com.pagosreader.corp06;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.pagosreader.corp06.database.DatabaseHelper;

public class RegisterActivity extends AppCompatActivity {

    EditText edtUsuario, edtPassword, edtConfirm;
    Button btnRegistrar;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        edtUsuario = findViewById(R.id.edtUsuarioReg);
        edtPassword = findViewById(R.id.edtPasswordReg);
        edtConfirm = findViewById(R.id.edtConfirmReg);
        btnRegistrar = findViewById(R.id.btnRegistrar);
        db = new DatabaseHelper(this);

        btnRegistrar.setOnClickListener(v -> {
            String u = edtUsuario.getText().toString().trim();
            String p = edtPassword.getText().toString().trim();
            String c = edtConfirm.getText().toString().trim();

            if (u.isEmpty() || p.isEmpty() || c.isEmpty()) {
                Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
                return;
            }
            if (p.length() < 6) {
                Toast.makeText(this, "La contraseña debe tener al menos 6 caracteres", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!p.equals(c)) {
                Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show();
                return;
            }
            if (db.existeUsuario(u)) {
                Toast.makeText(this, "El usuario ya existe", Toast.LENGTH_SHORT).show();
                return;
            }
            long id = db.registrarUsuario(u, p, "operador");
            if (id > 0) {
                Toast.makeText(this, "Usuario registrado con éxito", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Error al registrar", Toast.LENGTH_SHORT).show();
            }
        });
    }
}