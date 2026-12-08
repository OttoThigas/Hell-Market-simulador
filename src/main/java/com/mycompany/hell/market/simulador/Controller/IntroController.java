package com.mycompany.hell.market.simulador.Controller;

import com.mycompany.hell.market.simulador.App;
import com.mycompany.hell.market.simulador.Game.Narrativa;
import com.mycompany.hell.market.simulador.Util.Imagens;
import com.mycompany.hell.market.simulador.Util.Retratos;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

/** Introdução narrativa: cenas curtas com imagem, texto e botão Continuar. */
public class IntroController {
    @FXML private StackPane raiz;
    @FXML private ImageView fundo;
    @FXML private StackPane retratoBox;
    @FXML private Label tituloCena;
    @FXML private Label textoCena;
    @FXML private Label contador;
    @FXML private Button btnContinuar;

    private List<Narrativa.CenaIntro> cenas;
    private int indice = 0;

    @FXML private void initialize() {
        cenas = Narrativa.introducao();
        fundo.setPreserveRatio(false);
        fundo.setSmooth(false);
        fundo.fitWidthProperty().bind(raiz.widthProperty());
        fundo.fitHeightProperty().bind(raiz.heightProperty());
        mostrar();
    }

    private void mostrar() {
        Narrativa.CenaIntro c = cenas.get(indice);
        Image bg = Imagens.carregar(c.fundo);
        if (bg != null) fundo.setImage(bg);
        retratoBox.getChildren().clear();
        if (c.personagem != null) retratoBox.getChildren().add(Retratos.criar(c.personagem, 230, 290));
        tituloCena.setText(c.titulo);
        textoCena.setText(c.texto);
        contador.setText((indice + 1) + " / " + cenas.size());
        btnContinuar.setText(indice == cenas.size() - 1 ? "Criar meu mercador" : "Continuar");
    }

    @FXML private void continuar() {
        indice++;
        if (indice >= cenas.size()) { pular(); return; }
        mostrar();
    }

    @FXML private void pular() {
        try { App.setRoot("personagem"); } catch (Exception e) { e.printStackTrace(); }
    }
}
