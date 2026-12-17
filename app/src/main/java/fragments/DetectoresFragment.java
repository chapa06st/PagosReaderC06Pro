package com.pagosreader.corp06.fragments;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.pagosreader.corp06.R;
import com.pagosreader.corp06.adapters.DetectorAdapter;
import com.pagosreader.corp06.database.DatabaseHelper;
import com.pagosreader.corp06.database.Detector;

import java.util.ArrayList;
import java.util.List;

public class DetectoresFragment extends Fragment {

    private DatabaseHelper db;
    private ListView listView;
    private EditText edtBuscar;
    private ImageButton btnAgregar;
    private List<Detector> lista = new ArrayList<>();
    private DetectorAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_detectores, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);
        db = new DatabaseHelper(getContext());

        listView = v.findViewById(R.id.listDetectores);
        edtBuscar = v.findViewById(R.id.edtBuscarDetector);
        btnAgregar = v.findViewById(R.id.btnAgregarDetector);

        adapter = new DetectorAdapter(getContext(), lista, new DetectorAdapter.OnDetectorAction() {
            @Override public void onEditar(Detector d) { mostrarDialogo(d); }
            @Override public void onEliminar(Detector d) { confirmarEliminar(d); }
        });
        listView.setAdapter(adapter);

        btnAgregar.setOnClickListener(vw -> mostrarDialogo(null));

        edtBuscar.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                cargar(s.toString());
            }
            @Override public void afterTextChanged(android.text.Editable s) {}
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        cargar(edtBuscar.getText().toString());
    }

    private void cargar(String filtro) {
        lista.clear();
        lista.addAll(db.listarDetectores(filtro));
        adapter.notifyDataSetChanged();
    }

    private void confirmarEliminar(Detector d) {
        new AlertDialog.Builder(getContext())
                .setTitle("Eliminar detector")
                .setMessage("¿Seguro que quieres eliminar '" + d.nombre + "'?")
                .setPositiveButton("Sí, eliminar", (dialog, which) -> {
                    db.eliminarDetector(d.id);
                    cargar(edtBuscar.getText().toString());
                    Toast.makeText(getContext(), "Detector eliminado", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void mostrarDialogo(Detector existente) {
        View dv = LayoutInflater.from(getContext()).inflate(R.layout.dialog_detector, null);
        EditText edtNombre = dv.findViewById(R.id.edtNombre);
        EditText edtUrl = dv.findViewById(R.id.edtUrl);
        EditText edtToken = dv.findViewById(R.id.edtToken);
        CheckBox chkYape = dv.findViewById(R.id.chkYape);
        CheckBox chkPlin = dv.findViewById(R.id.chkPlin);
        CheckBox chkBinance = dv.findViewById(R.id.chkBinance);
        CheckBox chkLemon = dv.findViewById(R.id.chkLemon);
        CheckBox chkActivo = dv.findViewById(R.id.chkActivo);

        if (existente != null) {
            edtNombre.setText(existente.nombre);
            edtUrl.setText(existente.urlWebhook);
            edtToken.setText(existente.tokenBearer);
            chkActivo.setChecked(existente.activo == 1);
            String plats = existente.plataformas == null ? "" : existente.plataformas;
            chkYape.setChecked(plats.contains("yape"));
            chkPlin.setChecked(plats.contains("plin"));
            chkBinance.setChecked(plats.contains("binance"));
            chkLemon.setChecked(plats.contains("lemon"));
        } else {
            chkActivo.setChecked(true);
            chkYape.setChecked(true);
            chkPlin.setChecked(true);
        }

        new AlertDialog.Builder(getContext())
                .setTitle(existente == null ? "Agregar Web" : "Editar Web")
                .setView(dv)
                .setPositiveButton("Guardar", (dialog, which) -> {
                    String nombre = edtNombre.getText().toString().trim();
                    String url = edtUrl.getText().toString().trim();
                    String token = edtToken.getText().toString().trim();

                    if (TextUtils.isEmpty(nombre) || TextUtils.isEmpty(url)) {
                        Toast.makeText(getContext(), "Nombre y URL son obligatorios", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    StringBuilder plataformas = new StringBuilder();
                    if (chkYape.isChecked()) plataformas.append("yape,");
                    if (chkPlin.isChecked()) plataformas.append("plin,");
                    if (chkBinance.isChecked()) plataformas.append("binance,");
                    if (chkLemon.isChecked()) plataformas.append("lemon,");
                    String platsStr = plataformas.toString();
                    if (platsStr.endsWith(",")) platsStr = platsStr.substring(0, platsStr.length() - 1);
                    int activo = chkActivo.isChecked() ? 1 : 0;

                    if (existente == null) {
                        db.insertarDetector(nombre, url, token, platsStr);
                        Toast.makeText(getContext(), "Web agregada", Toast.LENGTH_SHORT).show();
                    } else {
                        db.actualizarDetector(existente.id, nombre, url, token, platsStr, activo);
                        Toast.makeText(getContext(), "Web actualizada", Toast.LENGTH_SHORT).show();
                    }
                    cargar(edtBuscar.getText().toString());
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}