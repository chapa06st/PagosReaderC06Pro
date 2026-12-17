package com.pagosreader.corp06.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "pagosreader_c06.db";
    private static final int DB_VERSION = 1;

    // Tabla usuarios
    public static final String T_USER = "usuarios";
    public static final String T_DETECTOR = "detectores";
    public static final String T_PAGO = "pagos";
    public static final String T_APP = "apps_filtro";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // USUARIOS
        db.execSQL("CREATE TABLE usuarios (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "usuario TEXT UNIQUE NOT NULL, " +
                "password TEXT NOT NULL, " +
                "rol TEXT NOT NULL DEFAULT 'operador', " +
                "activo INTEGER NOT NULL DEFAULT 1, " +
                "creado_en TEXT NOT NULL)");

        // DETECTORES (Destinos web)
        db.execSQL("CREATE TABLE detectores (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nombre TEXT NOT NULL, " +
                "url_webhook TEXT NOT NULL, " +
                "token_bearer TEXT NOT NULL, " +
                "plataformas TEXT NOT NULL, " + // "yape,plin,binance"
                "activo INTEGER NOT NULL DEFAULT 1, " +
                "creado_en TEXT NOT NULL)");

        // PAGOS (Historial)
        db.execSQL("CREATE TABLE pagos (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "plataforma TEXT NOT NULL, " +
                "monto REAL NOT NULL, " +
                "moneda TEXT NOT NULL, " +
                "remitente TEXT NOT NULL, " +
                "codigo TEXT NOT NULL, " +
                "mensaje_completo TEXT, " +
                "timestamp INTEGER NOT NULL, " +
                "estado TEXT NOT NULL DEFAULT 'pendiente', " +
                "detector_id INTEGER, " +
                "respuesta_http TEXT, " +
                "creado_en TEXT NOT NULL)");

        // APPS / FILTROS
        db.execSQL("CREATE TABLE apps_filtro (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "package_name TEXT UNIQUE NOT NULL, " +
                "nombre_app TEXT NOT NULL, " +
                "activo INTEGER NOT NULL DEFAULT 1, " +
                "palabras_clave TEXT, " +
                "creado_en TEXT NOT NULL)");

        // Usuario admin por defecto
        ContentValues admin = new ContentValues();
        admin.put("usuario", "admin");
        admin.put("password", "123456");
        admin.put("rol", "admin");
        admin.put("activo", 1);
        admin.put("creado_en", now());
        db.insert(T_USER, null, admin);

        // Apps filtro preconfiguradas
        insertApp(db, "com.bcp.innovacxion.yapeapp", "Yape", 1, "yapeó,te envió,recibiste,código de seguridad");
        insertApp(db, "com.bbva.nxt_peru", "BBVA Plin", 1, "plin,te envió,recibiste");
        insertApp(db, "com.binance.dev", "Binance", 1, "Received,Deposit");
        insertApp(db, "com.lemoncash.app", "Lemon Cash", 1, "Recibiste,te envió");
    }

    private void insertApp(SQLiteDatabase db, String pkg, String nombre, int activo, String keywords) {
        ContentValues cv = new ContentValues();
        cv.put("package_name", pkg);
        cv.put("nombre_app", nombre);
        cv.put("activo", activo);
        cv.put("palabras_clave", keywords);
        cv.put("creado_en", now());
        db.insert(T_APP, null, cv);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS usuarios");
        db.execSQL("DROP TABLE IF EXISTS detectores");
        db.execSQL("DROP TABLE IF EXISTS pagos");
        db.execSQL("DROP TABLE IF EXISTS apps_filtro");
        onCreate(db);
    }

    private String now() {
        return new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault())
                .format(new java.util.Date());
    }

    // ================== OPERACIONES CRUD ==================

    // USUARIOS
    public boolean existeUsuario(String usuario) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT id FROM usuarios WHERE usuario = ?", new String[]{usuario});
        boolean existe = c.getCount() > 0;
        c.close();
        return existe;
    }

    public long registrarUsuario(String usuario, String password, String rol) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("usuario", usuario);
        cv.put("password", password);
        cv.put("rol", rol);
        cv.put("activo", 1);
        cv.put("creado_en", now());
        return db.insert(T_USER, null, cv);
    }

    public boolean validarLogin(String usuario, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT id FROM usuarios WHERE usuario = ? AND password = ? AND activo = 1",
                new String[]{usuario, password});
        boolean ok = c.getCount() > 0;
        c.close();
        return ok;
    }

    public String obtenerRol(String usuario) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT rol FROM usuarios WHERE usuario = ?", new String[]{usuario});
        String rol = "operador";
        if (c.moveToFirst()) rol = c.getString(0);
        c.close();
        return rol;
    }

    // DETECTORES (Destinos)
    public long insertarDetector(String nombre, String url, String token, String plataformas) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("nombre", nombre);
        cv.put("url_webhook", url);
        cv.put("token_bearer", token);
        cv.put("plataformas", plataformas);
        cv.put("activo", 1);
        cv.put("creado_en", now());
        return db.insert(T_DETECTOR, null, cv);
    }

    public List<Detector> listarDetectores(String filtro) {
        List<Detector> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c;
        if (filtro == null || filtro.isEmpty()) {
            c = db.rawQuery("SELECT * FROM detectores ORDER BY id DESC", null);
        } else {
            c = db.rawQuery("SELECT * FROM detectores WHERE nombre LIKE ? OR url_webhook LIKE ? ORDER BY id DESC",
                    new String[]{"%" + filtro + "%", "%" + filtro + "%"});
        }
        while (c.moveToNext()) {
            lista.add(new Detector(
                    c.getInt(0), c.getString(1), c.getString(2),
                    c.getString(3), c.getString(4),
                    c.getInt(5), c.getString(6)
            ));
        }
        c.close();
        return lista;
    }

    public int actualizarDetector(int id, String nombre, String url, String token, String plataformas, int activo) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("nombre", nombre);
        cv.put("url_webhook", url);
        cv.put("token_bearer", token);
        cv.put("plataformas", plataformas);
        cv.put("activo", activo);
        return db.update(T_DETECTOR, cv, "id = ?", new String[]{String.valueOf(id)});
    }

    public void toggleDetectorActivo(int id, int activo) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("activo", activo);
        db.update(T_DETECTOR, cv, "id = ?", new String[]{String.valueOf(id)});
    }

    public void eliminarDetector(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(T_DETECTOR, "id = ?", new String[]{String.valueOf(id)});
    }

    public Detector obtenerDetector(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM detectores WHERE id = ?", new String[]{String.valueOf(id)});
        Detector d = null;
        if (c.moveToFirst()) {
            d = new Detector(
                    c.getInt(0), c.getString(1), c.getString(2),
                    c.getString(3), c.getString(4),
                    c.getInt(5), c.getString(6)
            );
        }
        c.close();
        return d;
    }

    // PAGOS (Historial)
    public long insertarPago(String plataforma, double monto, String moneda,
                             String remitente, String codigo, String mensaje,
                             long timestamp, String estado, int detectorId, String http) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("plataforma", plataforma);
        cv.put("monto", monto);
        cv.put("moneda", moneda);
        cv.put("remitente", remitente);
        cv.put("codigo", codigo);
        cv.put("mensaje_completo", mensaje);
        cv.put("timestamp", timestamp);
        cv.put("estado", estado);
        cv.put("detector_id", detectorId);
        cv.put("respuesta_http", http);
        cv.put("creado_en", now());
        return db.insert(T_PAGO, null, cv);
    }

    public List<Pago> listarPagos(String filtro, String estado) {
        List<Pago> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        StringBuilder sql = new StringBuilder("SELECT * FROM pagos WHERE 1=1");
        List<String> args = new ArrayList<>();
        if (filtro != null && !filtro.isEmpty()) {
            sql.append(" AND (remitente LIKE ? OR codigo LIKE ? OR plataforma LIKE ?)");
            args.add("%" + filtro + "%");
            args.add("%" + filtro + "%");
            args.add("%" + filtro + "%");
        }
        if (estado != null && !estado.isEmpty() && !estado.equals("todos")) {
            sql.append(" AND estado = ?");
            args.add(estado);
        }
        sql.append(" ORDER BY id DESC");
        Cursor c = db.rawQuery(sql.toString(), args.toArray(new String[0]));
        while (c.moveToNext()) {
            lista.add(new Pago(
                    c.getInt(0), c.getString(1), c.getDouble(2),
                    c.getString(3), c.getString(4), c.getString(5),
                    c.getString(6), c.getLong(7), c.getString(8),
                    c.getInt(9), c.getString(10), c.getString(11)
            ));
        }
        c.close();
        return lista;
    }

    public int actualizarEstadoPago(int id, String estado, String respuestaHttp) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("estado", estado);
        cv.put("respuesta_http", respuestaHttp);
        return db.update(T_PAGO, cv, "id = ?", new String[]{String.valueOf(id)});
    }

    public void eliminarPago(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(T_PAGO, "id = ?", new String[]{String.valueOf(id)});
    }

    // APPS FILTRO
    public List<AppFiltro> listarApps(String filtro) {
        List<AppFiltro> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c;
        if (filtro == null || filtro.isEmpty()) {
            c = db.rawQuery("SELECT * FROM apps_filtro ORDER BY id DESC", null);
        } else {
            c = db.rawQuery("SELECT * FROM apps_filtro WHERE nombre_app LIKE ? OR package_name LIKE ? ORDER BY id DESC",
                    new String[]{"%" + filtro + "%", "%" + filtro + "%"});
        }
        while (c.moveToNext()) {
            lista.add(new AppFiltro(
                    c.getInt(0), c.getString(1), c.getString(2),
                    c.getInt(3), c.getString(4), c.getString(5)
            ));
        }
        c.close();
        return lista;
    }

    public long insertarApp(String packageName, String nombre, int activo, String keywords) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("package_name", packageName);
        cv.put("nombre_app", nombre);
        cv.put("activo", activo);
        cv.put("palabras_clave", keywords);
        cv.put("creado_en", now());
        return db.insert(T_APP, null, cv);
    }

    public int actualizarApp(int id, String nombre, String keywords) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("nombre_app", nombre);
        cv.put("palabras_clave", keywords);
        return db.update(T_APP, cv, "id = ?", new String[]{String.valueOf(id)});
    }

    public void toggleAppActivo(int id, int activo) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("activo", activo);
        db.update(T_APP, cv, "id = ?", new String[]{String.valueOf(id)});
    }

    public void eliminarApp(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(T_APP, "id = ?", new String[]{String.valueOf(id)});
    }
}