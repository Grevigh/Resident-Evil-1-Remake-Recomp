package com.game001.shell;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Build;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.RandomAccessFile;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * GAME-001_port — s30 (Shell B4 v1.2): ACTIVIDAD DE LANZAMIENTO «a prueba de
 * cierres». Historia: v1.0 (s28) y v1.1 (s29) se cierran al abrirse en el
 * dispositivo del usuario y NO deja tiempo de pulsar COMPARTIR (la muerte
 * ocurre dentro de super.onCreate / en el hilo nativo, antes de que la UI sea
 * usable). Esta actividad NO carga código nativo al arrancar (es Java puro, no
 * extiende NativeActivity), así que:
 *   1. SIEMPRE se abre y SIEMPRE muestra en pantalla el crash del intento
 *      anterior (GAME001_ultimo_crash.txt) + cola del informe + eventos propios
 *      (GAME001_launcher_log.txt);
 *   2. COMPARTIR funciona sin haber cargado la librería — el usuario puede
 *      enviarnos la caja negra de la muerte anterior aunque la shell muera 100 %
 *      de las veces;
 *   3. PROBAR LIBRERÍA hace System.loadLibrary("game001_port") en try/catch:
 *      si el fallo es Java (UnsatisfiedLinkError), se muestra exacto en pantalla;
 *      si el proceso muere dentro de dlopen, el constructor temprano del .so
 *      (s30) ya dejó la señal en el fichero de crash con ruta candidata;
 *   4. INICIAR SHELL arranca ShellActivity (NativeActivity, lógica v1.1 intacta).
 */
public class LauncherActivity extends Activity {

    private static final String TAG = "GAME-001";
    private TextView status;
    private final Handler ui = new Handler(Looper.getMainLooper());
    private Thread.UncaughtExceptionHandler prevHandler;
    private boolean libCargada = false;
    private String errLib = null;
    private boolean uiMuerta = false;

    private final Runnable refresco = new Runnable() {
        @Override public void run() {
            actualizarEstado();
            if (!uiMuerta) ui.postDelayed(this, 1000);
        }
    };

    /* ---------- ficheros (misma convención que ShellActivity) ---------- */

    private File baseDir() {
        File ext = getExternalFilesDir(null);
        if (ext != null) return ext;
        return getFilesDir();
    }
    private File crashFile()    { return new File(baseDir(), "GAME001_ultimo_crash.txt"); }
    private File informeFile()  { return new File(baseDir(), "GAME001_informe.txt"); }
    private File launcherFile() { return new File(baseDir(), "GAME001_launcher_log.txt"); }

    private void logLauncher(String linea) {
        try {
            FileWriter w = new FileWriter(launcherFile(), true);
            w.append(stamp()).append(" | ").append(linea).append('\n');
            w.close();
        } catch (Throwable t) {
            Log.e(TAG, "logLauncher fallo: " + t);
        }
    }

