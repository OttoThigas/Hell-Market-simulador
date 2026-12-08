package com.mycompany.hell.market.simulador.Game;

import com.mycompany.hell.market.simulador.Util.GameState;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntSupplier;

/** Missões secundárias. O progresso é calculado a partir dos contadores do GameState. */
public class Missoes {

    public static class Missao {
        public final String id, nome, descricao;
        public final int meta, etapaMin, premioRep, premioPontos;
        public final double premioDinheiro;
        private final IntSupplier prog;

        Missao(String id, String nome, String descricao, int meta, int etapaMin,
               double premioDinheiro, int premioRep, int premioPontos, IntSupplier prog) {
            this.id = id; this.nome = nome; this.descricao = descricao; this.meta = meta; this.etapaMin = etapaMin;
            this.premioDinheiro = premioDinheiro; this.premioRep = premioRep; this.premioPontos = premioPontos;
            this.prog = prog;
        }

        public int progresso() { return Math.min(meta, prog.getAsInt()); }
        public boolean concluida() { return progresso() >= meta; }
        public boolean resgatada() { return GameState.getMissoesResgatadas().contains(id); }

        public String premio() {
            StringBuilder sb = new StringBuilder();
            if (premioDinheiro > 0) sb.append("R$ ").append((int) premioDinheiro).append("  ");
            if (premioRep != 0) sb.append("+").append(premioRep).append(" reputação  ");
            if (premioPontos > 0) sb.append("+").append(premioPontos).append(" ponto de habilidade");
            return sb.toString().trim();
        }
    }

    private static final List<Missao> TODAS = new ArrayList<>();

    static {
        TODAS.add(new Missao("M1", "Primeiros Passos", "Entregue 2 contratos.", 2, 1, 60, 3, 0, () -> GameState.getEntregas()));
        TODAS.add(new Missao("M2", "Estoquista", "Compre 20 unidades de produtos.", 20, 1, 50, 0, 0, () -> GameState.getUnidadesCompradas()));
        TODAS.add(new Missao("M3", "Pontual", "Entregue 3 contratos seguidos sem falhar.", 3, 1, 0, 6, 0, () -> GameState.getMaxStreak()));
        TODAS.add(new Missao("M4", "Pagador de Belzebu", "Pague R$ 300 da sua dívida.", 300, 1, 0, 4, 1, () -> (int) GameState.getDividaPaga()));
        TODAS.add(new Missao("M5", "Time Infernal", "Tenha 2 funcionários contratados.", 2, 2, 80, 0, 0, () -> GameState.getFuncionarios().size()));
        TODAS.add(new Missao("M6", "Mercado em Expansão", "Expanda o mercado 1 vez.", 1, 2, 0, 5, 0, () -> GameState.getExpansao()));
        TODAS.add(new Missao("M7", "Sobrevivente", "Enfrente 3 eventos infernais.", 3, 2, 100, 0, 0, () -> GameState.getEventosVividos()));
        TODAS.add(new Missao("M8", "Respeitado", "Alcance 40 de reputação.", 40, 3, 200, 0, 1, () -> GameState.getReputacao()));
        TODAS.add(new Missao("M9", "Colecionador", "Compre 2 produtos Lendários.", 2, 3, 150, 3, 0, () -> GameState.getLendariosComprados()));
        TODAS.add(new Missao("M10", "Quitando o Inferno", "Quite toda a dívida do contrato.", 1, 3, 150, 8, 0, () -> GameState.getDivida() <= 0 ? 1 : 0));
    }

    public static List<Missao> todas() { return TODAS; }

    public static List<Missao> visiveis() {
        List<Missao> l = new ArrayList<>();
        for (Missao m : TODAS) if (m.etapaMin <= GameState.getEtapa()) l.add(m);
        return l;
    }

    public static Missao buscar(String id) {
        for (Missao m : TODAS) if (m.id.equals(id)) return m;
        return null;
    }
}
