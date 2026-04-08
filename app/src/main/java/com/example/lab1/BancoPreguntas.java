package com.example.lab1;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BancoPreguntas {

    public static List<Pregunta> obtenerPartida(String modo) {
        List<Pregunta> bancoCompleto = new ArrayList<>();

        // --- PREGUNTAS FÁCILES (Artemis II y Conceptos Básicos) ---
        bancoCompleto.add(new Pregunta(
                "¿Cuántos astronautas conforman la tripulación de Artemis II?",
                new String[]{"2 astronautas", "3 astronautas", "4 astronautas", "6 astronautas"},
                2, "Fácil"
        ));
        bancoCompleto.add(new Pregunta(
                "¿Cuál es el objetivo principal de la misión Artemis II?",
                new String[]{"Aterrizar en Marte", "Vuelo tripulado alrededor de la Luna", "Establecer una base minera", "Reparar el telescopio James Webb"},
                1, "Fácil"
        ));
        bancoCompleto.add(new Pregunta(
                "¿Cómo se llama la cápsula en la que viajarán los astronautas?",
                new String[]{"Apollo", "Dragon", "Orion", "Starliner"},
                2, "Fácil"
        ));
        bancoCompleto.add(new Pregunta(
                "¿Qué agencia espacial lidera el programa Artemis?",
                new String[]{"ESA", "Roscosmos", "NASA", "SpaceX"},
                2, "Fácil"
        ));
        bancoCompleto.add(new Pregunta(
                "¿Cuál es el cohete más potente del mundo usado para Artemis?",
                new String[]{"Falcon Heavy", "Saturn V", "SLS (Space Launch System)", "Starship"},
                2, "Fácil"
        ));

        // --- PREGUNTAS DIFÍCILES (Detalles Técnicos Artemis II) ---
        bancoCompleto.add(new Pregunta(
                "¿Cuál de estos astronautas NO es parte de la misión Artemis II?",
                new String[]{"Reid Wiseman", "Victor Glover", "Neil Armstrong", "Christina Koch"},
                2, "Difícil"
        ));
        bancoCompleto.add(new Pregunta(
                "¿Qué astronauta de Artemis II representa a la Agencia Espacial Canadiense (CSA)?",
                new String[]{"Jeremy Hansen", "Victor Glover", "Reid Wiseman", "Christina Koch"},
                0, "Difícil"
        ));
        bancoCompleto.add(new Pregunta(
                "¿Qué componente crítico de la nave Orion es proporcionado por la ESA?",
                new String[]{"El escudo térmico", "El Módulo de Servicio Europeo (ESM)", "El sistema de escape", "Los paracaídas"},
                1, "Difícil"
        ));
        bancoCompleto.add(new Pregunta(
                "¿Aproximadamente cuánto tiempo durará la misión Artemis II?",
                new String[]{"3 días", "10 días", "30 días", "6 meses"},
                1, "Difícil"
        ));
        bancoCompleto.add(new Pregunta(
                "¿Desde qué plataforma de lanzamiento histórica despegará el SLS?",
                new String[]{"LC-39A", "LC-39B", "Vandenberg SLC-4", "Boca Chica"},
                1, "Difícil"
        ));

        List<Pregunta> listaFiltrada = new ArrayList<>();

        // Lógica de filtrado para el modo Aleatorio o Selección Directa
        if (modo.equalsIgnoreCase("Aleatorio")) {
            listaFiltrada.addAll(bancoCompleto);
        } else {
            for (Pregunta p : bancoCompleto) {
                if (p.getDificultad().equalsIgnoreCase(modo)) {
                    listaFiltrada.add(p);
                }
            }
        }

        Collections.shuffle(listaFiltrada);

        return listaFiltrada.subList(0, Math.min(5, listaFiltrada.size()));
    }
}