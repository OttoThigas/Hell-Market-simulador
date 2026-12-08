package com.mycompany.hell.market.simulador.Game;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Evento com descrição e escolhas. Cada escolha executa um efeito e devolve o texto da consequência. */
public class EventoJogo {

    public static class Opcao {
        public final String texto;
        public final Supplier<String> efeito;
        public final Supplier<Boolean> disponivel; // null = sempre disponível

        Opcao(String texto, Supplier<Boolean> disponivel, Supplier<String> efeito) {
            this.texto = texto; this.disponivel = disponivel; this.efeito = efeito;
        }

        public boolean habilitada() { return disponivel == null || disponivel.get(); }
    }

    public final String id, titulo, personagem, texto;
    public final List<Opcao> opcoes = new ArrayList<>();

    public EventoJogo(String id, String titulo, String personagem, String texto) {
        this.id = id; this.titulo = titulo; this.personagem = personagem; this.texto = texto;
    }

    public EventoJogo opcao(String texto, Supplier<String> efeito) {
        opcoes.add(new Opcao(texto, null, efeito));
        return this;
    }

    public EventoJogo opcao(String texto, Supplier<Boolean> disponivel, Supplier<String> efeito) {
        opcoes.add(new Opcao(texto, disponivel, efeito));
        return this;
    }
}
