package com.example.lab1;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Clase que representa una pregunta individual del quiz.
 * Se utiliza el texto de la respuesta para validar el acierto,
 * permitiendo mezclar las opciones sin perder la referencia.
 */
public class Pregunta implements Serializable {
    private String enunciado;
    private List<String> opciones;
    private String respuestaCorrecta;
    private String dificultad;

    public Pregunta(String enunciado, String[] opciones, int indiceCorrecto, String dificultad) {
        this.enunciado = enunciado;
        // Guardamos el texto de la respuesta correcta antes de cualquier mezcla
        this.respuestaCorrecta = opciones[indiceCorrecto];
        // Convertimos el arreglo a una lista para facilitar la aleatoriedad
        this.opciones = new ArrayList<>(Arrays.asList(opciones));
        this.dificultad = dificultad;
    }
    public void mezclarOpciones() {
        Collections.shuffle(this.opciones);
    }

    public String getEnunciado() { return enunciado; }
    public List<String> getOpciones() { return opciones; }
    public String getRespuestaCorrecta() { return respuestaCorrecta; }
    public String getDificultad() { return dificultad; }
}