    private String stamp() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
                .format(new Date());
    }

    /* ---------- lecturas de cola / completo ---------- */

    private String leerCola(File f, int maxChars) {
        try {
            RandomAccessFile raf = new RandomAccessFile(f, "r");
            long len = raf.length();
            long ini = Math.max(0, len - maxChars);
            raf.seek(ini);
            byte[] buf = new byte[(int) (len - ini)];
            raf.readFully(buf);
            raf.close();
            return new String(buf);
        } catch (Throwable t) {
            return null;
        }
    }

    private String leerCompleto(File f, int maxChars) {
        StringBuilder sb = new StringBuilder();
        try {
            BufferedReader r = new BufferedReader(new FileReader(f));
            String line;
            int n = 0;
            while ((line = r.readLine()) != null && n < maxChars) {
                sb.append(line).append('\n');
                n++;
            }
            r.close();
        } catch (Throwable t) {
            return null;
        }
        return sb.length() == 0 ? null : sb.toString();
    }

    /* ---------- UI ---------- */

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prevHandler = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
            @Override public void uncaughtException(Thread t, Throwable e) {
                logLauncher("CRASH JAVA launcher: " + e.getClass().getName()
                        + ": " + e.getMessage());
                if (prevHandler != null) prevHandler.uncaughtException(t, e);
            }
        });
        logLauncher("launcher abierto (v1.9 s38, Port-5c: frontera r5 E-064 + puente RAM E-101)");

        /* --- barra superior fija + texto desplazable + botones --- */
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFF101010);

        TextView titulo = new TextView(this);
        titulo.setText("GAME-001 SHELL B4 v1.9 (s37) — DIAGNÓSTICO\n"
                + "Esta pantalla no carga código nativo y no se cierra sola.");
        titulo.setTextColor(Color.WHITE);
        titulo.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        titulo.setTextSize(12f);
        titulo.setPadding(16, 12, 16, 8);
        root.addView(titulo, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        status = new TextView(this);
        status.setTextColor(0xFF00E676);
        status.setTypeface(Typeface.MONOSPACE);
        status.setTextSize(10f);
        status.setPadding(16, 8, 16, 8);
        ScrollView sc = new ScrollView(this);
        sc.addView(status);
        root.addView(sc, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        root.addView(crearBoton("COMPARTIR INFORME (con el crash de la muerte anterior)",
                0xCC1B5E20, new View.OnClickListener() {
                    @Override public void onClick(View v) { compartir(); }
                }));
        root.addView(crearBoton("PROBAR LIBRERÍA (System.loadLibrary, con captura)",
                0xCC0D47A1, new View.OnClickListener() {
                    @Override public void onClick(View v) { probarLibreria(); }
                }));
        root.addView(crearBoton("INICIAR SHELL (NativeActivity, v1.1 intacta)",
                0xCC4A148C, new View.OnClickListener() {
                    @Override public void onClick(View v) { iniciarShell(); }
                }));

        setContentView(root);
        actualizarEstado();
        ui.postDelayed(refresco, 1000);
    }

    private Button crearBoton(String texto, int color, View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(texto);
        b.setBackgroundColor(color);
        b.setTextColor(Color.WHITE);
        b.setTextSize(12f);
        b.setOnClickListener(l);
        return b;
    }

    private String infoDispositivo() {
        StringBuilder sb = new StringBuilder();
        sb.append("-- DISPOSITIVO (Java) --\n");
        sb.append("  fabricante = ").append(Build.MANUFACTURER).append('\n');
        sb.append("  modelo     = ").append(Build.MODEL).append('\n');
        sb.append("  hardware   = ").append(Build.HARDWARE).append('\n');
        sb.append("  android    = ").append(Build.VERSION.RELEASE)
          .append(" (SDK ").append(Build.VERSION.SDK_INT).append(")\n");
        try {
            sb.append("  patch      = ").append(Build.VERSION.SECURITY_PATCH).append('\n');
        } catch (Throwable ignored) {}
        try {
            sb.append("  abis       = ").append(java.util.Arrays.toString(Build.SUPPORTED_ABIS)).append('\n');
        } catch (Throwable ignored) {}
        return sb.toString();
    }

    private void actualizarEstado() {
        if (status == null || uiMuerta) return;
        try {
            StringBuilder sb = new StringBuilder();
            sb.append(infoDispositivo());
            String crash = leerCola(crashFile(), 700);
            sb.append("\n-- ÚLTIMO CRASH REGISTRADO --\n");
            sb.append(crash == null
                    ? "(ningún crash registrado todavía)" : crash.trim());
            String inf = leerCola(informeFile(), 500);
            sb.append("\n\n-- COLA DEL INFORME NATIVO --\n");
            sb.append(inf == null ? "(sin informe nativo)" : inf.trim());
            if (errLib != null) sb.append("\n\n-- LIBRERÍA --\n").append(errLib);
            status.setText(sb.toString());
        } catch (Throwable ignored) {}
    }

    /* ---------- acciones ---------- */

    private void probarLibreria() {
        if (libCargada) {   /* s35 (E-100): dlopen es refcounted; no repetirlo */
            logLauncher("PROBAR LIBRERÍA: ya estaba cargada (no se repite el dlopen)");
            actualizarEstado();
            return;
        }
        logLauncher("PROBAR LIBRERÍA: cargando libgame001_port…");
        try {
            System.loadLibrary("game001_port");
            libCargada = true;
            errLib = "System.loadLibrary OK — la librería cargó (dlopen correcto).";
            logLauncher("PROBAR LIBRERÍA OK: dlopen correcto");
        } catch (Throwable t) {
            libCargada = false;
            errLib = "FALLO System.loadLibrary: " + t.getClass().getName()
                    + ": " + t.getMessage() + "\n"
                    + Log.getStackTraceString(t);
            logLauncher("PROBAR LIBRERÍA FALLO: " + t);
        }
        actualizarEstado();
    }

    private void iniciarShell() {
        logLauncher("INICIAR SHELL pulsado (libCargada=" + libCargada + ")");
        if (!libCargada) {
            try {
                System.loadLibrary("game001_port");
                libCargada = true;
                logLauncher("INICIAR SHELL: librería cargada OK");
            } catch (Throwable t) {
                errLib = "FALLO System.loadLibrary: " + t.getClass().getName()
                        + ": " + t.getMessage();
                logLauncher("INICIAR SHELL: librería FALLO -> " + errLib);
                actualizarEstado();
                return;
            }
        }
        try {
            startActivity(new Intent(this, ShellActivity.class));
            logLauncher("INICIAR SHELL: startActivity OK (si muere, reabre este launcher)");
        } catch (Throwable t) {
            errLib = "startActivity fallo: " + t;
            logLauncher("INICIAR SHELL FALLO: " + t);
            actualizarEstado();
        }
    }

    private void compartir() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== INFORME GAME-001 SHELL B4 v1.9 (launcher s37) ===\n");
        sb.append("Fecha: ").append(stamp()).append('\n');
        sb.append(infoDispositivo());
        sb.append("\n-- LAUNCHER LOG --\n");
        String ll = leerCompleto(launcherFile(), 200);
        sb.append(ll == null ? "(vacío)" : ll);
        sb.append("\n\n-- CRASH NATIVO/JAVA (completo) --\n");
        String cr = leerCompleto(crashFile(), 4000);
        sb.append(cr == null ? "(sin fichero de crash)" : cr);
        sb.append("\n\n-- INFORME NATIVO (completo) --\n");
        String inf = leerCompleto(informeFile(), 4000);
        sb.append(inf == null ? "(sin informe nativo)" : inf);
        String txt = sb.toString();
        try {
            Intent i = new Intent(Intent.ACTION_SEND);
            i.setType("text/plain");
            i.putExtra(Intent.EXTRA_SUBJECT, "INFORME GAME-001 Shell B4 v1.9");
            i.putExtra(Intent.EXTRA_TEXT, txt);
            startActivity(Intent.createChooser(i, "Informe GAME-001"));
        } catch (Throwable t) {
            uiMuerta = true;
            TextView tv = new TextView(this);
            tv.setText("COMPARTIR fallo: " + t + "\n\nCONTENIDO:\n" + txt);
            tv.setTextColor(Color.WHITE);
            tv.setBackgroundColor(0xE0B00020);
            tv.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
            tv.setTextSize(11f);
            tv.setPadding(24, 24, 24, 24);
            setContentView(tv);
        }
    }
}
