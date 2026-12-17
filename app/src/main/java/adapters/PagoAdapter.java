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
import com.pagosreader.corp06.database.Pago;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class PagoAdapter extends ArrayAdapter<Pago> {

    public interface OnPagoAction {
        void onReenviar(Pago p);
        void onEliminar(Pago p);
    }

    private final OnPagoAction listener;

    public PagoAdapter(Context ctx, List<Pago> lista, OnPagoAction listener) {
        super(ctx, 0, lista);
        this.listener = listener;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_pago, parent, false);
        }
        Pago p = getItem(position);
        if (p == null) return convertView;

        TextView txtPlataforma = convertView.findViewById(R.id.txtPlataformaPago);
        TextView txtRemitente = convertView.findViewById(R.id.txtRemitentePago);
        TextView txtFecha = convertView.findViewById(R.id.txtFechaPago);
        TextView txtMonto = convertView.findViewById(R.id.txtMontoPago);
        TextView txtCodigo = convertView.findViewById(R.id.txtCodigoPago);
        TextView txtEstado = convertView.findViewById(R.id.txtEstadoPago);
        Button btnReenviar = convertView.findViewById(R.id.btnReenviarPago);
        Button btnEliminar = convertView.findViewById(R.id.btnEliminarPago);

        txtPlataforma.setText(p.plataforma.toUpperCase());
        txtRemitente.setText(p.remitente);
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        txtFecha.setText(sdf.format(new Date(p.timestamp * 1000L)));
        txtMonto.setText("S/ " + String.format(Locale.getDefault(), "%.2f", p.monto));
        txtCodigo.setText("Código: " + p.codigo);

        // Estado con colores
        switch (p.estado.toLowerCase()) {
            case "aprobado":
                txtEstado.setText("APROBADO");
                txtEstado.setTextColor(Color.parseColor("#22C55E"));
                break;
            case "pendiente":
                txtEstado.setText("PENDIENTE");
                txtEstado.setTextColor(Color.parseColor("#F59E0B"));
                break;
            case "error_token":
                txtEstado.setText("ERROR TOKEN");
                txtEstado.setTextColor(Color.parseColor("#EF4444"));
                break;
            default:
                txtEstado.setText(p.estado.toUpperCase());
                txtEstado.setTextColor(Color.parseColor("#EF4444"));
                break;
        }

        btnReenviar.setOnClickListener(v -> {
            if (listener != null) listener.onReenviar(p);
        });
        btnEliminar.setOnClickListener(v -> {
            if (listener != null) listener.onEliminar(p);
        });

        return convertView;
    }
}