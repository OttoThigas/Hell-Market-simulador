package com.mycompany.hell.market.simulador.Game;

import com.mycompany.hell.market.simulador.Util.GameState;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

/** Sistema de conquistas. Chame verificar() depois de ações importantes. */
public class Conquistas {

    public static class Conquista {
        public final String id, nome, descricao;
        private final BooleanSupplier cond;
        Conquista(String id, String nome, String descricao, BooleanSupplier cond) {
            this.id = id; this.nome = nome; this.descricao = descricao; this.cond = cond;
        }
        public boolean desbloqueada() { return GameState.getConquistas().contains(id); }
    }

    private static final List<Conquista> TODAS = new ArrayList<>();

    static {
        TODAS.add(new Conquista("C1", "Primeira Venda", "Entregue o seu primeiro contrato.", () -> GameState.getEntregas() >= 1));
        TODAS.add(new Conquista("C2", "Mercado Aberto", "Entregue 5 contratos.", () -> GameState.getEntregas() >= 5));
        TODAS.add(new Conquista("C3", "Mão de Ouro", "Tenha R$ 2000 em caixa.", () -> GameState.getDinheiro() >= 2000));
        TODAS.add(new Conquista("C4", "Nome Respeitado", "Alcance 60 de reputação.", () -> GameState.getReputacao() >= 60));
        TODAS.add(new Conquista("C5", "Alma Livre de Dívidas", "Quite a dívida com Belzebu.", () -> GameState.getDivida() <= 0));
        TODAS.add(new Conquista("C6", "Sobrevivente", "Enfrente 4 eventos infernais.", () -> GameState.getEventosVividos() >= 4));
        TODAS.add(new Conquista("C7", "Equipe Completa", "Contrate 4 funcionários.", () -> GameState.getFuncionarios().size() >= Funcionarios.MAXIMO));
        TODAS.add(new Conquista("C8", "Colecionador de Lendas", "Compre um produto Lendário.", () -> GameState.getLendariosComprados() >= 1));
        TODAS.add(new Conquista("C9", "Impecável", "Entregue 5 contratos seguidos sem falhar.", () -> GameState.getMaxStreak() >= 5));
        TODAS.add(new Conquista("C10", "Aliado dos Rebeldes", "Faça 2 alianças secretas.", () -> GameState.getAliancas() >= 2));
        TODAS.add(new Conquista("C11", "Maior Mercado", "Expanda o mercado ao máximo.", () -> GameState.getExpansao() >= GameState.EXP_MAX));
        TODAS.add(new Conquista("C12", "Quase Falido", "Peça um empréstimo a Mammon.", () -> GameState.getEmprestimos() >= 1));
    }

    public static List<Conquista> todas() { return TODAS; }

    /** Desbloqueia o que foi conquistado e avisa o jogador. */
    public static void verificar() {
        for (Conquista c : TODAS) {
            if (!c.desbloqueada() && c.cond.getAsBoolean() && GameState.desbloquearConquista(c.id)) {
                GameState.avisar("Conquista desbloqueada: " + c.nome + "!");
            }
        }
    }

    /** Conquistas ligadas ao final alcançado. */
    public static void registrarFinal(Finais.Tipo t) {
        if (t == Finais.Tipo.IMPERADOR && GameState.desbloquearConquista("F1")) GameState.avisar("Conquista: Imperador do Inferno!");
        if (t == Finais.Tipo.SERVO && GameState.desbloquearConquista("F2")) GameState.avisar("Conquista: Servo Perfeito!");
        if (t == Finais.Tipo.TRAIDOR && GameState.desbloquearConquista("F3")) GameState.avisar("Conquista: Traidor Revolucionário!");
    }

    public static String nomeDeFinal(String id) {
        if ("F1".equals(id)) return "Imperador do Inferno";
        if ("F2".equals(id)) return "Servo Perfeito";
        if ("F3".equals(id)) return "Traidor Revolucionário";
        return id;
    }
}
