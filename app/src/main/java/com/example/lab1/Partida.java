package com.example.lab1;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Clase que representa los datos de una partida.
 * Incluye rachaMax para guardar el pico de aciertos consecutivos de esta partida.
 */
public class Partida implements Serializable {
    private String dificultad;
    private int puntaje;
    private boolean cancelo;
    private int pistas;
    private int acertadas;
    private int rachaMax; // Guarda el récord de aciertos consecutivos en esta partida
    private String horaInicio;

    public Partida(String dificultad, int puntaje, boolean cancelo, int pistas, int acertadas, int rachaMax) {
        this.dificultad = dificultad;
        this.puntaje = puntaje;
        this.cancelo = cancelo;
        this.pistas = pistas;
        this.acertadas = acertadas;
        this.rachaMax = rachaMax;
        this.horaInicio = new SimpleDateFormat("HH:mm a", Locale.getDefault()).format(new Date());
    }

    // Getters necesarios para PerfilActivity y StatsManager
    public String getDificultad() { return dificultad; }
    public int getPuntaje() { return puntaje; }
    public boolean isCancelo() { return cancelo; }
    public int getPistas() { return pistas; }
    public int getAcertadas() { return acertadas; }
    public int getRachaMax() { return rachaMax; }
    public String getHoraInicio() { return horaInicio; }
}