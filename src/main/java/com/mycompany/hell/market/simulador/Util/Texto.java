package com.mycompany.hell.market.simulador.Util;

import java.text.Normalizer;

/** Utilidades de texto (sem JavaFX). */
public class Texto {

    /** "Mefistófeles" -> "mefistofeles" (nome de arquivo de arte / chave de personagem). */
    public static String slug(String nome) {
        if (nome == null) return "";
        String s = Normalizer.normalize(nome, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return s.toLowerCase().replaceAll("[^a-z0-9]", "");
    }

    public static String dinheiro(double v) {
        return String.format("R$ %.0f", v);
    }
}
