package com.pagosreader.corp06.fragments;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.pagosreader.corp06.R;
import com.pagosreader.corp06.adapters.PagoAdapter;
import com.pagosreader.corp06.database.DatabaseHelper;
import com.pagosreader.corp06.database.Pago;

import java.util.ArrayList;
import java.util.List;

public class PagosFragment extends Fragment {

    private DatabaseHelper db;
    private ListView listView;
    private EditText edtBuscar;
    private RadioGroup rgFiltro;
    private List<Pago> lista = new ArrayList<>();
    private PagoAdapter adapter;
    private String estadoActual = "todos";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_pagos, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);
        db = new DatabaseHelper(getContext());

        listView = v.findViewById(R.id.listPagos);
        edtBuscar = v.findViewById(R.id.edtBuscarPago);
        rgFiltro = v.findViewById(R.id.rgFiltroPagos);

        adapter = new PagoAdapter(getContext(), lista, new PagoAdapter.OnPagoAction() {
            @Override public void onReenviar(Pago p) { confirmarReenviar(p); }
            @Override public void onEliminar(Pago p) { confirmarEliminar(p); }
        });
        listView.setAdapter(adapter);

        rgFiltro.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbAprobados) estadoActual = "aprobado";
            else if (checkedId == R.id.rbPendientes) estadoActual = "pendiente";
            else estadoActual = "todos";
            cargar();
        });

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
        lista.addAll(db.listarPagos(filtro, estadoActual));
        adapter.notifyDataSetChanged();
    }

    private void confirmarEliminar(Pago p) {
        new AlertDialog.Builder(getContext())
                .setTitle("Eliminar pago")
                .setMessage("¿Eliminar el registro de " + p.remitente + " por S/ " + p.monto + "?")
                .setPositiveButton("Sí", (d, w) -> {
                    db.eliminarPago(p.id);
                    cargar();
                    Toast.makeText(getContext(), "Pago eliminado", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void confirmarReenviar(Pago p) {
        new AlertDialog.Builder(getContext())
                .setTitle("Reenviar pago")
                .setMessage("¿Reenviar este pago a todas las webs activas?")
                .setPositiveButton("Reenviar", (d, w) -> {
                    // TODO: lógica de reenvío (lo conectamos con WebhookClient)
                    Toast.makeText(getContext(), "Reenvío encolado (en construcción)", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}