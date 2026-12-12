package com.mycompany.hell.market.simulador.Controller;

import com.mycompany.hell.market.simulador.App;
import com.mycompany.hell.market.simulador.Game.Conquistas;
import com.mycompany.hell.market.simulador.Game.Finais;
import com.mycompany.hell.market.simulador.Util.GameState;
import com.mycompany.hell.market.simulador.Util.Imagens;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;

/** Tela de final: Imperador, Servo, Traidor ou Falência. */
public class FimController {
    @FXML private StackPane raiz;
    @FXML private ImageView fundo;
    @FXML private ImageView arte;
    @FXML private StackPane molduraArte;
    @FXML private Label titulo;
    @FXML private Label subtitulo;
    @FXML private Label texto;
    @FXML private Label estatisticas;
    @FXML private Label conquistas;

    @FXML private void initialize() {
        Finais.Tipo tipo = GameState.getFimTipo();
        titulo.setText(tipo.titulo());
        boolean derrota = tipo == Finais.Tipo.FALENCIA;
        titulo.getStyleClass().add(derrota ? "derrota" : "vitoria");

        // arte do final: fundo desfocado e escurecido + moldura com a arte nítida
        Image img = Imagens.carregar(tipo.arte());
        if (img != null) {
            ColorAdjust escuro = new ColorAdjust(0, -0.05, -0.58, 0);
            escuro.setInput(new GaussianBlur(28));
            fundo.setEffect(escuro);
            Imagens.cobrir(fundo, img, raiz);
            arte.setImage(img);
            arte.setFitWidth(Math.min(620, img.getWidth()));
            arte.fitHeightProperty().bind(raiz.heightProperty().multiply(0.46));
            molduraArte.setEffect(new DropShadow(36, derrota ? Color.web("#ff2a10", 0.7) : Color.web("#ffb000", 0.65)));
            if (derrota) molduraArte.getStyleClass().add("moldura-derrota");
        } else {
            molduraArte.setVisible(false);
            molduraArte.setManaged(false);
        }
        switch (tipo) {
            case IMPERADOR: subtitulo.setText("Você conquistou a liberdade e o maior mercado do Inferno."); break;
            case SERVO: subtitulo.setText("Você cumpriu os desafios, mas continua preso ao contrato."); break;
            case TRAIDOR: subtitulo.setText("Com seus aliados, você transformou o comércio do Inferno."); break;
            default: subtitulo.setText("O Inferno cobra caro de quem falha."); break;
        }
        texto.setText(GameState.getFimTexto());
        estatisticas.setText(String.format("%s (%s)  |  Etapa: %s  |  Contratos: %d  |  Reputação: %d  |  Dívida: R$ %.0f  |  Dinheiro final: R$ %.2f",
                GameState.getNome(), GameState.getClasse(), GameState.getNomeEtapa(), GameState.getEntregas(),
                GameState.getReputacao(), GameState.getDivida(), GameState.getDinheiro()));
        StringBuilder sb = new StringBuilder("Conquistas (" + GameState.getConquistas().size() + "): ");
        boolean primeiro = true;
        for (String id : GameState.getConquistas()) {
            String nome = id;
            for (Conquistas.Conquista c : Conquistas.todas()) if (c.id.equals(id)) nome = c.nome;
            if (id.startsWith("F")) nome = Conquistas.nomeDeFinal(id);
            if (!primeiro) sb.append(", ");
            sb.append(nome);
            primeiro = false;
        }
        if (primeiro) sb.append("nenhuma");
        conquistas.setText(sb.toString());
    }

    @FXML private void jogarDeNovo() throws Exception { App.setRoot("personagem"); }
    @FXML private void menu() throws Exception { App.setRoot("primary"); }
}
