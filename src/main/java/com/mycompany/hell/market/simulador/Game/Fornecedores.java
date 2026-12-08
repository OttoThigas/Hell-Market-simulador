package com.mycompany.hell.market.simulador.Game;

import com.mycompany.hell.market.simulador.Model.Produto;
import com.mycompany.hell.market.simulador.Util.GameState;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Fornecedores: o jogo sempre compra automaticamente do mais barato que está liberado. */
public class Fornecedores {

    public static class Fornecedor {
        public final String nome, descricao;
        public final double mult;
        public final Set<String> categorias;
        public final int repMin;
        public final int etapaMin; // libera também ao chegar nesta etapa (garante que o jogo é vencível)

        Fornecedor(String nome, String descricao, double mult, String[] cats, int repMin, int etapaMin) {
            this.nome = nome; this.descricao = descricao; this.mult = mult;
            this.categorias = new HashSet<>(Arrays.asList(cats));
            this.repMin = repMin; this.etapaMin = etapaMin;
        }

        public boolean disponivel() {
            return GameState.getReputacao() >= repMin || GameState.getEtapa() >= etapaMin;
        }

        public String requisito() {
            String s = "Reputação " + repMin;
            if (etapaMin < 99) s += " ou etapa " + etapaMin;
            return s;
        }
    }

    private static final List<Fornecedor> TODOS = new ArrayList<>();

    static {
        TODOS.add(new Fornecedor("Mercado das Almas", "Preço cheio. Vende armas, rituais e pactos.", 1.00,
                new String[]{"Armamentos", "Ritual", "Pacto"}, 0, 0));
        TODOS.add(new Fornecedor("Feira do Pecado", "12% mais barato em armas e rituais.", 0.88,
                new String[]{"Armamentos", "Ritual"}, 20, 99));
        TODOS.add(new Fornecedor("Alquimia de Lilith", "10% mais barato em produtos de Pacto.", 0.90,
                new String[]{"Pacto"}, 40, 99));
        TODOS.add(new Fornecedor("Contrabandista de Mammon", "Único que vende produtos Lendários.", 1.00,
                new String[]{"Lendário"}, 30, 3));
    }

    public static List<Fornecedor> todos() { return TODOS; }

    /** Fornecedor liberado mais barato para a categoria, ou null se nenhum vende. */
    public static Fornecedor melhorPara(String categoria) {
        Fornecedor melhor = null;
        for (Fornecedor f : TODOS) {
            if (!f.categorias.contains(categoria) || !f.disponivel()) continue;
            if (melhor == null || f.mult < melhor.mult) melhor = f;
        }
        return melhor;
    }

    /** Preço de 1 unidade (arredondado), ou -1 se nenhum fornecedor liberado vende. */
    public static double precoUnitario(Produto p, boolean comEventos) {
        Fornecedor f = melhorPara(p.getCategoria());
        if (f == null) return -1;
        double preco = p.getPreco() * f.mult * (1.0 - GameState.descontoCategoria(p.getCategoria()));
        if (comEventos) preco *= GameState.getMultPrecoEvento();
        return Math.max(1, Math.round(preco));
    }
}
