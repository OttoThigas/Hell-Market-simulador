package com.mycompany.hell.market.simulador.Controller;

import com.mycompany.hell.market.simulador.App;
import com.mycompany.hell.market.simulador.DAO.JogadorDAO;
import com.mycompany.hell.market.simulador.DAO.JornadaDAO;
import com.mycompany.hell.market.simulador.Game.Habilidades;
import com.mycompany.hell.market.simulador.Game.Narrativa;
import com.mycompany.hell.market.simulador.Model.Jogador;
import com.mycompany.hell.market.simulador.Util.Dialogo;
import com.mycompany.hell.market.simulador.Util.GameState;
import com.mycompany.hell.market.simulador.Util.Imagens;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

/** Criação do personagem (depois da introdução): nome e especialização. Em seguida, o primeiro diálogo. */
public class PersonagemController {
    @FXML private StackPane raiz;
    @FXML private ImageView fundo;
    @FXML private ImageView logo;
    @FXML private Label tituloAlt;
    @FXML private TextField nomeJogador;
    @FXML private RadioButton rbArmeiro;
    @FXML private RadioButton rbRitualista;
    @FXML private RadioButton rbAlquimista;
    @FXML private Label descClasse;
    @FXML private Label mensagem;

    @FXML private void initialize() {
        Image bg = Imagens.carregar("images/fundo_criacao.png");
        if (bg != null) {
            fundo.setImage(bg);
            fundo.setPreserveRatio(false);
            fundo.setSmooth(false);
            fundo.fitWidthProperty().bind(raiz.widthProperty());
            fundo.fitHeightProperty().bind(raiz.heightProperty());
        }
        Image lg = Imagens.recortar(Imagens.carregar("images/logo_criacao.png"));
        if (lg != null) {
            logo.setImage(lg);
            logo.setPreserveRatio(true);
            logo.setSmooth(false);
            logo.setFitHeight(110);
            tituloAlt.setVisible(false);
            tituloAlt.setManaged(false);
        } else {
            logo.setManaged(false);
        }
        atualizarClasse();
    }

    private String classeSelecionada() {
        if (rbRitualista.isSelected()) return Habilidades.RITUALISTA;
        if (rbAlquimista.isSelected()) return Habilidades.ALQUIMISTA;
        return Habilidades.ARMEIRO;
    }

    @FXML private void atualizarClasse() {
        String id = classeSelecionada();
        StringBuilder sb = new StringBuilder();
        sb.append(Habilidades.nomeClasse(id)).append("  -  ").append(Habilidades.estilo(id)).append("\n");
        sb.append("Passiva: ").append(Habilidades.passiva(id)).append("\n");
        sb.append("Habilidades a desenvolver: ");
        boolean primeiro = true;
        for (Habilidades.Hab h : Habilidades.da(id)) {
            if (!primeiro) sb.append(", ");
            sb.append(h.nome);
            primeiro = false;
        }
        descClasse.setText(sb.toString());
    }

    @FXML private void iniciar() {
        String nome = nomeJogador.getText().trim();
        if (nome.isEmpty()) { mensagem.setText("Dê um nome ao seu mercador."); return; }
        if (nome.length() > 20) { mensagem.setText("O nome pode ter no máximo 20 letras."); return; }

        String id = classeSelecionada();
        String classe = Habilidades.nomeClasse(id);
        String categoria = Habilidades.categoria(id);

        try {
            int jogadorId = new JogadorDAO().inserirRetornandoId(new Jogador(0, nome, GameState.DINHEIRO_INICIAL));
            JornadaDAO jornada = new JornadaDAO();
            jornada.reiniciarMundo();
            jornada.bonusInicial(categoria);
            int partidaId = jornada.iniciar(jogadorId);
            GameState.iniciar(jogadorId, partidaId, nome, classe);
            GameState.marcarEncontro("belzebu");
        } catch (Exception e) {
            mensagem.setText("Erro ao criar o personagem (o banco está ligado e atualizado?): " + e.getMessage());
            return;
        }
        try {
            Dialogo.cenas(Narrativa.primeiroDialogo());
            App.setRoot("mercado");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML private void voltar() throws Exception { App.setRoot("primary"); }
}
