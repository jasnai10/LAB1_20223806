package com.example.lab1;

import android.graphics.Color;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.List;
import java.util.Locale;

/**
 * Actividad que gestiona la visualización del perfil y estadísticas del jugador.
 * Implementa el Punto 7: Resumen estadístico e historial dinámico.
 */
public class PerfilActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_perfil);

        String nombre = getIntent().getStringExtra("user_name");
        StatsManager stats = StatsManager.getInstance();

        // 1. Configurar Toolbar
        Toolbar toolbar = findViewById(R.id.toolbarPerfil);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("ArtemisQuiz");
        }

        // 2. Datos generales
        TextView tvNombre = findViewById(R.id.tvNombreJugador);
        TextView tvFecha = findViewById(R.id.tvFechaInicio);
        tvNombre.setText("Jugador: " + (nombre != null ? nombre : "Invitado"));
        tvFecha.setText("Inicio sesión: " + stats.getFechaInicioApp());

        // 3. Tarjeta de Resumen (Cálculos basados en el StatsManager actualizado)
        TextView tvCant = findViewById(R.id.tvCantPartidas);
        TextView tvRacha = findViewById(R.id.tvRachaLarga);
        TextView tvPorcentaje = findViewById(R.id.tvPorcentajeAcertadas);
        TextView tvProm = findViewById(R.id.tvPromedio);

        List<Partida> historial = stats.getHistorialPartidas();
        Partida enCurso = stats.getPartidaEnCurso();

        int numPartidasHistorial = historial.size();
        // Para el porcentaje, contamos también la partida que se está jugando actualmente
        int totalPartidasParaPorcentaje = numPartidasHistorial + (enCurso != null ? 1 : 0);

        tvCant.setText("Cantidad de Partidas: " + numPartidasHistorial);

        // Muestra el máximo histórico de rachaMax entre todas las partidas
        tvRacha.setText("Racha más larga de aciertos: " + stats.getRachaMasLarga());

        // Cálculo de porcentaje sobre el total de preguntas intentadas (5 por cada partida iniciada)
        int totalPreguntasIntentadas = totalPartidasParaPorcentaje * 5;
        int totalAciertos = stats.getTotalAcertadas() + (enCurso != null ? enCurso.getAcertadas() : 0);

        double porcentaje = totalPreguntasIntentadas > 0
                ? (totalAciertos / (double) totalPreguntasIntentadas) * 100
                : 0.0;

        tvPorcentaje.setText(String.format(Locale.getDefault(), "Porcentaje de preguntas acertadas: %.2f%%", porcentaje));
        tvProm.setText(String.format(Locale.getDefault(), "Promedio de puntaje: %.2f", stats.getPromedioPuntaje()));

        // 4. Historial Dinámico
        LinearLayout container = findViewById(R.id.containerHistorial);
        container.removeAllViews();

        // --- PARTIDA EN CURSO (Diseño simple en anaranjado) ---
        if (enCurso != null) {
            TextView tvEnCurso = new TextView(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            params.setMargins(0, 8, 0, 8);
            tvEnCurso.setLayoutParams(params);
            tvEnCurso.setPadding(10, 10, 10, 10);
            tvEnCurso.setTextSize(14);

            // Formato: Juego X: Partida en curso (Dificultad)
            String textoEnCurso = String.format(Locale.getDefault(),
                    "Juego %d: Partida en curso (%s)",
                    numPartidasHistorial + 1, enCurso.getDificultad());

            tvEnCurso.setText(textoEnCurso);
            tvEnCurso.setTextColor(Color.parseColor("#FF9800")); // Anaranjado simple

            container.addView(tvEnCurso);

            View divider = new View(this);
            divider.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1));
            divider.setBackgroundColor(Color.LTGRAY);
            container.addView(divider);
        }

        // --- PARTIDAS FINALIZADAS ---
        if (historial.isEmpty() && enCurso == null) {
            TextView tvVacio = new TextView(this);
            tvVacio.setText("No hay actividad registrada.");
            tvVacio.setPadding(0, 20, 0, 0);
            container.addView(tvVacio);
        } else {
            // Recorremos el historial
            for (int i = 0; i < numPartidasHistorial; i++) {
                Partida p = historial.get(i);
                TextView item = new TextView(this);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                params.setMargins(0, 8, 0, 8);
                item.setLayoutParams(params);
                item.setPadding(10, 10, 10, 10);
                item.setTextSize(14);

                String texto;
                if (p.isCancelo()) {
                    texto = String.format(Locale.getDefault(), "Juego %d: Canceló", (i + 1));
                    item.setTextColor(Color.BLACK);
                } else {
                    texto = String.format(Locale.getDefault(),
                            "Juego %d: %s | Pistas: %d | Puntaje: %d",
                            (i + 1), p.getDificultad(), p.getPistas(), p.getPuntaje());
                    // Verde si el puntaje es positivo, rojo si es negativo
                    item.setTextColor(p.getPuntaje() >= 0 ? Color.parseColor("#2E7D32") : Color.RED);
                }

                item.setText(texto);
                container.addView(item);

                View divider = new View(this);
                divider.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1));
                divider.setBackgroundColor(Color.LTGRAY);
                container.addView(divider);
            }
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}