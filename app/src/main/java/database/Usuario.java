package com.pagosreader.corp06.database;

public class Usuario {
    public int id;
    public String usuario;
    public String password;
    public String rol;
    public int activo;
    public String creadoEn;

    public Usuario(int id, String usuario, String password, String rol, int activo, String creadoEn) {
        this.id = id; this.usuario = usuario; this.password = password;
        this.rol = rol; this.activo = activo; this.creadoEn = creadoEn;
    }
}