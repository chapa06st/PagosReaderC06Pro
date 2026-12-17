package com.pagosreader.corp06.database;

public class Pago {
    public int id;
    public String plataforma;
    public double monto;
    public String moneda;
    public String remitente;
    public String codigo;
    public String mensajeCompleto;
    public long timestamp;
    public String estado;
    public int detectorId;
    public String respuestaHttp;
    public String creadoEn;

    public Pago(int id, String plataforma, double monto, String moneda, String remitente,
                String codigo, String mensajeCompleto, long timestamp, String estado,
                int detectorId, String respuestaHttp, String creadoEn) {
        this.id = id; this.plataforma = plataforma; this.monto = monto;
        this.moneda = moneda; this.remitente = remitente; this.codigo = codigo;
        this.mensajeCompleto = mensajeCompleto; this.timestamp = timestamp;
        this.estado = estado; this.detectorId = detectorId;
        this.respuestaHttp = respuestaHttp; this.creadoEn = creadoEn;
    }
}