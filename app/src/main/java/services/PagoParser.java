package com.pagosreader.corp06.services;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PagoParser {

    public static class ResultadoPago {
        public String plataforma;
        public double monto;
        public String moneda;
        public String remitente;
        public String codigo;
        public String mensajeCompleto;
    }

    public static ResultadoPago parsear(String pkg, String title, String text) {
        if (text == null) text = "";
        if (title == null) title = "";
        String completo = (title + " " + text).trim();
        String lower = completo.toLowerCase();

        ResultadoPago r = new ResultadoPago();
        r.plataforma = detectarPlataforma(pkg, lower);
        if (r.plataforma == null) return null;

        r.mensajeCompleto = completo;

        // 1. MONTO
        Pattern pMonto = Pattern.compile("(S/|\\$|USD|USDT|PEN)?\\s*([0-9]+(?:[\\.,][0-9]{1,2})?)");
        Matcher m = pMonto.matcher(completo);
        if (m.find()) {
            String montoStr = m.group(2).replace(",", ".");
            try { r.monto = Double.parseDouble(montoStr); } catch (Exception e) { r.monto = 0; }
            String pre = m.group(1) == null ? "" : m.group(1).toUpperCase();
            if (pre.contains("$") || pre.contains("USD")) r.moneda = "USD";
            else if (pre.contains("USDT")) r.moneda = "USDT";
            else r.moneda = "PEN";
        } else {
            r.monto = 0;
            r.moneda = "PEN";
        }

        // 2. CÓDIGO DE SEGURIDAD
        Pattern pCod = Pattern.compile("(?i)(?:c[oó]d\\.?\\s*(?:de\\s*)?(?:seguridad)?|code)\\s*(?:es)?\\s*[:#]?\\s*([0-9]{3,6})");
        Matcher mc = pCod.matcher(completo);
        if (mc.find()) {
            r.codigo = mc.group(1);
        } else {
            r.codigo = String.valueOf(System.currentTimeMillis() % 1000000);
        }

        // 3. REMITENTE (corregido para "Yape! Nombre te envió")
        String remitente = null;
        Pattern pRem1 = Pattern.compile("(?i)(?:yape!?\\s*)?([A-ZÁÉÍÓÚÑ][\\wÁÉÍÓÚÑáéíóúñ\\*\\s]{1,50}?)\\s+te\\s+(?:envi[oó]|yape[oó])");
        Matcher mr1 = pRem1.matcher(completo);
        if (mr1.find()) {
            remitente = mr1.group(1).trim();
        }

        if (remitente == null) {
            Pattern pRem2 = Pattern.compile("(?i)(?:pago|env[ií]o|recibiste)\\s+de\\s+([A-ZÁÉÍÓÚÑ][\\wÁÉÍÓÚÑáéíóúñ\\*\\s]{1,50}?)(?:\\s+por|\\s+de|\\s+con|\\.|$)");
            Matcher mr2 = pRem2.matcher(completo);
            if (mr2.find()) remitente = mr2.group(1).trim();
        }

        r.remitente = (remitente != null && !remitente.isEmpty()) ? remitente : "Desconocido";
        return r;
    }

    private static String detectarPlataforma(String pkg, String lower) {
        if (pkg == null) pkg = "";
        if (pkg.contains("yape") || lower.contains("yape")) return "yape";
        if (pkg.contains("plin") || lower.contains("plin")) return "plin";
        if (pkg.contains("binance") || lower.contains("binance")) return "binance";
        if (pkg.contains("lemon") || lower.contains("lemon")) return "lemon";
        return null;
    }
}