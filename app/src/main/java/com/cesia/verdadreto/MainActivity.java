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
        
    // ==================== BANCO: NORMAL ====================
    String[] VERDAD_NORMAL = {
        "¿Cuál es el secreto que nunca le contaste a tu familia?",
        "¿Quién fue tu primer amor y qué pasó?",
        "¿Qué es lo más vergonzoso que hay en tu celular?",
        "¿Cuál fue tu peor cita y por qué?",
        "¿Qué mentira dijiste que se te salió de las manos?",
        "¿Quién del grupo te parece más atractivo y por qué?",
        "¿Qué es lo más ilegal que hiciste alguna vez?",
        "¿Cuál es tu mayor arrepentimiento?",
        "¿Qué es lo último que buscaste en Google?",
        "¿Alguna vez te enamoraste de la pareja de un amigo?",
        "¿Cuál es el mensaje más atrevido que mandaste?",
        "¿Qué es lo que jamás harías ni por un millón?",
        "¿Quién fue tu peor beso y por qué?",
        "¿Qué es lo más caro que rompiste y ocultaste?",
        "¿Alguna vez stalkeaste a un ex? Cuenta qué encontraste.",
        "¿Cuál es tu placer culposo que nadie imagina?",
        "¿Qué es lo más vergonzoso que hiciste borracho... o cansado?",
        "¿Si pudieras borrar un día de tu vida, cuál sería?"
    };
    String[] RETO_NORMAL = {
        "Deja que el grupo te haga un peinado y déjatelo 3 rondas.",
        "Publica en tu estado una frase que elija el grupo por 10 minutos.",
        "Llama a un contacto al azar y cántale 'cumpleaños feliz' aunque no cumpla años.",
        "Deja que alguien del grupo revise tu galería por 20 segundos.",
        "Baila una canción completa que elija el grupo.",
        "Actúa como si fueras el novio o la novia de la persona de tu izquierda por 2 rondas.",
        "Manda un audio a tu mejor amigo diciendo 'tenemos que hablar' y no expliques nada por 10 minutos.",
        "Deja que el grupo te escriba algo en la cara con un marcador lavable.",
        "Imita a tu ex de forma exagerada durante 1 minuto.",
        "Come algo con una combinación rara que elija el grupo (que sea comestible).",
        "Habla susurrando todo durante las próximas 2 rondas.",
        "Haz 20 flexiones. Si no llegas, 10 más.",
        "Deja que alguien te haga cosquillas por 20 segundos sin moverte.",
        "Canta una canción romántica mirando a los ojos a quien elija el grupo.",
        "Actúa el momento más vergonzoso de tu vida como si fuera una telenovela.",
        "Cambia tu foto de perfil por una que elija el grupo por 1 hora.",
        "Di el abecedario al revés. Tienes 1 minuto.",
        "Deja que el grupo te haga una pregunta incómoda extra y responde sin mentir."
    };

    // ==================== BANCO: ATREVIDO ====================
    String[] VERDAD_ATREVIDO = {
        "¿Cuál es tu fantasía que nunca le contaste a nadie?",
        "¿Qué es lo que más te atrae de la persona que está a tu derecha?",
        "¿Cuál fue tu beso más inolvidable y con quién?",
        "¿Qué parte de tu cuerpo te gusta más que te miren?",
        "¿Alguna vez soñaste algo atrevido con alguien de este grupo?",
        "¿Cuál es el lugar más loco donde diste un beso?",
        "¿Qué es lo primero que le miras a alguien que te gusta?",
        "¿Cuál es tu debilidad cuando alguien te coquetea?",
        "¿Qué prenda te queda mejor según te dijeron?",
        "¿Alguna vez te enamoraste a primera vista? Cuenta todo.",
        "¿Qué mensaje atrevido te mandaron que nunca olvidaste?",
        "¿Cuál es tu técnica infalible para conquistar?",
        "¿Qué harías si esta noche tu crush te dijera que sí a todo?",
        "¿Cuál es el piropo que mejor te funcionó?",
        "¿Qué es lo más atrevido que hiciste por gustarle a alguien?"
    };
    String[] RETO_ATREVIDO = {
        "Dale un beso en la mejilla a la persona que elija el grupo.",
        "Baila lento una canción romántica con quien elija el grupo.",
        "Mírale a los ojos a la persona de enfrente por 30 segundos sin reírte ni apartar la mirada.",
        "Dile un piropo bien atrevido a cada persona del grupo.",
        "Deja que la persona que elijas te dé de comer algo en la boca.",
        "Susúrrale algo bonito al oído a la persona de tu izquierda.",
        "Abraza a la persona que elijas por 20 segundos sin soltar.",
        "Actúa la escena del beso de una película famosa con quien elija el grupo (con beso en la mejilla).",
        "Hazle un masaje de hombros de 1 minuto a la persona de tu derecha.",
        "Dedica una serenata mirando a los ojos a quien elija el grupo.",
        "Deja que la persona que elijas te peine como quiera.",
        "Intercambia una prenda visible (gorra, bufanda, chamarra) con alguien hasta la próxima ronda.",
        "Describe con lujo de detalle cómo sería tu cita perfecta con alguien del grupo.",
        "Haz tu mirada más conquistadora y mantenla 15 segundos a quien elija el grupo.",
        "Baila una canción movida pegado a la pared como si fuera un video musical."
    };

    // ==================== BANCO: PAREJA (2 JUGADORES) ====================
    String[] VERDAD_PAREJA = {
        "¿Qué fue lo primero que pensaste cuando viste a tu pareja?",
        "¿Cuál es el momento más romántico que vivieron juntos?",
        "¿Qué es lo que más te enamora de tu pareja?",
        "¿Qué cosa pequeña que hace tu pareja te vuelve loco/a?",
        "¿Cuál es tu recuerdo favorito de los dos?",
        "¿Qué es lo que nunca le dijiste a tu pareja y hoy te animas?",
        "¿En qué momento supiste que era amor de verdad?",
        "¿Qué plan con tu pareja es el que más quieres cumplir?",
        "¿Cuál es el apodo que más te gusta que te diga tu pareja?",
        "¿Qué es lo que más te gusta que te haga tu pareja?",
        "¿Cuál fue su cita más divertida?",
        "¿Qué canción te recuerda a tu pareja y por qué?",
        "¿Qué es lo que más admiras de tu pareja?",
        "¿Cuál es el cumplido de tu pareja que nunca olvidaste?",
        "¿Qué harías si hoy tuvieran todo el día solo para los dos?",
        "¿Qué es lo que más quieres que nunca cambie entre ustedes?"
    };
    String[] RETO_PAREJA = {
        "Dale un beso a tu pareja donde él o ella elija (mejilla, frente o mano cuentan).",
        "Bailen juntos una canción lenta completa, abrazados.",
        "Mírense a los ojos por 1 minuto sin hablar y sin reírse.",
        "Dile a tu pareja 3 cosas que te enamoran, mirándole a los ojos.",
        "Abrázcense fuerte por 30 segundos sin soltarse.",
        "Hazle un masaje de 2 minutos a tu pareja donde él o ella pida.",
        "Dedícale una canción cantada en vivo, aunque desafines.",
        "Escríbele un mensaje bonito ahora mismo y mándaselo, aunque esté al lado tuyo.",
        "Recrea su primera cita en 1 minuto, actuando los dos.",
        "Dale de comer algo rico en la boca a tu pareja.",
        "Hazle cosquillas a tu pareja por 15 segundos.",
        "Baila una canción movida con tu pareja como si nadie mirara.",
        "Susúrrale al oído a tu pareja lo que más te gusta de él o ella.",
        "Tómale una foto a tu pareja posando como modelo y ponla de fondo por hoy.",
        "Dile un piropo nuevo a tu pareja, inventado en este momento.",
        "Prométele algo bonito a tu pareja y cúmplelo esta semana."
    };
    };

    // ==================== HELPERS DE UI ====================
    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }

    GradientDrawable grad(int a, int b, int radio) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{a, b});
        g.setCornerRadius(dp(radio));
        return g;
    }

    TextView texto(String t, float tam, int color, boolean negrita) {
        TextView tv = new TextView(this);
        tv.setText(t);
        tv.setTextSize(tam);
        tv.setTextColor(color);
        if (negrita) tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setGravity(Gravity.CENTER);
        return tv;
    }

    Button boton(String t, int a, int b, float tam) {
        Button btn = new Button(this);
        btn.setText(t);
        btn.setTextSize(tam);
        btn.setTextColor(Color.WHITE);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setAllCaps(false);
        btn.setBackground(grad(a, b, 18));
        btn.setPadding(dp(10), dp(10), dp(10), dp(10));
        return btn;
    }

    LinearLayout.LayoutParams lp(int w, int h, int mt) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, h);
        p.topMargin = dp(mt);
        return p;
    }

    // ==================== INICIO ====================
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        raiz = new FrameLayout(this);
        raiz.setBackgroundColor(FONDO);
        setContentView(raiz);
        mostrarInicio();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (glView != null) glView.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (glView != null) glView.onResume();
    }

    void mostrarInicio() {
        raiz.removeAllViews();
        glView = null;
        ScrollView scroll = new ScrollView(this);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER_HORIZONTAL);
        col.setPadding(dp(24), dp(30), dp(24), dp(30));
        col.setBackground(grad(Color.rgb(40, 10, 80), Color.rgb(10, 2, 24), 0));
        scroll.addView(col);
        raiz.addView(scroll);

        TextView titulo = texto("VERDAD O RETO", 38, DORADO_CLARO, true);
        titulo.setShadowLayer(12, 0, 0, DORADO);
        col.addView(titulo);
        col.addView(texto("🍾 El juego de la botella 3D 🍾", 15, Color.rgb(200, 180, 255), false), lp(-1, -2, 4));

        col.addView(texto("¿QUIÉNES JUEGAN?", 14, DORADO_CLARO, true), lp(-1, -2, 26));
        LinearLayout filaModo = new LinearLayout(this);
        filaModo.setGravity(Gravity.CENTER);
        btnModoGrupo = boton("👥 Grupo", MORADO, Color.rgb(50, 16, 100), 16);
        btnModoPareja = boton("💑 2 Jugadores", MORADO, Color.rgb(50, 16, 100), 16);
        LinearLayout.LayoutParams lpm = new LinearLayout.LayoutParams(0, -2, 1);
        lpm.setMargins(dp(4), 0, dp(4), 0);
        filaModo.addView(btnModoGrupo, lpm);
        filaModo.addView(btnModoPareja, lpm);
        col.addView(filaModo, lp(-1, -2, 8));
        btnModoGrupo.setOnClickListener(v -> { modoPareja = false; pintarModoYNivel(); });
        btnModoPareja.setOnClickListener(v -> { modoPareja = true; pintarModoYNivel(); });

        col.addView(texto("Nombres, uno por línea:", 13, Color.rgb(190, 180, 220), false), lp(-1, -2, 16));
        edtJugadores = new EditText(this);
        edtJugadores.setText(cargarNombres());
        edtJugadores.setTextSize(17);
        edtJugadores.setTextColor(Color.WHITE);
        edtJugadores.setHintTextColor(Color.rgb(140, 130, 170));
        edtJugadores.setGravity(Gravity.TOP | Gravity.LEFT);
        edtJugadores.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        edtJugadores.setMinLines(4);
        edtJugadores.setBackground(grad(Color.rgb(30, 16, 60), Color.rgb(22, 10, 46), 14));
        edtJugadores.setPadding(dp(14), dp(12), dp(14), dp(12));
        col.addView(edtJugadores, lp(-1, -2, 6));

        col.addView(texto("NIVEL", 14, DORADO_CLARO, true), lp(-1, -2, 22));
        LinearLayout filaNivel = new LinearLayout(this);
        filaNivel.setGravity(Gravity.CENTER);
        String[] em = {"🌿 Suave", "🔥 Normal", "😈 Atrevido"};
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            btnNivel[i] = boton(em[i], MORADO, Color.rgb(50, 16, 100), 15);
            LinearLayout.LayoutParams lpn = new LinearLayout.LayoutParams(0, -2, 1);
            lpn.setMargins(dp(3), 0, dp(3), 0);
            filaNivel.addView(btnNivel[i], lpn);
            btnNivel[i].setOnClickListener(v -> { nivel = idx; pintarModoYNivel(); });
        }
        col.addView(filaNivel, lp(-1, -2, 8));

        Button jugar = boton("¡A JUGAR! 🎉", Color.rgb(230, 170, 30), Color.rgb(180, 110, 10), 21);
        jugar.setTextColor(Color.rgb(40, 20, 0));
        col.addView(jugar, lp(-1, -2, 30));
        jugar.setOnClickListener(v -> iniciarJuego());

        col.addView(texto("La botella gira en 3D y elige quién juega.\nSi cumple, suma 10 puntos. 🏆", 13, Color.rgb(150, 140, 190), false), lp(-1, -2, 18));
        pintarModoYNivel();
    }

    void pintarModoYNivel() {
        if (btnModoGrupo == null) return;
        btnModoGrupo.setBackground(grad(modoPareja ? Color.rgb(60, 30, 110) : Color.rgb(150, 60, 220), modoPareja ? Color.rgb(40, 18, 80) : Color.rgb(100, 30, 170), 18));
        btnModoPareja.setBackground(grad(modoPareja ? Color.rgb(230, 80, 140) : Color.rgb(60, 30, 110), modoPareja ? Color.rgb(180, 40, 100) : Color.rgb(40, 18, 80), 18));
        int[] colN = {Color.rgb(60, 160, 90), Color.rgb(230, 130, 30), Color.rgb(215, 45, 60)};
        int[] colO = {Color.rgb(35, 100, 55), Color.rgb(160, 85, 15), Color.rgb(150, 25, 40)};
        for (int i = 0; i < 3; i++) {
            if (i == nivel) btnNivel[i].setBackground(grad(colN[i], colO[i], 18));
            else btnNivel[i].setBackground(grad(Color.rgb(55, 30, 100), Color.rgb(38, 18, 75), 18));
        }
    }

    String cargarNombres() {
        SharedPreferences sp = getSharedPreferences("verdadreto", MODE_PRIVATE);
        return sp.getString("nombres", "Jugador 1\nJugador 2\nJugador 3\nJugador 4");
    }

    void guardarNombres(String s) {
        getSharedPreferences("verdadreto", MODE_PRIVATE).edit().putString("nombres", s).apply();
                                }
