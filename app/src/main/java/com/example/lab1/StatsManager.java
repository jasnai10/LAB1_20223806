package com.example.lab1;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Gestor de Estadísticas (Singleton)
 * Se ha actualizado para calcular la racha más larga basada en el pico máximo de aciertos
 * registrado en cada partida individualmente.
 */
public class StatsManager {
    private static StatsManager instance;
    private List<Partida> historialPartidas;
    private String fechaInicioApp;

    // Variable para guardar la partida que se está jugando actualmente
    private Partida partidaEnCurso;

    private StatsManager() {
        historialPartidas = new ArrayList<>();
        fechaInicioApp = new SimpleDateFormat("dd/MM/yyyy - HH:mm a", Locale.getDefault()).format(new Date());
    }

    public static synchronized StatsManager getInstance() {
        if (instance == null) {
            instance = new StatsManager();
        }
        return instance;
    }

    // --- Lógica de Partida en Curso ---

    public void setPartidaEnCurso(Partida p) {
        this.partidaEnCurso = p;
    }

    public Partida getPartidaEnCurso() {
        return partidaEnCurso;
    }

    // --- Lógica de Historial ---

    public void agregarPartida(Partida p) {
        historialPartidas.add(p);
    }

    public List<Partida> getHistorialPartidas() {
        return historialPartidas;
    }

    public String getFechaInicioApp() {
        return fechaInicioApp;
    }

    // --- Métodos de cálculo ---

    /**
     * Calcula la racha más larga de aciertos de todo el historial.
     * Busca el valor máximo de 'rachaMax' entre todas las partidas jugadas.
     */
    public int getRachaMasLarga() {
        int rachaMaxGlobal = 0;
        for (Partida p : historialPartidas) {
            // Comparamos el pico de racha de esta partida con el máximo histórico encontrado
            if (p.getRachaMax() > rachaMaxGlobal) {
                rachaMaxGlobal = p.getRachaMax();
            }
        }
        return rachaMaxGlobal;
    }

    public double getPromedioPuntaje() {
        if (historialPartidas.isEmpty()) return 0;
        int suma = 0;
        int terminadas = 0;
        for (Partida p : historialPartidas) {
            if (!p.isCancelo()) {
                suma += p.getPuntaje();
                terminadas++;
            }
        }
        return terminadas == 0 ? 0 : (double) suma / terminadas;
    }

    public int getTotalAcertadas() {
        int total = 0;
        for (Partida p : historialPartidas) {
            total += p.getAcertadas();
        }
        return total;
    }
}