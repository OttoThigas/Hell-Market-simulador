package com.mycompany.hell.market.simulador.Util;

import com.mycompany.hell.market.simulador.DAO.JogadorDAO;
import com.mycompany.hell.market.simulador.Model.Jogador;

/**
 * Guarda o estado da jornada atual (quem está jogando, dinheiro, bônus).
 * É estático para todas as telas enxergarem o mesmo jogo.
 */
public class GameState {
    public static final double DINHEIRO_INICIAL = 500.0;
    /** Custo fixo cobrado a cada contrato entregue (aluguel do inferno). */
    public static final double CUSTO_POR_ENTREGA = 20.0;

    private static boolean ativo = false;
    private static int jogadorId;
    private static int partidaId;
    private static String nome = "";
    private static double dinheiro;
    private static double bonusLucro; // em %
    private static int entregas;

    public static void iniciar(int jogadorId, int partidaId, String nome) {
        GameState.jogadorId = jogadorId;
        GameState.partidaId = partidaId;
        GameState.nome = nome;
        GameState.dinheiro = DINHEIRO_INICIAL;
        GameState.bonusLucro = 0;
        GameState.entregas = 0;
        GameState.ativo = true;
    }

    public static void encerrar() { ativo = false; }

    public static boolean isAtivo() { return ativo; }
    public static int getJogadorId() { return jogadorId; }
    public static int getPartidaId() { return partidaId; }
    public static String getNome() { return nome; }
    public static double getDinheiro() { return dinheiro; }
    public static double getBonusLucro() { return bonusLucro; }
    public static int getEntregas() { return entregas; }

    public static void somarBonus(double percentual) { bonusLucro += percentual; }
    public static void registrarEntrega() { entregas++; }

    /** Soma (ou subtrai, se negativo) dinheiro e salva no banco. */
    public static void mudarDinheiro(double valor) {
        dinheiro += valor;
        try {
            new JogadorDAO().atualizar(new Jogador(jogadorId, nome, dinheiro));
        } catch (Exception e) {
            System.err.println("Não foi possível salvar o dinheiro: " + e.getMessage());
        }
    }

    public static String saldoTexto() {
        return String.format("%s  |  Dinheiro: R$ %.2f  |  Bônus de lucro: +%.0f%%  |  Contratos feitos: %d",
                nome, dinheiro, bonusLucro, entregas);
    }
}
