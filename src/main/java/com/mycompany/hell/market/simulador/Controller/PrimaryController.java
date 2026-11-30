package com.mycompany.hell.market.simulador.Controller;

import com.mycompany.hell.market.simulador.App;
import java.net.URL;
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
        Image bg = carregar("images/fundo_menu.png");
        if (bg != null) {
            fundo.setImage(bg);
            fundo.setPreserveRatio(false);
            fundo.setSmooth(false);
            fundo.fitWidthProperty().bind(raiz.widthProperty());
            fundo.fitHeightProperty().bind(raiz.heightProperty());
        }

        Image lg = carregar("images/logo.png");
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

        botaoImagem(btnJogar, "images/btn_jogar.png", 240);
        botaoImagem(btnComoJogar, "images/btn_como_jogar.png", 300);
        botaoImagem(btnSair, "images/btn_sair.png", 200);
    }

    private Image carregar(String caminho) {
        URL url = App.class.getResource(caminho);
        return url == null ? null : new Image(url.toExternalForm());
    }

    private void botaoImagem(Button b, String caminho, double largura) {
        Image img = carregar(caminho);
        if (img == null) return;
        ImageView v = new ImageView(img);
        v.setPreserveRatio(true);
        v.setSmooth(false);
        v.setFitWidth(largura);
        b.setText("");
        b.setGraphic(v);
        b.getStyleClass().add("botao-imagem");
        b.setOnMouseEntered(e -> b.setEffect(new ColorAdjust(0.0, 0.1, 0.18, 0.0)));
        b.setOnMouseExited(e -> b.setEffect(null));
    }

    @FXML private void jogar() throws Exception { App.setRoot("jogo"); }
    @FXML private void comoJogar() throws Exception { App.setRoot("explicarjogo"); }
    @FXML private void sair() { System.exit(0); }
}
