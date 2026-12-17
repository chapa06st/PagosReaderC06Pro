package com.pagosreader.corp06.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.pagosreader.corp06.R;
import com.pagosreader.corp06.database.AppFiltro;

import java.util.List;

public class AppFiltroAdapter extends ArrayAdapter<AppFiltro> {

    public interface OnAppAction {
        void onToggle(AppFiltro a, boolean activo);
        void onEditar(AppFiltro a);
        void onEliminar(AppFiltro a);
    }

    private final OnAppAction listener;

    public AppFiltroAdapter(Context ctx, List<AppFiltro> lista, OnAppAction listener) {
        super(ctx, 0, lista);
        this.listener = listener;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_app, parent, false);
        }
        AppFiltro a = getItem(position);
        if (a == null) return convertView;

        TextView txtNombre = convertView.findViewById(R.id.txtNombreApp);
        TextView txtPackage = convertView.findViewById(R.id.txtPackageApp);
        TextView txtPalabras = convertView.findViewById(R.id.txtPalabrasApp);
        Switch swActivo = convertView.findViewById(R.id.swActivoApp);
        Button btnEditar = convertView.findViewById(R.id.btnEditarApp);
        Button btnEliminar = convertView.findViewById(R.id.btnEliminarApp);

        txtNombre.setText(a.nombreApp);
        txtPackage.setText(a.packageName);
        txtPalabras.setText("Palabras clave: " + (a.palabrasClave == null || a.palabrasClave.isEmpty()
                ? "(ninguna)" : a.palabrasClave));

        swActivo.setOnCheckedChangeListener(null);
        swActivo.setChecked(a.activo == 1);
        swActivo.setOnCheckedChangeListener((btn, checked) -> {
            if (listener != null) listener.onToggle(a, checked);
        });

        btnEditar.setOnClickListener(v -> {
            if (listener != null) listener.onEditar(a);
        });
        btnEliminar.setOnClickListener(v -> {
            if (listener != null) listener.onEliminar(a);
        });

        return convertView;
    }
}