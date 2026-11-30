package com.mycompany.hell.market.simulador.Controller;

import com.mycompany.hell.market.simulador.App;
import com.mycompany.hell.market.simulador.DAO.JogadorDAO;
import com.mycompany.hell.market.simulador.DAO.JornadaDAO;
import com.mycompany.hell.market.simulador.Model.Jogador;
import com.mycompany.hell.market.simulador.Util.GameState;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;

/** Primeira tela do jogo: criação do personagem. */
public class PersonagemController {
    @FXML private TextField nomeJogador;
    @FXML private RadioButton rbArmeiro;
    @FXML private RadioButton rbRitualista;
    @FXML private RadioButton rbAlquimista;
    @FXML private Label mensagem;

    @FXML private void iniciar() {
        String nome = nomeJogador.getText().trim();
        if (nome.isEmpty()) { mensagem.setText("Dê um nome ao seu mercador."); return; }
        if (nome.length() > 20) { mensagem.setText("O nome pode ter no máximo 20 letras."); return; }

        String classe = "Armeiro Infernal";
        String categoria = "Armamentos";
        if (rbRitualista.isSelected()) { classe = "Ritualista Sombrio"; categoria = "Ritual"; }
        if (rbAlquimista.isSelected()) { classe = "Alquimista de Pactos"; categoria = "Pacto"; }

        try {
            int jogadorId = new JogadorDAO().inserirRetornandoId(new Jogador(0, nome, GameState.DINHEIRO_INICIAL));
            JornadaDAO jornada = new JornadaDAO();
            jornada.reiniciarMundo();
            jornada.bonusInicial(categoria);
            int partidaId = jornada.iniciar(jogadorId);
            GameState.iniciar(jogadorId, partidaId, nome, classe);
            App.setRoot("mercado");
        } catch (Exception e) {
            mensagem.setText("Erro ao criar o personagem (o banco está ligado e atualizado?): " + e.getMessage());
        }
    }

    @FXML private void voltar() throws Exception { App.setRoot("primary"); }
}
