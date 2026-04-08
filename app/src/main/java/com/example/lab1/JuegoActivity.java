package com.example.lab1;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.List;

/**
 * Actividad principal del juego ArtemisQuiz.
 * Punto 7: Permite navegar al perfil durante la partida y registra estadísticas detalladas.
 * Se ha actualizado para rastrear la racha máxima de aciertos lograda en el juego.
 */
public class JuegoActivity extends AppCompatActivity {

    // Componentes de la interfaz de usuario
    private TextView tvDificultad, tvPuntaje, tvPregunta;
    private Button btnOp1, btnOp2, btnOp3, btnOp4, btnAnt, btnSig, btnPista;

    // TextViews laterales para mostrar el cambio de puntaje (+X / -X)
    private TextView tvRes1, tvRes2, tvRes3, tvRes4;

    // Variables de control del juego
    private List<Pregunta> listaPreguntas;
    private int indiceActual = 0;
    private int puntajeTotal = 0;

    /**
     * Lógica de Racha:
     * rachaActual rastrea la racha vigente (positiva para aciertos, negativa para errores).
     * rachaMaxPartida guarda el pico más alto de aciertos consecutivos en este juego.
     */
    private int rachaActual = 0;
    private int rachaMaxPartida = 0;

    // Variables globales para estadísticas (Punto 7)
    private int pistasUsadasGlobal = 0;
    private int acertadasGlobal = 0;
    private String nombreUsuario;
    private String dificultadSeleccionada;

