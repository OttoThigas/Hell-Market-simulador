package com.mycompany.hell.market.simulador.Util;

import com.mycompany.hell.market.simulador.DAO.JogadorDAO;
import com.mycompany.hell.market.simulador.DAO.JornadaDAO;
import com.mycompany.hell.market.simulador.Model.Jogador;
import com.mycompany.hell.market.simulador.Model.contrato;

/**
 * Guarda o estado da jornada atual (jogador, dinheiro, upgrades, contrato em atendimento).
 * É estático para todas as telas enxergarem o mesmo jogo.
 */
public class GameState {
    // ---- Regras do jogo (mude aqui para balancear) ----
    public static final double DINHEIRO_INICIAL = 500.0;
    public static final double CUSTO_ENTREGA = 20.0;        // aluguel cobrado a cada contrato entregue
    public static final double MULTA_DESISTENCIA = 25.0;    // multa se dispensar o demônio ou ele perder a paciência
    public static final int PACIENCIA_BASE = 90;            // segundos
    public static final int PACIENCIA_CHEFE_EXTRA = 60;     // Lúcifer é mais paciente
    public static final int CAPACIDADE_BASE = 10;           // unidades por produto
    public static final int UPGRADES_PARA_CHEFE = 3;        // upgrades comprados para Lúcifer aparecer
    public static final int CONTRATOS_PARA_CHEFE = 4;       // contratos entregues para Lúcifer aparecer

    private static boolean ativo = false;
    private static int jogadorId;
    private static int partidaId;
    private static String nome = "";
    private static String classe = "";
    private static double dinheiro;
    private static double bonusLucro;      // %
    private static int pacienciaExtra;     // segundos
    private static int capacidadeExtra;    // unidades
    private static int entregas;
    private static int upgradesComprados;
    private static contrato contratoAtual;
    private static String mensagemMercado = "";
    private static boolean fimVenceu;
    private static String fimTexto = "";

    public static void iniciar(int jogadorId, int partidaId, String nome, String classe) {
        GameState.jogadorId = jogadorId;
        GameState.partidaId = partidaId;
        GameState.nome = nome;
        GameState.classe = classe;
        GameState.dinheiro = DINHEIRO_INICIAL;
        GameState.bonusLucro = 0;
        GameState.pacienciaExtra = 0;
        GameState.capacidadeExtra = 0;
        GameState.entregas = 0;
        GameState.upgradesComprados = 0;
        GameState.contratoAtual = null;
        GameState.mensagemMercado = "Bem-vindo ao seu mercado no Inferno! Escolha um contrato na aba Contratos.";
        GameState.ativo = true;
    }

    /** Encerra a jornada (vitória ou falência) e registra no banco. As estatísticas continuam disponíveis para a tela final. */
    public static void terminar(boolean venceu, String texto) {
        fimVenceu = venceu;
        fimTexto = texto;
        ativo = false;
        contratoAtual = null;
        try {
            new JornadaDAO().finalizar(partidaId, venceu ? "VENCEU" : "FALIU");
        } catch (Exception e) {
            System.err.println("Partida não finalizada no banco: " + e.getMessage());
        }
    }

    public static boolean isAtivo() { return ativo; }
    public static int getJogadorId() { return jogadorId; }
    public static int getPartidaId() { return partidaId; }
    public static String getNome() { return nome; }
    public static String getClasse() { return classe; }
    public static double getDinheiro() { return dinheiro; }
    public static double getBonusLucro() { return bonusLucro; }
    public static int getEntregas() { return entregas; }
    public static int getUpgradesComprados() { return upgradesComprados; }
    public static boolean isFimVenceu() { return fimVenceu; }
    public static String getFimTexto() { return fimTexto; }

    public static contrato getContratoAtual() { return contratoAtual; }
    public static void setContratoAtual(contrato c) { contratoAtual = c; }

    public static int getPaciencia(boolean chefe) {
        return PACIENCIA_BASE + pacienciaExtra + (chefe ? PACIENCIA_CHEFE_EXTRA : 0);
    }
    public static int getCapacidade() { return CAPACIDADE_BASE + capacidadeExtra; }

    public static void somarBonusLucro(double percentual) { bonusLucro += percentual; }
    public static void registrarEntrega() { entregas++; }

    /** Aplica o efeito de um upgrade recém-comprado. */
    public static void aplicarUpgrade(String tipo, double valor) {
        switch (tipo) {
            case "PACIENCIA": pacienciaExtra += (int) valor; break;
            case "CAPACIDADE": capacidadeExtra += (int) valor; break;
            default: bonusLucro += valor; break;
        }
        upgradesComprados++;
    }

    /** Soma (ou subtrai, se negativo) dinheiro e salva no banco. */
    public static void mudarDinheiro(double valor) {
        dinheiro += valor;
        try {
            new JogadorDAO().atualizar(new Jogador(jogadorId, nome, dinheiro));
        } catch (Exception e) {
            System.err.println("Não foi possível salvar o dinheiro: " + e.getMessage());
        }
    }

    /** Recado que a próxima tela do mercado mostra (ex.: resultado do último atendimento). */
    public static void setMensagem(String m) { mensagemMercado = m; }
    public static String consumirMensagem() {
        String m = mensagemMercado;
        mensagemMercado = "";
        return m;
    }
}
