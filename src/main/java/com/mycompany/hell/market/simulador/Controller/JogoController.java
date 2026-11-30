package com.mycompany.hell.market.simulador.Controller;

import com.mycompany.hell.market.simulador.App;
import com.mycompany.hell.market.simulador.DAO.JogadorDAO;
import com.mycompany.hell.market.simulador.DAO.JornadaDAO;
import com.mycompany.hell.market.simulador.Model.Jogador;
import com.mycompany.hell.market.simulador.Util.GameState;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class JogoController {
    @FXML private TextField nomeJogador;
    @FXML private Label mensagem;
    @FXML private Label saldo;

    @FXML private void initialize() {
        if (GameState.isAtivo()) {
            saldo.setText(GameState.saldoTexto());
            mensagem.setText("Jornada em andamento. Continue pelos contratos ou comece uma nova.");
        } else {
            saldo.setText("");
            mensagem.setText("Cadastre o jogador para iniciar sua jornada.");
        }
    }

    @FXML private void iniciar() {
        try {
            String nome = nomeJogador.getText().trim();
            if (nome.isEmpty()) { mensagem.setText("Digite o nome do jogador."); return; }
            JogadorDAO dao = new JogadorDAO();
            dao.inserir(new Jogador(0, nome, GameState.DINHEIRO_INICIAL));
            int jogadorId = 0;
            // Recupera o jogador recém-criado pelo último ID para iniciar a partida.
            try (java.sql.Connection c = com.mycompany.hell.market.simulador.Util.Conexao.conectar();
                 java.sql.PreparedStatement s = c.prepareStatement("SELECT id FROM jogadores WHERE nome=? ORDER BY id DESC LIMIT 1")) {
                s.setString(1, nome);
                java.sql.ResultSet r = s.executeQuery();
                if (r.next()) jogadorId = r.getInt("id");
            }
            JornadaDAO jornada = new JornadaDAO();
            jornada.reiniciarMundo();
            int partidaId = jornada.iniciar(jogadorId);
            GameState.iniciar(jogadorId, partidaId, nome);
            saldo.setText(GameState.saldoTexto());
            mensagem.setText("Jornada iniciada! Você começa com 2 unidades de cada produto. Escolha um contrato.");
        } catch (Exception e) { mensagem.setText("Erro ao iniciar: " + e.getMessage()); }
    }

    private boolean jogando() {
        if (!GameState.isAtivo()) { mensagem.setText("Inicie uma jornada primeiro."); return false; }
        return true;
    }

    @FXML private void contratos() throws Exception { if (jogando()) App.setRoot("contratos"); }
    @FXML private void estoque() throws Exception { if (jogando()) App.setRoot("estoque"); }
    @FXML private void upgrades() throws Exception { if (jogando()) App.setRoot("upgrades"); }
    @FXML private void menu() throws Exception { App.setRoot("primary"); }
}