    // Control de estado por pregunta
    private boolean[] respondidaArray = new boolean[5];
    private String[] respuestaDadaArray = new String[5];
    private int[] puntosObtenidosArray = new int[5];
    private boolean[] pistaUsadaEnPreguntaArray = new boolean[5];

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_juego);

        nombreUsuario = getIntent().getStringExtra("user_name");
        dificultadSeleccionada = getIntent().getStringExtra("dificultad");

        initViews();

        Toolbar toolbar = findViewById(R.id.toolbarJuego);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("ArtemisQuiz");
        }

        listaPreguntas = BancoPreguntas.obtenerPartida(dificultadSeleccionada);

        if (listaPreguntas != null) {
            for (Pregunta p : listaPreguntas) {
                p.mezclarOpciones();
            }
        }

        // Al iniciar, informamos que hay una partida activa
        actualizarEstadoEnCurso();
        actualizarPantalla();
        setupListeners();
    }

    private void initViews() {
        tvDificultad = findViewById(R.id.textDificultadJuego);
        tvPuntaje = findViewById(R.id.textPuntajeJuego);
        tvPregunta = findViewById(R.id.textPregunta);
        btnOp1 = findViewById(R.id.btnOpcion1);
        btnOp2 = findViewById(R.id.btnOpcion2);
        btnOp3 = findViewById(R.id.btnOpcion3);
        btnOp4 = findViewById(R.id.btnOpcion4);
        tvRes1 = findViewById(R.id.tvResultado1);
        tvRes2 = findViewById(R.id.tvResultado2);
        tvRes3 = findViewById(R.id.tvResultado3);
        tvRes4 = findViewById(R.id.tvResultado4);
        btnAnt = findViewById(R.id.btnAnterior);
        btnSig = findViewById(R.id.btnSiguiente);
        btnPista = findViewById(R.id.btnPista);

        tvDificultad.setText("Dificultad:\n" + dificultadSeleccionada);
        tvPuntaje.setText("0");
    }

    private void actualizarPantalla() {
        if (listaPreguntas == null || listaPreguntas.isEmpty()) return;
        Pregunta p = listaPreguntas.get(indiceActual);
        tvPregunta.setText((indiceActual + 1) + ". " + p.getEnunciado());
        btnOp1.setText(p.getOpciones().get(0));
        btnOp2.setText(p.getOpciones().get(1));
        btnOp3.setText(p.getOpciones().get(2));
        btnOp4.setText(p.getOpciones().get(3));
        resetBotonesOpciones();
        if (respondidaArray[indiceActual]) {
            marcarColoresRespuesta(p, respuestaDadaArray[indiceActual], puntosObtenidosArray[indiceActual]);
            desactivarOpciones();
            btnSig.setEnabled(indiceActual < listaPreguntas.size() - 1);
        } else {
            btnSig.setEnabled(false);
        }
        btnAnt.setEnabled(indiceActual > 0);
    }

    private void setupListeners() {
        View.OnClickListener responderListener = v -> {
            Button b = (Button) v;
            validarRespuesta(b.getText().toString());
        };
        btnOp1.setOnClickListener(responderListener);
        btnOp2.setOnClickListener(responderListener);
        btnOp3.setOnClickListener(responderListener);
        btnOp4.setOnClickListener(responderListener);
        btnAnt.setOnClickListener(v -> { indiceActual--; actualizarPantalla(); });
        btnSig.setOnClickListener(v -> { indiceActual++; actualizarPantalla(); });
        btnPista.setOnClickListener(v -> usarPista());
    }

    private void validarRespuesta(String respuestaSeleccionada) {
        if (respondidaArray[indiceActual]) return;
        Pregunta p = listaPreguntas.get(indiceActual);
        boolean esCorrecta = respuestaSeleccionada.equals(p.getRespuestaCorrecta());
        int puntosBase = p.getDificultad().equalsIgnoreCase("Fácil") ? 2 : 4;
        int puntosPenalidad = p.getDificultad().equalsIgnoreCase("Fácil") ? 3 : 6;
        int cambioPuntaje = 0;

        if (esCorrecta) {
            acertadasGlobal++;
            rachaActual = (rachaActual >= 0) ? rachaActual + 1 : 1;

            // Registramos si esta es la racha más larga de esta partida
            if (rachaActual > rachaMaxPartida) {
                rachaMaxPartida = rachaActual;
            }

            int bonoRacha = (rachaActual > 1) ? (rachaActual - 1) : 0;
            cambioPuntaje = puntosBase + bonoRacha;
        } else {
            rachaActual = (rachaActual <= 0) ? rachaActual - 1 : -1;
            int penalidadRacha = (Math.abs(rachaActual) > 1) ? (Math.abs(rachaActual) - 1) : 0;
            cambioPuntaje = -(puntosPenalidad + penalidadRacha);
        }

        puntajeTotal += cambioPuntaje;
        tvPuntaje.setText(String.valueOf(puntajeTotal));
        respondidaArray[indiceActual] = true;
        respuestaDadaArray[indiceActual] = respuestaSeleccionada;
        puntosObtenidosArray[indiceActual] = cambioPuntaje;
        marcarColoresRespuesta(p, respuestaSeleccionada, cambioPuntaje);
        desactivarOpciones();

        // Sincronizamos el estado con el Manager antes de continuar
        actualizarEstadoEnCurso();

        if (indiceActual < listaPreguntas.size() - 1) {
            btnSig.setEnabled(true);
        } else {
            irAResultado();
        }
    }

    /**
     * Informa al StatsManager sobre el estado actual de la partida
     * para que pueda mostrarse como "En curso" en el Perfil.
     */
    private void actualizarEstadoEnCurso() {
        Partida actual = new Partida(dificultadSeleccionada, puntajeTotal, false, pistasUsadasGlobal, acertadasGlobal, rachaMaxPartida);
        StatsManager.getInstance().setPartidaEnCurso(actual);
    }

    private void irAResultado() {
        // Al terminar, la partida deja de estar "en curso" y pasa al historial
        StatsManager.getInstance().setPartidaEnCurso(null);

        // Creamos la partida final con rachaMaxPartida
        Partida pFinal = new Partida(dificultadSeleccionada, puntajeTotal, false, pistasUsadasGlobal, acertadasGlobal, rachaMaxPartida);
        StatsManager.getInstance().agregarPartida(pFinal);

        Intent intent = new Intent(this, ResultadoActivity.class);
        intent.putExtra("final_score", puntajeTotal);
        intent.putExtra("dificultad", dificultadSeleccionada);
        intent.putExtra("user_name", nombreUsuario);
        intent.putExtra("pistas_usadas", pistasUsadasGlobal);
        intent.putExtra("acertadas", acertadasGlobal);
        intent.putExtra("racha_max", rachaMaxPartida);
        startActivity(intent);
        finish();
    }

    private void marcarColoresRespuesta(Pregunta p, String respuestaUsuario, int puntos) {
        Button[] botones = {btnOp1, btnOp2, btnOp3, btnOp4};
        TextView[] resultados = {tvRes1, tvRes2, tvRes3, tvRes4};
        String textoPuntos = (puntos > 0) ? "+" + puntos : String.valueOf(puntos);
        int colorPuntos = (puntos > 0) ? Color.GREEN : Color.RED;
        for (int i = 0; i < botones.length; i++) {
            String textoBoton = botones[i].getText().toString();
            if (textoBoton.equals(p.getRespuestaCorrecta())) {
                botones[i].setBackgroundColor(Color.parseColor("#C8E6C9"));
                botones[i].setTextColor(Color.BLACK);
            }
            if (textoBoton.equals(respuestaUsuario)) {
                if (!respuestaUsuario.equals(p.getRespuestaCorrecta())) {
                    botones[i].setBackgroundColor(Color.parseColor("#FFCDD2"));
                }
                resultados[i].setText(textoPuntos);
                resultados[i].setTextColor(colorPuntos);
                resultados[i].setVisibility(View.VISIBLE);
            }
        }
    }

    private void desactivarOpciones() {
        btnOp1.setEnabled(false); btnOp2.setEnabled(false);
        btnOp3.setEnabled(false); btnOp4.setEnabled(false);
        btnPista.setEnabled(false);
    }

    private void usarPista() {
        if (pistasUsadasGlobal >= 3 || pistaUsadaEnPreguntaArray[indiceActual] || respondidaArray[indiceActual]) {
            Toast.makeText(this, "Pista no disponible", Toast.LENGTH_SHORT).show();
            return;
        }
        puntajeTotal -= 2;
        tvPuntaje.setText(String.valueOf(puntajeTotal));
        pistasUsadasGlobal++;
        pistaUsadaEnPreguntaArray[indiceActual] = true;

        // Sincronizamos después de usar pista
        actualizarEstadoEnCurso();

        Pregunta p = listaPreguntas.get(indiceActual);
        int ocultas = 0;
        Button[] botones = {btnOp1, btnOp2, btnOp3, btnOp4};
        for (Button b : botones) {
            if (!b.getText().toString().equals(p.getRespuestaCorrecta()) && ocultas < 2) {
                b.setVisibility(View.INVISIBLE);
                ocultas++;
            }
        }
    }

    private void resetBotonesOpciones() {
        Button[] botones = {btnOp1, btnOp2, btnOp3, btnOp4};
        TextView[] resultados = {tvRes1, tvRes2, tvRes3, tvRes4};
        for (int i = 0; i < botones.length; i++) {
            botones[i].setVisibility(View.VISIBLE);
            botones[i].setEnabled(true);
            botones[i].setBackgroundColor(Color.LTGRAY);
            botones[i].setTextColor(Color.BLACK);
            resultados[i].setVisibility(View.GONE);
            resultados[i].setText("");
        }
        btnPista.setEnabled(!pistaUsadaEnPreguntaArray[indiceActual] && !respondidaArray[indiceActual]);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == android.R.id.home) {
            // Si sale, ya no hay partida en curso
            StatsManager.getInstance().setPartidaEnCurso(null);

            // Guardamos la partida cancelada con el pico de racha alcanzado hasta ahora
            Partida pCancelada = new Partida(dificultadSeleccionada, puntajeTotal, true, pistasUsadasGlobal, acertadasGlobal, rachaMaxPartida);
            StatsManager.getInstance().agregarPartida(pCancelada);
            finish();
            return true;
        } else if (id == R.id.action_perfil) {
            // Aseguramos que el perfil vea los datos más recientes antes de abrirlo
            actualizarEstadoEnCurso();

            Intent intent = new Intent(this, PerfilActivity.class);
            intent.putExtra("user_name", nombreUsuario);
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}