package com.cesia.verdadreto;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;
import android.os.Bundle;
import android.os.Vibrator;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Random;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

public class MainActivity extends Activity {

    // ==================== DATOS DEL JUEGO ====================
    ArrayList<String> jugadores = new ArrayList<>();
    HashMap<String, Integer> puntos = new HashMap<>();
    boolean modoPareja = false;
    int nivel = 1; // 0 suave, 1 normal, 2 atrevido
    int ronda = 1;
    int jugadorActual = -1;
    int turnoPareja = 0;
    Random rnd = new Random();
    HashMap<String, HashSet<Integer>> usados = new HashMap<>();

    // ==================== VISTAS ====================
    FrameLayout raiz;
    BotellaRenderer renderer;
    GLSurfaceView glView;
    FrameLayout mesa;
    ArrayList<TextView> chips = new ArrayList<>();
    TextView txtEstado, txtRonda;
    Button btnGirar, btnVerdad, btnReto;
    Button btnModoGrupo, btnModoPareja;
    Button[] btnNivel = new Button[3];
    EditText edtJugadores;
    FrameLayout capaCarta;
    boolean girando = false;

    static final int DORADO = Color.rgb(212, 175, 55);
    static final int DORADO_CLARO = Color.rgb(255, 215, 110);
    static final int FONDO = Color.rgb(16, 6, 32);
    static final int MORADO = Color.rgb(88, 40, 160);
    static final int AZUL = Color.rgb(30, 110, 230);
    static final int ROJO = Color.rgb(215, 45, 60);

    String[] NOMBRE_NIVEL = {"SUAVE", "NORMAL", "ATREVIDO"};

    // ==================== BANCO: SUAVE ====================
    String[] VERDAD_SUAVE = {
        "¿Cuál es tu comida favorita de todos los tiempos?",
        "¿Qué es lo más vergonzoso que te pasó en el colegio?",
        "¿Cuál fue tu primer apodo y quién te lo puso?",
        "¿Qué canción cantas cuando nadie te escucha?",
        "¿Cuál es tu mayor miedo sin sentido?",
        "¿Qué es lo más raro que soñaste alguna vez?",
        "¿Cuál es tu película favorita y cuántas veces la viste?",
        "¿Qué superpoder elegirías si pudieras tener uno?",
        "¿Cuál es el peor regalo que recibiste?",
        "¿Qué es lo que más te hace reír?",
        "¿Cuál fue tu travesura más grande de niño?",
        "¿Qué comida no soportas ni oler?",
        "¿Cuál es tu recuerdo más feliz?",
        "¿A qué famoso te dicen que te pareces?",
        "¿Qué es lo primero que harías si ganaras la lotería?",
        "¿Cuál es tu lugar favorito del mundo?",
        "¿Qué es lo más loco que hiciste por amor a un amigo?",
        "¿Cuál es tu talento escondido?"
    };
    String[] RETO_SUAVE = {
        "Imita a un animal que elija el grupo durante 30 segundos.",
        "Canta el coro de tu canción favorita en voz alta.",
        "Baila sin música durante 30 segundos.",
        "Cuenta un chiste. Si nadie se ríe, contá otro.",
        "Haz 10 sentadillas ahora mismo.",
        "Imita a alguien del grupo y los demás tienen que adivinar quién es.",
        "Habla con acento extranjero durante las próximas 2 rondas.",
        "Haz tu mejor cara de foto sin reírte por 20 segundos.",
        "Camina como modelo de pasarela de ida y vuelta.",
        "Di un trabalenguas 3 veces rápido sin equivocarte.",
        "Actúa una escena de película famosa y que los demás adivinen cuál es.",
        "Haz reír a la persona de tu derecha sin tocarla.",
        "Canta una canción usando solo la palabra 'la'.",
        "Imita el sonido de 5 animales distintos.",
        "Mantén el equilibrio en un pie durante 40 segundos.",
        "Haz una declaración de amor dramática a una silla.",
        "Habla sin usar la letra 'e' durante 1 minuto.",
        "Imita a un bebé llorando y luego riendo."
    };
