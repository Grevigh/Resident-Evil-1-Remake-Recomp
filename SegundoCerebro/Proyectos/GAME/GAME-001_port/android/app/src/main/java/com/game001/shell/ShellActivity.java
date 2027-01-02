package com.game001.shell;

import android.app.NativeActivity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.RandomAccessFile;

/**
 * GAME-001_port — s28: NativeActivity + botón «COMPARTIR INFORME» (B-4).
 * s29 (v1.1): tras el crash en apertura de v1.0 (causa no confirmada sin
 * logcat), esta versión:
 *   1. instala un UncaughtExceptionHandler que deja la excepción Java en
 *      GAME001_ultimo_crash.txt (el nativo hace lo propio con señales) antes
 *      de pasar al handler por defecto;
 *   2. muestra el ESTADO EN PANTALLA (últimas líneas del informe, refresco 1 s)
 *      para ver si la app sigue viva sin necesidad de compartir nada;
 *   3. comparte informe + último crash juntos, con fallback a memoria interna
 *      si el almacenamiento externo no está disponible;
 *   4. si super.onCreate falla, muestra el error en pantalla en vez de morir
 *      en silencio (el botón de compartir también se crea en ese camino).
 * El ciclo de vida nativo es idéntico (libgame001_port vía meta-data).
 */
public class ShellActivity extends NativeActivity {

    private static final String TAG = "GAME-001";
    private TextView status;
    private final Handler ui = new Handler(Looper.getMainLooper());
    private Thread.UncaughtExceptionHandler prevHandler;
    private boolean uiMuerta = false;

    private final Runnable refresco = new Runnable() {
        @Override public void run() {
            actualizarEstado();
            if (!uiMuerta) ui.postDelayed(this, 1000);
        }
    };

    private File crashFile() {
        File ext = getExternalFilesDir(null);
        if (ext != null) return new File(ext, "GAME001_ultimo_crash.txt");
        return new File(getFilesDir(), "GAME001_ultimo_crash.txt");
    }

    private File informeFile() {
        File ext = getExternalFilesDir(null);
        if (ext != null) return new File(ext, "GAME001_informe.txt");
        return new File(getFilesDir(), "GAME001_informe.txt");
    }

    private void anexarCrash(String texto) {
        try {
            FileWriter w = new FileWriter(crashFile(), true);
            w.append("=== CRASH JAVA ").append(texto).append('\n');
            w.close();
        } catch (Throwable t) {
            Log.e(TAG, "no se pudo escribir el crash: " + t);
        }
    }

    private void mostrarError(String msg) {
        uiMuerta = true;
        TextView tv = new TextView(this);
        tv.setText("GAME-001 SHELL v1.9 — ERROR:\n\n" + msg
                + "\n\n(captura o comparte esta pantalla)");
        tv.setTextColor(Color.WHITE);
        tv.setBackgroundColor(0xE0B00020);
        tv.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        tv.setTextSize(14f);
        tv.setPadding(24, 24, 24, 24);
        addContentView(tv, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        prevHandler = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
            @Override public void uncaughtException(Thread t, Throwable e) {
                anexarCrash(e.getClass().getName() + ": " + e.getMessage() + "\n"
                        + Log.getStackTraceString(e));
                if (prevHandler != null) prevHandler.uncaughtException(t, e);
            }
        });
        try {
            super.onCreate(savedInstanceState);
        } catch (Throwable t) {
            Log.e(TAG, "super.onCreate fallo", t);
            anexarCrash("super.onCreate: " + t);
            try { crearBotonCompartir(); } catch (Throwable ignored) {}
            mostrarError("super.onCreate fallo: " + t);
            return;
        }
        crearEstado();
        crearBotonCompartir();
        ui.postDelayed(refresco, 1000);
    }

    private void crearEstado() {
        status = new TextView(this);
        status.setTextColor(0xFF00E676);
        status.setBackgroundColor(0xB0000000);
        status.setTypeface(Typeface.MONOSPACE);
        status.setTextSize(10f);
        status.setPadding(12, 8, 12, 8);
        status.setText("SHELL B4 v1.9 — esperando informe nativo…");
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        addContentView(status, lp);
    }

    private void crearBotonCompartir() {
        Button b = new Button(this);
        b.setText("COMPARTIR INFORME");
        b.setBackgroundColor(0xCC1B5E20);
        b.setTextColor(Color.WHITE);
        b.setAlpha(0.9f);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        addContentView(b, lp);
        b.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { compartir(); }
        });
    }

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

    private void actualizarEstado() {
        if (status == null) return;
        try {
            String cola = leerCola(informeFile(), 600);
            String crash = leerCola(crashFile(), 200);
            StringBuilder sb = new StringBuilder("SHELL B4 v1.9");
            if (crash != null && !crash.trim().isEmpty())
                sb.append(" | CRASH DETECTADO");
            sb.append('\n').append(cola == null
                    ? "(todavia sin informe nativo)" : cola.trim());
            status.setText(sb.toString());
        } catch (Throwable ignored) {}
    }

    private String leerCompleto(File f) {
        StringBuilder sb = new StringBuilder();
        try {
            BufferedReader r = new BufferedReader(new FileReader(f));
            String line;
            int n = 0;
            while ((line = r.readLine()) != null && n < 4000) {
                sb.append(line).append('\n');
                n++;
            }
            r.close();
        } catch (Throwable t) {
            return null;
        }
        return sb.length() == 0 ? null : sb.toString();
    }

    private void compartir() {
        StringBuilder sb = new StringBuilder();
        String inf = leerCompleto(informeFile());
        sb.append(inf == null ? "(sin informe)\n" : inf);
        String crash = leerCompleto(crashFile());
        if (crash != null && !crash.trim().isEmpty()) {
            sb.append("\n\n==== ULTIMO CRASH REGISTRADO ====\n").append(crash);
        }
        String txt = sb.length() == 0 ? "(informe vacio)" : sb.toString();
        try {
            Intent i = new Intent(Intent.ACTION_SEND);
            i.setType("text/plain");
            i.putExtra(Intent.EXTRA_SUBJECT, "INFORME GAME-001 Shell B4 v1.9");
            i.putExtra(Intent.EXTRA_TEXT, txt);
            startActivity(Intent.createChooser(i, "Informe GAME-001"));
        } catch (Throwable t) {
            mostrarError("compartir fallo: " + t + "\n\nCONTENIDO:\n" + txt);
        }
    }
}
