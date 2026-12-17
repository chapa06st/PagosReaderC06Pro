package com.pagosreader.corp06.services;

import android.app.Notification;
import android.os.Bundle;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import android.util.Log;

import com.pagosreader.corp06.database.AppFiltro;
import com.pagosreader.corp06.database.DatabaseHelper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PagosNotificationListenerService extends NotificationListenerService {

    private static final String TAG = "PagosListener";
    private final Map<String, Long> ultimasNotif = new HashMap<>();
    private static final long VENTANA_DEDUP_MS = 4000;

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        super.onNotificationPosted(sbn);
        if (sbn == null) return;

        Notification notif = sbn.getNotification();
        if (notif == null || notif.extras == null) return;

        String pkg = sbn.getPackageName();

        // Filtro de apps habilitadas
        DatabaseHelper db = new DatabaseHelper(this);
        List<AppFiltro> apps = db.listarApps(null);
        boolean habilitado = false;
        for (AppFiltro a : apps) {
            if (a.packageName.equals(pkg) && a.activo == 1) { habilitado = true; break; }
        }
        if (!habilitado) return;

        Bundle extras = notif.extras;
        String title = getStr(extras, Notification.EXTRA_TITLE);
        String text = getStr(extras, Notification.EXTRA_TEXT);
        String bigText = getStr(extras, Notification.EXTRA_BIG_TEXT);
        String textFinal = !bigText.isEmpty() ? bigText : text;

        if (title.isEmpty() && textFinal.isEmpty()) return;

        // Deduplicación
        String key = pkg + "|" + title + "|" + textFinal;
        long now = System.currentTimeMillis();
        Long last = ultimasNotif.get(key);
        if (last != null && (now - last) < VENTANA_DEDUP_MS) return;
        ultimasNotif.put(key, now);

        // Parsear
        PagoParser.ResultadoPago pago = PagoParser.parsear(pkg, title, textFinal);
        if (pago == null) return;

        Log.d(TAG, "✅ Pago: " + pago.plataforma + " S/" + pago.monto + " de " + pago.remitente + " cod " + pago.codigo);

        // Guardar SIEMPRE en la BD (aunque no haya web configurada)
        db.insertarPago(
                pago.plataforma, pago.monto, pago.moneda,
                pago.remitente, pago.codigo, pago.mensajeCompleto,
                now / 1000L,
                "detectado", 0, ""
        );

        // Enviar a webs activas
        WebhookClient.enviarATodos(getApplicationContext(), pago, now / 1000L);
    }

    private String getStr(Bundle extras, String key) {
        CharSequence cs = extras.getCharSequence(key);
        return cs == null ? "" : cs.toString();
    }
}