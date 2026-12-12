package com.mycompany.hell.market.simulador.Game;

import com.mycompany.hell.market.simulador.Util.GameState;
import java.util.ArrayList;
import java.util.List;

/** Finais do jogo. Dependem de reputação, dívida paga e alianças feitas durante a partida. */
public class Finais {

    public enum Tipo {
        IMPERADOR("FINAL_IMPERADOR", "FINAL DO IMPERADOR", "images/finais/final_imperador.png"),
        SERVO("FINAL_SERVO", "FINAL DO SERVO", "images/finais/final_servo.png"),
        TRAIDOR("FINAL_TRAIDOR", "FINAL DO TRAIDOR", "images/finais/final_traidor.png"),
        FALENCIA("FALIU", "FALÊNCIA!", "images/finais/final_falencia.png");

        private final String status, titulo, arte;
        Tipo(String status, String titulo, String arte) { this.status = status; this.titulo = titulo; this.arte = arte; }
        public String status() { return status; }
        public String titulo() { return titulo; }
        /** Caminho da arte do final (em resources/.../images/finais). */
        public String arte() { return arte; }
    }

    public static final int REP_IMPERADOR = 60;
    public static final int REP_TRAIDOR = 40;
    public static final int ALIANCAS_TRAIDOR = 2;

    public static boolean podeImperador() {
        return GameState.getDivida() <= 0 && GameState.getReputacao() >= REP_IMPERADOR;
    }

    public static boolean podeTraidor() {
        return GameState.getAliancas() >= ALIANCAS_TRAIDOR && GameState.getReputacao() >= REP_TRAIDOR;
    }

    /** Situação atual (para Lúcifer comentar na cena final). */
    public static String resumoSituacao() {
        return String.format("Dívida restante: R$ %.0f  |  Reputação: %d (%s)  |  Aliados: %s",
                GameState.getDivida(), GameState.getReputacao(), GameState.getNivelReputacao(),
                GameState.getAliados().isEmpty() ? "nenhum" : String.join(", ", GameState.getAliados()));
    }

    /** Textos dos botões da cena final; a posição de cada um corresponde a tipos().get(i). */
    public static List<String> opcoes() {
        List<String> o = new ArrayList<>();
        o.add("Entregar o contrato e exigir a minha liberdade");
        o.add("Entregar o contrato e continuar servindo");
        if (podeTraidor()) o.add("Revelar a aliança e derrubar o sistema de Lúcifer");
        return o;
    }

    /** Resolve a escolha feita na cena final e devolve o final alcançado. */
    public static Tipo resolver(int escolha) {
        if (escolha == 2 && podeTraidor()) return Tipo.TRAIDOR;
        if (escolha == 0 && podeImperador()) return Tipo.IMPERADOR;
        return Tipo.SERVO;
    }

    /** Fala de Lúcifer logo antes de o jogador escolher. */
    public static String falaLucifer() {
        return "Tudo o que pedi... em ordem. Impressionante, " + GameState.getNome() + ". Agora diga: o que você quer de mim?\n\n" + resumoSituacao();
    }

    /** Explica por que a liberdade foi negada (quando o jogador tentou e não podia). */
    public static String motivoNegado() {
        StringBuilder sb = new StringBuilder("Lúcifer ri baixinho: \"Liberdade? Você ainda não a merece.\" ");
        if (GameState.getDivida() > 0) sb.append(String.format("(Dívida pendente: R$ %.0f.) ", GameState.getDivida()));
        if (GameState.getReputacao() < REP_IMPERADOR) sb.append("(Reputação abaixo de " + REP_IMPERADOR + ".)");
        return sb.toString();
    }

    public static String epilogo(Tipo t, double ganho) {
        String n = GameState.getNome();
        switch (t) {
            case IMPERADOR:
                return String.format("Lúcifer rasgou o contrato diante de toda a corte. Livre da dívida e adorado pelos demônios, %s tornou-se o maior comerciante do Inferno. "
                        + "Até os tronos passaram a consultar as suas tabelas de preço. (Pagamento final: R$ %.0f)", n, ganho);
            case TRAIDOR:
                return String.format("Quando Lúcifer ergueu a mão, %s abriu os cofres e os livros que ninguém deveria ver. O velho sistema comercial ruiu, e em seu lugar nasceu o "
                        + "Mercado Livre do Inferno, comandado por %s. Lúcifer observa, de longe, pela primeira vez sem sorrir.",
                        String.join(", ", GameState.getAliados()), n);
            default:
                return String.format("%s cumpriu todas as exigências, mas o contrato continua em vigor. O mercado prospera, as prateleiras nunca ficam vazias... "
                        + "e a assinatura no pergaminho nunca desbota. Você é o servo mais eficiente do Inferno. (Pagamento final: R$ %.0f)", n, ganho);
        }
    }
}
