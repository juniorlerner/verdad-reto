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
    // ==================== JUEGO ====================
    void iniciarJuego() {
        String crudo = edtJugadores.getText().toString();
        guardarNombres(crudo);
        jugadores.clear();
        for (String linea : crudo.split("\n")) {
            String n = linea.trim();
            if (!n.isEmpty()) jugadores.add(n);
        }
        if (modoPareja) {
            while (jugadores.size() > 2) jugadores.remove(jugadores.size() - 1);
            if (jugadores.size() < 2) { toast("Escribe los 2 nombres, uno por línea"); return; }
        } else {
            if (jugadores.size() < 2) { toast("Escribe al menos 2 nombres"); return; }
            if (jugadores.size() > 8) { toast("Máximo 8 jugadores"); return; }
        }
        puntos.clear();
        for (String j : jugadores) puntos.put(j, 0);
        usados.clear();
        ronda = 1;
        jugadorActual = -1;
        turnoPareja = 0;
        mostrarJuego();
    }

    void toast(String m) {
        android.widget.Toast.makeText(this, m, android.widget.Toast.LENGTH_LONG).show();
    }

    void mostrarJuego() {
        raiz.removeAllViews();
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setBackground(grad(Color.rgb(34, 8, 70), Color.rgb(8, 2, 20), 0));
        col.setPadding(dp(14), dp(12), dp(14), dp(14));
        raiz.addView(col);

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        Button btnAtras = boton("⚙", Color.rgb(60, 30, 110), Color.rgb(40, 18, 80), 16);
        btnAtras.setOnClickListener(v -> mostrarInicio());
        top.addView(btnAtras, new LinearLayout.LayoutParams(dp(52), dp(48)));
        txtRonda = texto("", 17, DORADO_CLARO, true);
        top.addView(txtRonda, new LinearLayout.LayoutParams(0, -2, 1));
        Button btnPuntos = boton("🏆 Puntos", Color.rgb(60, 30, 110), Color.rgb(40, 18, 80), 15);
        btnPuntos.setOnClickListener(v -> mostrarPuntos());
        top.addView(btnPuntos, new LinearLayout.LayoutParams(dp(110), dp(48)));
        col.addView(top);

        mesa = new FrameLayout(this);
        LinearLayout.LayoutParams lpm = new LinearLayout.LayoutParams(-1, 0, 1);
        lpm.topMargin = dp(6);
        col.addView(mesa, lpm);

        renderer = new BotellaRenderer();
        renderer.alTerminar = () -> runOnUiThread(this::giroTerminado);
        glView = new GLSurfaceView(this);
        glView.setEGLContextClientVersion(2);
        glView.setRenderer(renderer);
        glView.setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);
        mesa.addView(glView, new FrameLayout.LayoutParams(-1, -1));

        txtEstado = texto("", 19, Color.WHITE, true);
        txtEstado.setShadowLayer(8, 0, 0, Color.BLACK);
        col.addView(txtEstado, lp(-1, -2, 10));

        btnGirar = boton("🍾 ¡GIRAR LA BOTELLA!", Color.rgb(230, 170, 30), Color.rgb(180, 110, 10), 19);
        btnGirar.setTextColor(Color.rgb(40, 20, 0));
        col.addView(btnGirar, lp(-1, -2, 8));
        btnGirar.setOnClickListener(v -> girar());

        LinearLayout fila = new LinearLayout(this);
        fila.setGravity(Gravity.CENTER);
        btnVerdad = boton("VERDAD", AZUL, Color.rgb(15, 60, 160), 19);
        btnReto = boton("RETO", ROJO, Color.rgb(150, 20, 40), 19);
        LinearLayout.LayoutParams lpf = new LinearLayout.LayoutParams(0, -2, 1);
        lpf.setMargins(dp(4), 0, dp(4), 0);
        fila.addView(btnVerdad, lpf);
        fila.addView(btnReto, lpf);
        col.addView(fila, lp(-1, -2, 8));
        btnVerdad.setOnClickListener(v -> mostrarCarta(true));
        btnReto.setOnClickListener(v -> mostrarCarta(false));

        mesa.post(this::crearChips);
        actualizarEstado();
    }

    void crearChips() {
        for (TextView c : chips) mesa.removeView(c);
        chips.clear();
        int w = mesa.getWidth(), h = mesa.getHeight();
        if (w == 0) return;
        int cx = w / 2, cy = h / 2;
        float rx = w * 0.40f, ry = h * 0.40f;
        int n = jugadores.size();
        for (int i = 0; i < n; i++) {
            double a = Math.toRadians(anguloJugador(i));
            TextView chip = texto(jugadores.get(i), 14, Color.WHITE, true);
            chip.setBackground(grad(Color.rgb(70, 30, 130), Color.rgb(45, 16, 90), 20));
            chip.setPadding(dp(12), dp(6), dp(12), dp(6));
            chip.measure(0, 0);
            int cw = chip.getMeasuredWidth(), ch = chip.getMeasuredHeight();
            int x = (int) (cx + Math.cos(a) * rx - cw / 2);
            int y = (int) (cy - Math.sin(a) * ry - ch / 2);
            FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(-2, -2);
            p.leftMargin = Math.max(0, Math.min(w - cw, x));
            p.topMargin = Math.max(0, Math.min(h - ch, y));
            mesa.addView(chip, p);
            chips.add(chip);
        }
    }

    double anguloJugador(int i) {
        return 90.0 - i * (360.0 / jugadores.size());
    }

    void pintarChips() {
        for (int i = 0; i < chips.size(); i++) {
            boolean activo = (i == jugadorActual) || (modoPareja && i == turnoPareja && jugadorActual < 0);
            if (activo) chips.get(i).setBackground(grad(Color.rgb(255, 200, 60), Color.rgb(220, 140, 20), 20));
            else chips.get(i).setBackground(grad(Color.rgb(70, 30, 130), Color.rgb(45, 16, 90), 20));
            chips.get(i).setTextColor(activo ? Color.rgb(40, 20, 0) : Color.WHITE);
        }
    }

    void actualizarEstado() {
        txtRonda.setText("RONDA " + ronda + "  ·  " + NOMBRE_NIVEL[nivel] + (modoPareja ? "  ·  💑" : ""));
        if (modoPareja) {
            btnGirar.setVisibility(View.GONE);
            jugadorActual = turnoPareja;
            txtEstado.setText("Turno de " + jugadores.get(turnoPareja) + ": elige 👇");
            btnVerdad.setEnabled(true);
            btnReto.setEnabled(true);
        } else {
            btnGirar.setVisibility(View.VISIBLE);
            if (jugadorActual < 0) {
                txtEstado.setText("Toca GIRAR y la botella elige quién juega 🍾");
                btnVerdad.setEnabled(false);
                btnReto.setEnabled(false);
            } else {
                txtEstado.setText("¡Le toca a " + jugadores.get(jugadorActual) + "! Elige 👇");
                btnVerdad.setEnabled(true);
                btnReto.setEnabled(true);
            }
        }
        btnVerdad.setAlpha(btnVerdad.isEnabled() ? 1f : 0.4f);
        btnReto.setAlpha(btnReto.isEnabled() ? 1f : 0.4f);
        pintarChips();
    }

    void girar() {
        if (girando) return;
        girando = true;
        btnGirar.setEnabled(false);
        jugadorActual = rnd.nextInt(jugadores.size());
    
                float destino = (float) anguloJugador(jugadorActual);
        txtEstado.setText("Girando... 🍾");
        glView.queueEvent(() -> renderer.girarA(destino));
    }

    void giroTerminado() {
        girando = false;
        btnGirar.setEnabled(true);
        Vibrator v = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        if (v != null) v.vibrate(250);
        actualizarEstado();
    }

    String elegir(String clave, String[] banco) {
        HashSet<Integer> u = usados.get(clave);
        if (u == null) { u = new HashSet<>(); usados.put(clave, u); }
        if (u.size() >= banco.length) u.clear();
        int i;
        do { i = rnd.nextInt(banco.length); } while (u.contains(i));
        u.add(i);
        return banco[i];
    }
                                

    // ==================== CARTAS Y PUNTOS ====================

    void mostrarCarta(boolean esVerdad) {
        String nombre = jugadores.get(jugadorActual);
        String clave, textoCarta;
        if (modoPareja) {
            clave = esVerdad ? "VP" : "RP";
            textoCarta = elegir(clave, esVerdad ? VERDAD_PAREJA : RETO_PAREJA);
        } else if (nivel == 0) {
            clave = esVerdad ? "VS" : "RS";
            textoCarta = elegir(clave, esVerdad ? VERDAD_SUAVE : RETO_SUAVE);
        } else if (nivel == 1) {
            clave = esVerdad ? "VN" : "RN";
            textoCarta = elegir(clave, esVerdad ? VERDAD_NORMAL : RETO_NORMAL);
        } else {
            clave = esVerdad ? "VA" : "RA";
            textoCarta = elegir(clave, esVerdad ? VERDAD_ATREVIDO : RETO_ATREVIDO);
        }

        capaCarta = new FrameLayout(this);
        capaCarta.setBackgroundColor(Color.argb(190, 0, 0, 0));
        LinearLayout tarjeta = new LinearLayout(this);
        tarjeta.setOrientation(LinearLayout.VERTICAL);
        tarjeta.setGravity(Gravity.CENTER);
        tarjeta.setPadding(dp(26), dp(30), dp(26), dp(26));
        tarjeta.setBackground(grad(esVerdad ? AZUL : ROJO, esVerdad ? Color.rgb(12, 50, 130) : Color.rgb(120, 15, 35), 26));
        FrameLayout.LayoutParams lpT = new FrameLayout.LayoutParams(dp(320), -2);
        lpT.gravity = Gravity.CENTER;
        capaCarta.addView(tarjeta, lpT);

        tarjeta.addView(texto(esVerdad ? "💙 VERDAD" : "❤️ RETO", 26, Color.WHITE, true));
        tarjeta.addView(texto("para " + nombre, 16, Color.rgb(255, 230, 180), true), lp(-1, -2, 6));
        TextView cuerpo = texto(textoCarta, 21, Color.WHITE, false);
        cuerpo.setLineSpacing(0, 1.25f);
        tarjeta.addView(cuerpo, lp(-1, -2, 18));

        Button hizo = boton("✔ ¡Lo hizo!  +10", Color.rgb(40, 170, 80), Color.rgb(20, 120, 50), 17);
        hizo.setOnClickListener(v -> cerrarCarta(true));
        tarjeta.addView(hizo, lp(-1, -2, 22));
        Button noHizo = boton("✘ No lo hizo", Color.rgb(90, 70, 130), Color.rgb(60, 45, 95), 15);
        noHizo.setOnClickListener(v -> cerrarCarta(false));
        tarjeta.addView(noHizo, lp(-1, -2, 10));

        raiz.addView(capaCarta);
        tarjeta.setRotationY(90);
        tarjeta.animate().rotationY(0).setDuration(380).start();
    }

    void cerrarCarta(boolean cumplio) {
        if (capaCarta != null) { raiz.removeView(capaCarta); capaCarta = null; }
        if (cumplio) {
            String nombre = jugadores.get(jugadorActual);
            puntos.put(nombre, puntos.get(nombre) + 10);
        }
        ronda++;
        if (modoPareja) {
            turnoPareja = 1 - turnoPareja;
            jugadorActual = turnoPareja;
        } else {
            jugadorActual = -1;
        }
        actualizarEstado();
    }

    void mostrarPuntos() {
        ArrayList<String> lista = new ArrayList<>(jugadores);
        lista.sort((a, b) -> puntos.get(b) - puntos.get(a));
        String[] medallas = {"🥇 ", "🥈 ", "🥉 "};
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < lista.size(); i++) {
            if (i > 0) sb.append("\n");
            sb.append(i < 3 ? medallas[i] : "• ").append(lista.get(i)).append(":  ").append(puntos.get(lista.get(i))).append(" pts");
        }
        new AlertDialog.Builder(this)
            .setTitle("🏆 Puntos")
            .setMessage(sb.toString())
            .setPositiveButton("Seguir", null)
            .show();
                       }

    // ==================== BOTELLA 3D (OpenGL ES) ====================
    static class BotellaRenderer implements GLSurfaceView.Renderer {
        Runnable alTerminar;
        private int programa;
        private int hPos, hNor, hMVP, hModel, hColor, hLuz, hOjo, hEmisivo;
        private FloatBuffer bufBotella, bufMesa, bufAnillo;
        private int nBotella, nMesa, nAnillo;
        private final float[] mProy = new float[16];
        private final float[] mVista = new float[16];
        private final float[] mModelo = new float[16];
        private final float[] mMVP = new float[16];
        float angulo = 0f;
        boolean girando = false;
        private float desde, total, durSeg = 3.6f;
        private long tInicio, tUltimo;

        BotellaRenderer() {
            bufBotella = construirBotella();
            bufMesa = construirDisco(2.7f, 0f);
            bufAnillo = construirAnillo(2.42f, 2.62f, 0.012f);
        }

        void girarA(float destino) {
            float from = ((angulo % 360f) + 360f) % 360f;
            float delta = ((destino - from) % 360f + 360f) % 360f;
            desde = from;
            total = 360f * 5 + delta;
            tInicio = System.nanoTime();
            girando = true;
        }

        FloatBuffer aBuffer(float[] datos) {
            ByteBuffer bb = ByteBuffer.allocateDirect(datos.length * 4);
            bb.order(ByteOrder.nativeOrder());
            FloatBuffer fb = bb.asFloatBuffer();
            fb.put(datos);
            fb.position(0);
            return fb;
        }

        FloatBuffer construirBotella() {
            // perfil de la botella: (x = eje, r = radio). El pico queda hacia +X.
            float[][] perfil = {
                {-1.30f, 0.001f}, {-1.30f, 0.30f}, {-1.22f, 0.40f}, {-0.90f, 0.44f},
                {0.45f, 0.44f}, {0.72f, 0.42f}, {0.95f, 0.30f}, {1.08f, 0.17f},
                {1.14f, 0.145f}, {1.36f, 0.145f}, {1.38f, 0.185f}, {1.46f, 0.185f}, {1.46f, 0.001f}
            };
            int seg = 28;
            ArrayList<Float> v = new ArrayList<>();
            for (int p = 0; p < perfil.length - 1; p++) {
                float x0 = perfil[p][0], r0 = perfil[p][1];
                float x1 = perfil[p + 1][0], r1 = perfil[p + 1][1];
                float dx = x1 - x0, dr = r1 - r0;
                float len = (float) Math.sqrt(dx * dx + dr * dr);
                float nx = -dr / len, nr = dx / len;
                for (int s = 0; s < seg; s++) {
                    double a0 = 2 * Math.PI * s / seg, a1 = 2 * Math.PI * (s + 1) / seg;
                    float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0);
                    float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
                    // dos triangulos por cuad
                    agregar(v, x0, r0 * c0, r0 * s0, nx, nr * c0, nr * s0);
                    agregar(v, x1, r1 * c0, r1 * s0, nx, nr * c0, nr * s0);
                    agregar(v, x1, r1 * c1, r1 * s1, nx, nr * c1, nr * s1);
                    agregar(v, x0, r0 * c0, r0 * s0, nx, nr * c0, nr * s0);
                    agregar(v, x1, r1 * c1, r1 * s1, nx, nr * c1, nr * s1);
                    agregar(v, x0, r0 * c1, r0 * s1, nx, nr * c1, nr * s1);
                }
            }
            nBotella = v.size() / 6;
            float[] arr = new float[v.size()];
            for (int i = 0; i < arr.length; i++) arr[i] = v.get(i);
            return aBuffer(arr);
        }

        FloatBuffer construirDisco(float radio, float y) {
            int seg = 48;
            ArrayList<Float> v = new ArrayList<>();
            for (int s = 0; s < seg; s++) {
                double a0 = 2 * Math.PI * s / seg, a1 = 2 * Math.PI * (s + 1) / seg;
                agregar(v, 0, y, 0, 0, 1, 0);
                agregar(v, (float) (radio * Math.cos(a0)), y, (float) (radio * Math.sin(a0)), 0, 1, 0);
                agregar(v, (float) (radio * Math.cos(a1)), y, (float) (radio * Math.sin(a1)), 0, 1, 0);
            }
            nMesa = v.size() / 6;
            float[] arr = new float[v.size()];
            for (int i = 0; i < arr.length; i++) arr[i] = v.get(i);
            return aBuffer(arr);
        }
        FloatBuffer construirAnillo(float rIn, float rOut, float y) {
            int seg = 64;
            ArrayList<Float> v = new ArrayList<>();
            for (int s = 0; s < seg; s++) {
                double a0 = 2 * Math.PI * s / seg, a1 = 2 * Math.PI * (s + 1) / seg;
                float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0);
                float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
                agregar(v, rIn * c0, y, rIn * s0, 0, 1, 0);
                agregar(v, rOut * c0, y, rOut * s0, 0, 1, 0);
                agregar(v, rOut * c1, y, rOut * s1, 0, 1, 0);
                agregar(v, rIn * c0, y, rIn * s0, 0, 1, 0);
                agregar(v, rOut * c1, y, rOut * s1, 0, 1, 0);
                agregar(v, rIn * c1, y, rIn * s1, 0, 1, 0);
            }
            nAnillo = v.size() / 6;
            float[] arr = new float[v.size()];
            for (int i = 0; i < arr.length; i++) arr[i] = v.get(i);
            return aBuffer(arr);
        }

        void agregar(ArrayList<Float> v, float x, float y, float z, float nx, float ny, float nz) {
            v.add(x); v.add(y); v.add(z); v.add(nx); v.add(ny); v.add(nz);
        }

        int compilar(int tipo, String codigo) {
            int sh = GLES20.glCreateShader(tipo);
            GLES20.glShaderSource(sh, codigo);
            GLES20.glCompileShader(sh);
            return sh;
        }

        @Override
        public void onSurfaceCreated(GL10 gl, EGLConfig config) {
            GLES20.glClearColor(0.05f, 0.02f, 0.10f, 1f);
            GLES20.glEnable(GLES20.GL_DEPTH_TEST);
            String vs = "attribute vec4 aPos; attribute vec3 aNor;"
                + "uniform mat4 uMVP; uniform mat4 uModel;"
                + "varying vec3 vNor; varying vec3 vPos;"
                + "void main(){ vec4 wp = uModel * aPos; vPos = wp.xyz;"
                + " vNor = mat3(uModel) * aNor; gl_Position = uMVP * aPos; }";
            String fs = "precision mediump float;"
                + "uniform vec3 uColor; uniform vec3 uLuz; uniform vec3 uOjo; uniform float uEmisivo;"
                + "varying vec3 vNor; varying vec3 vPos;"
                + "void main(){ if(uEmisivo > 0.5){ gl_FragColor = vec4(uColor, 1.0); return; }"
                + " vec3 n = normalize(vNor); vec3 l = normalize(uLuz);"
                + " float dif = max(dot(n, l), 0.0);"
                + " vec3 vdir = normalize(uOjo - vPos);"
                + " vec3 hv = normalize(l + vdir);"
                + " float esp = pow(max(dot(n, hv), 0.0), 60.0) * 1.1;"
                + " vec3 col = uColor * (0.30 + 0.85 * dif) + vec3(1.0) * esp;"
                + " gl_FragColor = vec4(col, 1.0); }";
            programa = GLES20.glCreateProgram();
            GLES20.glAttachShader(programa, compilar(GLES20.GL_VERTEX_SHADER, vs));
            GLES20.glAttachShader(programa, compilar(GLES20.GL_FRAGMENT_SHADER, fs));
            GLES20.glLinkProgram(programa);
            hPos = GLES20.glGetAttribLocation(programa, "aPos");
            hNor = GLES20.glGetAttribLocation(programa, "aNor");
            hMVP = GLES20.glGetUniformLocation(programa, "uMVP");
            hModel = GLES20.glGetUniformLocation(programa, "uModel");
            hColor = GLES20.glGetUniformLocation(programa, "uColor");
            hLuz = GLES20.glGetUniformLocation(programa, "uLuz");
            hOjo = GLES20.glGetUniformLocation(programa, "uOjo");
            hEmisivo = GLES20.glGetUniformLocation(programa, "uEmisivo");
            tUltimo = System.nanoTime();
        }
        

        @Override
        public void onSurfaceChanged(GL10 gl, int width, int height) {
            GLES20.glViewport(0, 0, width, height);
            float ratio = (float) width / height;
            Matrix.perspectiveM(mProy, 0, 42, ratio, 0.1f, 40f);
            Matrix.setLookAtM(mVista, 0, 0, 4.4f, 5.8f, 0, 0, 0, 0f, 1f, 0f);
        }

        @Override
        public void onDrawFrame(GL10 gl) {
            long ahora = System.nanoTime();
            float dt = (ahora - tUltimo) / 1e9f;
            tUltimo = ahora;
            if (girando) {
                float t = (ahora - tInicio) / 1e9f / durSeg;
                if (t >= 1f) {
                    angulo = desde + total;
                    girando = false;
                    if (alTerminar != null) alTerminar.run();
                } else {
                    float e = 1f - (float) Math.pow(1f - t, 5);
                    angulo = desde + total * e;
                }
            } else {
                angulo += dt * 12f; // giro lento de espera
            }

            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT | GLES20.GL_DEPTH_BUFFER_BIT);
            GLES20.glUseProgram(programa);
            GLES20.glUniform3f(hLuz, 0.4f, 0.85f, 0.55f);
            GLES20.glUniform3f(hOjo, 0f, 4.4f, 5.8f);

            // mesa
            Matrix.setIdentityM(mModelo, 0);
            dibujar(bufMesa, nMesa, 0.12f, 0.08f, 0.20f, 0f);
            // anillo neon
            dibujar(bufAnillo, nAnillo, 0.80f, 0.25f, 1.0f, 1f);
            // botella acostada, girando sobre la mesa
            Matrix.setIdentityM(mModelo, 0);
            Matrix.translateM(mModelo, 0, 0, 0.46f, 0);
            Matrix.rotateM(mModelo, 0, angulo, 0, 1, 0);
            dibujar(bufBotella, nBotella, 0.05f, 0.52f, 0.16f, 0f);
        }

        void dibujar(FloatBuffer buf, int n, float r, float g, float b, float emisivo) {
            Matrix.multiplyMM(mMVP, 0, mProy, 0, mVista, 0);
            Matrix.multiplyMM(mMVP, 0, mMVP, 0, mModelo, 0);
            GLES20.glUniformMatrix4fv(hMVP, 1, false, mMVP, 0);
            GLES20.glUniformMatrix4fv(hModel, 1, false, mModelo, 0);
            GLES20.glUniform3f(hColor, r, g, b);
            GLES20.glUniform1f(hEmisivo, emisivo);
            buf.position(0);
            GLES20.glVertexAttribPointer(hPos, 3, GLES20.GL_FLOAT, false, 24, buf);
            GLES20.glEnableVertexAttribArray(hPos);
            buf.position(3);
            GLES20.glVertexAttribPointer(hNor, 3, GLES20.GL_FLOAT, false, 24, buf);
            GLES20.glEnableVertexAttribArray(hNor);
            GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, n);
        }
    }
}
