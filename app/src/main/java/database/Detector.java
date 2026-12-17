package com.pagosreader.corp06.database;

public class Detector {
    public int id;
    public String nombre;
    public String urlWebhook;
    public String tokenBearer;
    public String plataformas;
    public int activo;
    public String creadoEn;

    public Detector(int id, String nombre, String urlWebhook, String tokenBearer,
                    String plataformas, int activo, String creadoEn) {
        this.id = id; this.nombre = nombre; this.urlWebhook = urlWebhook;
        this.tokenBearer = tokenBearer; this.plataformas = plataformas;
        this.activo = activo; this.creadoEn = creadoEn;
    }
}