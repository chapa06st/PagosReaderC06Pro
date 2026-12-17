package com.pagosreader.corp06.fragments;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.pagosreader.corp06.LoginActivity;
import com.pagosreader.corp06.R;
import com.pagosreader.corp06.database.DatabaseHelper;
import com.pagosreader.corp06.database.Pago;
import com.pagosreader.corp06.utils.SessionManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class InicioFragment extends Fragment {

    private DatabaseHelper db;
    private SessionManager session;
    private TextView txtUsuario, txtEstadoServicio, txtEstadoDetalle,
            txtTotalRecibido, txtAprobados, txtNoAprobados, txtPromedio, txtSinPagos;
    private Button btnEstado, btnLogout, btnPermisoNotif, btnPermisoBateria;
    private View viewEstado;
    private ListView listActividad;
    private List<Pago> listaPagos = new ArrayList<>();
    private ArrayAdapter<String> adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_inicio, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);
        db = new DatabaseHelper(getContext());
        session = new SessionManager(getContext());

        txtUsuario = v.findViewById(R.id.txtUsuarioInicio);
        txtEstadoServicio = v.findViewById(R.id.txtEstadoServicio);
        txtEstadoDetalle = v.findViewById(R.id.txtEstadoDetalle);
        txtTotalRecibido = v.findViewById(R.id.txtTotalRecibido);
        txtAprobados = v.findViewById(R.id.txtAprobados);
        txtNoAprobados = v.findViewById(R.id.txtNoAprobados);
        txtPromedio = v.findViewById(R.id.txtPromedio);
        txtSinPagos = v.findViewById(R.id.txtSinPagos);
        btnEstado = v.findViewById(R.id.btnEstadoServicio);
        btnLogout = v.findViewById(R.id.btnLogout);
        btnPermisoNotif = v.findViewById(R.id.btnPermisoNotif);
        btnPermisoBateria = v.findViewById(R.id.btnPermisoBateria);
        viewEstado = v.findViewById(R.id.viewEstadoServicio);
        listActividad = v.findViewById(R.id.listActividadReciente);

        txtUsuario.setText(session.getUsuario());

        adapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_list_item_1);
        listActividad.setAdapter(adapter);

        btnEstado.setOnClickListener(vw -> abrirAjustesNotificaciones());
        btnPermisoNotif.setOnClickListener(vw -> abrirAjustesNotificaciones());
        btnPermisoBateria.setOnClickListener(vw -> pedirIgnorarBateria());

        btnLogout.setOnClickListener(vw -> {
            session.logout();
            Intent i = new Intent(getContext(), LoginActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });
    }

    private void abrirAjustesNotificaciones() {
        try {
            Intent i = new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS);
            startActivity(i);
            Toast.makeText(getContext(),
                    "Activa 'Pagos Reader C06Pro' en la lista", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(getContext(), "No se pudo abrir ajustes", Toast.LENGTH_SHORT).show();
        }
    }

    private void pedirIgnorarBateria() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PowerManager pm = (PowerManager) getContext().getSystemService(Context.POWER_SERVICE);
            if (pm != null && pm.isIgnoringBatteryOptimizations(getContext().getPackageName())) {
                Toast.makeText(getContext(), "Ya estás exento de optimización de batería", Toast.LENGTH_SHORT).show();
                return;
            }
            try {
                Intent i = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
                i.setData(Uri.parse("package:" + getContext().getPackageName()));
                startActivity(i);
            } catch (Exception e) {
                // Fallback a ajustes generales de batería
                Intent i = new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS);
                startActivity(i);
            }
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        cargarDatos();
        verificarServicio();
    }

    private void verificarServicio() {
        boolean activo = false;
        try {
            String enabled = Settings.Secure.getString(
                    getContext().getContentResolver(),
                    "enabled_notification_listeners");
            if (enabled != null && enabled.contains(getContext().getPackageName())) {
                activo = true;
            }
        } catch (Exception e) { }

        if (activo) {
            viewEstado.setBackgroundResource(R.color.green_ok);
            txtEstadoServicio.setText("Servicio Activo");
            txtEstadoDetalle.setText("Leyendo notificaciones...");
            btnEstado.setText("Configurar");
        } else {
            viewEstado.setBackgroundResource(R.color.red_error);
            txtEstadoServicio.setText("Servicio Inactivo");
            txtEstadoDetalle.setText("Toca para habilitar el acceso");
            btnEstado.setText("Activar");
        }
    }

    private void cargarDatos() {
        List<Pago> todos = db.listarPagos(null, "todos");
        listaPagos.clear();
        listaPagos.addAll(todos);

        double total = 0;
        int aprobados = 0, noAprobados = 0;
        for (Pago p : todos) {
            if (p.estado.equals("aprobado")) {
                aprobados++;
                total += p.monto;
            } else {
                noAprobados++;
            }
        }
        double promedio = aprobados > 0 ? total / aprobados : 0;

        txtTotalRecibido.setText("S/ " + String.format(Locale.getDefault(), "%.2f", total));
        txtAprobados.setText(String.valueOf(aprobados));
        txtNoAprobados.setText(String.valueOf(noAprobados));
        txtPromedio.setText("S/ " + String.format(Locale.getDefault(), "%.2f", promedio));

        adapter.clear();
        int max = Math.min(5, listaPagos.size());
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
        for (int i = 0; i < max; i++) {
            Pago p = listaPagos.get(i);
            String hora = sdf.format(new Date(p.timestamp * 1000L));
            String linea = p.plataforma.toUpperCase() + "  |  " + p.remitente +
                    "\n" + hora + "  ·  S/ " + String.format(Locale.getDefault(), "%.2f", p.monto) +
                    "  ·  " + p.estado.toUpperCase();
            adapter.add(linea);
        }
        txtSinPagos.setVisibility(listaPagos.isEmpty() ? View.VISIBLE : View.GONE);
    }
}