package com.pagosreader.corp06.adapters;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.pagosreader.corp06.R;
import com.pagosreader.corp06.database.Detector;

import java.util.List;

public class DetectorAdapter extends ArrayAdapter<Detector> {

    public interface OnDetectorAction {
        void onEditar(Detector d);
        void onEliminar(Detector d);
    }

    private final OnDetectorAction listener;

    public DetectorAdapter(Context ctx, List<Detector> lista, OnDetectorAction listener) {
        super(ctx, 0, lista);
        this.listener = listener;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_detector, parent, false);
        }
        Detector d = getItem(position);
        if (d == null) return convertView;

        TextView txtNombre = convertView.findViewById(R.id.txtNombreDetector);
        TextView txtEstado = convertView.findViewById(R.id.txtEstadoDetector);
        TextView txtUrl = convertView.findViewById(R.id.txtUrlDetector);
        TextView txtPlat = convertView.findViewById(R.id.txtPlataformasDetector);
        Button btnEditar = convertView.findViewById(R.id.btnEditarDetector);
        Button btnEliminar = convertView.findViewById(R.id.btnEliminarDetector);

        txtNombre.setText(d.nombre);
        txtUrl.setText(d.urlWebhook);
        txtPlat.setText("Plataformas: " + (d.plataformas == null || d.plataformas.isEmpty()
                ? "Todas" : d.plataformas));

        if (d.activo == 1) {
            txtEstado.setText("● Activo");
            txtEstado.setTextColor(Color.parseColor("#22C55E"));
        } else {
            txtEstado.setText("● Inactivo");
            txtEstado.setTextColor(Color.parseColor("#A0A0A0"));
        }

        btnEditar.setOnClickListener(v -> {
            if (listener != null) listener.onEditar(d);
        });
        btnEliminar.setOnClickListener(v -> {
            if (listener != null) listener.onEliminar(d);
        });

        return convertView;
    }
}