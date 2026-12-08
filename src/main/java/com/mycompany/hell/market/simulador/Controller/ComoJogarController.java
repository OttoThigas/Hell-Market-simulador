package com.mycompany.hell.market.simulador.Controller;

import com.mycompany.hell.market.simulador.App;
import com.mycompany.hell.market.simulador.Util.Imagens;
import javafx.fxml.FXML;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

public class ComoJogarController {
    @FXML private StackPane raiz;
    @FXML private ImageView fundo;

    @FXML private void initialize() {
        Image bg = Imagens.carregar("images/fundo_comojogar.png");
        if (bg != null) {
            fundo.setImage(bg);
            fundo.setPreserveRatio(false);
            fundo.setSmooth(false);
            fundo.fitWidthProperty().bind(raiz.widthProperty());
            fundo.fitHeightProperty().bind(raiz.heightProperty());
        }
    }

    @FXML private void voltar() throws Exception { App.setRoot("primary"); }
}
