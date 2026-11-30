package com.mycompany.hell.market.simulador.Controller;

import com.mycompany.hell.market.simulador.App;
import com.mycompany.hell.market.simulador.Util.Imagens;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

public class PrimaryController {

    @FXML private StackPane raiz;
    @FXML private ImageView fundo;
    @FXML private ImageView logo;
    @FXML private Label titulo;
    @FXML private Button btnJogar;
    @FXML private Button btnComoJogar;
    @FXML private Button btnSair;

    /**
     * Usa as artes da pasta resources/.../images se elas existirem.
     * Se faltar alguma, o menu continua funcionando com o visual em CSS.
     */
    @FXML private void initialize() {
        Image bg = Imagens.carregar("images/fundo_menu.png");
        if (bg != null) {
            fundo.setImage(bg);
            fundo.setPreserveRatio(false);
            fundo.setSmooth(false);
            fundo.fitWidthProperty().bind(raiz.widthProperty());
            fundo.fitHeightProperty().bind(raiz.heightProperty());
        }

        Image lg = Imagens.recortar(Imagens.carregar("images/logo.png"));
        if (lg != null) {
            logo.setImage(lg);
            logo.setPreserveRatio(true);
            logo.setSmooth(false);
            logo.setFitWidth(480);
            titulo.setVisible(false);
            titulo.setManaged(false);
        } else {
            logo.setManaged(false);
        }

        botaoImagem(btnJogar, "images/btn_jogar.png", 96);
        botaoImagem(btnComoJogar, "images/btn_como_jogar.png", 96);
        botaoImagem(btnSair, "images/btn_sair.png", 96);
    }

    /** Troca o botão de texto pela arte (já sem a margem transparente), todos com a mesma altura. */
    private void botaoImagem(Button b, String caminho, double altura) {
        Image img = Imagens.recortar(Imagens.carregar(caminho));
        if (img == null) return;
        ImageView v = new ImageView(img);
        v.setPreserveRatio(true);
        v.setSmooth(false);
        v.setFitHeight(altura);
        b.setText("");
        b.setGraphic(v);
        b.getStyleClass().add("botao-imagem");
        b.setOnMouseEntered(e -> b.setEffect(new ColorAdjust(0.0, 0.1, 0.18, 0.0)));
        b.setOnMouseExited(e -> b.setEffect(null));
    }

    @FXML private void jogar() throws Exception { App.setRoot("personagem"); }
    @FXML private void comoJogar() throws Exception { App.setRoot("explicarjogo"); }
    @FXML private void sair() { System.exit(0); }
}
