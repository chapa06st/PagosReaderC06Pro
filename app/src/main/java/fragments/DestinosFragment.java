package com.pagosreader.corp06.fragments;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.pagosreader.corp06.R;
import com.pagosreader.corp06.adapters.AppFiltroAdapter;
import com.pagosreader.corp06.database.AppFiltro;
import com.pagosreader.corp06.database.DatabaseHelper;

import java.util.ArrayList;
import java.util.List;

public class DestinosFragment extends Fragment {

    private DatabaseHelper db;
    private ListView listView;
    private EditText edtBuscar;
    private ImageButton btnAgregar;
    private List<AppFiltro> lista = new ArrayList<>();
    private AppFiltroAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_destinos, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);
        db = new DatabaseHelper(getContext());

        listView = v.findViewById(R.id.listApps);
        edtBuscar = v.findViewById(R.id.edtBuscarApp);
        btnAgregar = v.findViewById(R.id.btnAgregarApp);

        adapter = new AppFiltroAdapter(getContext(), lista, new AppFiltroAdapter.OnAppAction() {
            @Override
            public void onToggle(AppFiltro a, boolean activo) {
                db.toggleAppActivo(a.id, activo ? 1 : 0);
                a.activo = activo ? 1 : 0;
            }
            @Override public void onEditar(AppFiltro a) { mostrarDialogo(a); }
            @Override public void onEliminar(AppFiltro a) { confirmarEliminar(a); }
        });
        listView.setAdapter(adapter);

        btnAgregar.setOnClickListener(vw -> mostrarDialogo(null));

        edtBuscar.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { cargar(); }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        cargar();
    }

    private void cargar() {
        String filtro = edtBuscar.getText().toString().trim();
        lista.clear();
        lista.addAll(db.listarApps(filtro));
        adapter.notifyDataSetChanged();
    }

    private void confirmarEliminar(AppFiltro a) {
        new AlertDialog.Builder(getContext())
                .setTitle("Eliminar app")
                .setMessage("¿Eliminar '" + a.nombreApp + "' del filtro?")
                .setPositiveButton("Sí, eliminar", (d, w) -> {
                    db.eliminarApp(a.id);
                    cargar();
                    Toast.makeText(getContext(), "App eliminada", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void mostrarDialogo(AppFiltro existente) {
        View dv = LayoutInflater.from(getContext()).inflate(R.layout.dialog_app, null);
        EditText edtPkg = dv.findViewById(R.id.edtPackage);
        EditText edtNombre = dv.findViewById(R.id.edtNombreApp);
        EditText edtPalabras = dv.findViewById(R.id.edtPalabras);

        if (existente != null) {
            edtPkg.setText(existente.packageName);
            edtNombre.setText(existente.nombreApp);
            edtPalabras.setText(existente.palabrasClave);
            edtPkg.setEnabled(false); // no cambiar package al editar
        }

        new AlertDialog.Builder(getContext())
                .setTitle(existente == null ? "Agregar App" : "Editar App")
                .setView(dv)
                .setPositiveButton("Guardar", (dialog, which) -> {
                    String pkg = edtPkg.getText().toString().trim();
                    String nombre = edtNombre.getText().toString().trim();
                    String palabras = edtPalabras.getText().toString().trim();

                    if (TextUtils.isEmpty(pkg) || TextUtils.isEmpty(nombre)) {
                        Toast.makeText(getContext(), "Paquete y nombre son obligatorios", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (existente == null) {
                        db.insertarApp(pkg, nombre, 1, palabras);
                        Toast.makeText(getContext(), "App agregada", Toast.LENGTH_SHORT).show();
                    } else {
                        db.actualizarApp(existente.id, nombre, palabras);
                        Toast.makeText(getContext(), "App actualizada", Toast.LENGTH_SHORT).show();
                    }
                    cargar();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}