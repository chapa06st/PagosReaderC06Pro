package com.pagosreader.corp06.services;

import android.content.Context;
import com.pagosreader.corp06.database.DatabaseHelper;
import com.pagosreader.corp06.database.Detector;

import org.json.JSONObject;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * Envía el reporte JSON a TODOS los detectores activos cuya plataforma coincida.
 */
public class WebhookClient {

    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    private static final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(20, java.util.concurrent.TimeUnit.SECONDS)
            .writeTimeout(20, java.util.concurrent.TimeUnit.SECONDS)
            .build();
    private static final ExecutorService pool = Executors.newFixedThreadPool(4);

    public static void enviarATodos(Context ctx, PagoParser.ResultadoPago pago, long timestamp) {
        DatabaseHelper db = new DatabaseHelper(ctx);
        List<Detector> detectores = db.listarDetectores(null);
        for (Detector d : detectores) {
            if (d.activo != 1) continue;
            if (!plataformaHabilitada(d.plataformas, pago.plataforma)) continue;

            pool.execute(() -> enviarUno(ctx, d, pago, timestamp));
        }
    }

    private static boolean plataformaHabilitada(String plataformas, String plataforma) {
        if (plataformas == null || plataformas.isEmpty()) return true;
        String[] arr = plataformas.toLowerCase().split(",");
        for (String s : arr) {
            if (s.trim().equals(plataforma.toLowerCase())) return true;
        }
        return false;
    }

    private static void enviarUno(Context ctx, Detector d, PagoParser.ResultadoPago pago, long timestamp) {
        try {
            JSONObject json = new JSONObject();
            json.put("plataforma", pago.plataforma);
            json.put("codigo", pago.codigo);
            json.put("monto", pago.monto);
            json.put("moneda", pago.moneda);
            json.put("remitente", pago.remitente);
            json.put("mensaje_completo", pago.mensajeCompleto);
            json.put("timestamp", timestamp);

            RequestBody body = RequestBody.create(json.toString(), JSON);
            Request req = new Request.Builder()
                    .url(d.urlWebhook)
                    .addHeader("Authorization", "Bearer " + d.tokenBearer)
                    .addHeader("Accept", "application/json")
                    .post(body)
                    .build();

            Response resp = client.newCall(req).execute();
            int code = resp.code();
            String cuerpo = resp.body() != null ? resp.body().string() : "";
            resp.close();

            String estado;
            if (code == 200 || code == 201) estado = "aprobado";
            else if (code == 409) estado = "aprobado"; // duplicado, ya registrado
            else if (code == 401 || code == 403) estado = "error_token";
            else if (code == 400) estado = "error";
            else estado = "pendiente";

            DatabaseHelper db = new DatabaseHelper(ctx);
            db.insertarPago(pago.plataforma, pago.monto, pago.moneda,
                    pago.remitente, pago.codigo, pago.mensajeCompleto,
                    timestamp, estado, d.id, code + " " + cuerpo);

        } catch (IOException e) {
            DatabaseHelper db = new DatabaseHelper(ctx);
            db.insertarPago(pago.plataforma, pago.monto, pago.moneda,
                    pago.remitente, pago.codigo, pago.mensajeCompleto,
                    timestamp, "pendiente", d.id, "Error de red: " + e.getMessage());
        } catch (Exception e) {
            // error inesperado, no reventar el hilo
        }
    }
}