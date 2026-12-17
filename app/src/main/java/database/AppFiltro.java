package com.pagosreader.corp06.database;

public class AppFiltro {
    public int id;
    public String packageName;
    public String nombreApp;
    public int activo;
    public String palabrasClave;
    public String creadoEn;

    public AppFiltro(int id, String packageName, String nombreApp, int activo,
                     String palabrasClave, String creadoEn) {
        this.id = id; this.packageName = packageName; this.nombreApp = nombreApp;
        this.activo = activo; this.palabrasClave = palabrasClave;
        this.creadoEn = creadoEn;
    }
}