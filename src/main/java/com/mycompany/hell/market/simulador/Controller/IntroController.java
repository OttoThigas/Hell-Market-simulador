package com.mycompany.hell.market.simulador.Controller;

import com.mycompany.hell.market.simulador.App;
import com.mycompany.hell.market.simulador.Game.Narrativa;
import com.mycompany.hell.market.simulador.Util.Imagens;
import com.mycompany.hell.market.simulador.Util.Retratos;
import java.util.List;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

/** Introdução narrativa: cenas com arte em tela cheia, retrato do personagem, texto legível e botão Continuar. */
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
    private Timeline digitando;
    private String textoAtual = "";

    @FXML private void initialize() {
        cenas = Narrativa.introducao();
        Imagens.cobrir(fundo, null, raiz);
        mostrar();
    }

    private void mostrar() {
        Narrativa.CenaIntro c = cenas.get(indice);
        Image bg = Imagens.carregar(c.fundo);
        if (bg != null) {
            Imagens.trocarCobrindo(fundo, bg);
            FadeTransition ft = new FadeTransition(Duration.millis(450), fundo);
            ft.setFromValue(0.0);
            ft.setToValue(1.0);
            ft.play();
        }
        retratoBox.getChildren().clear();
        if (c.personagem != null) {
            retratoBox.getChildren().add(Retratos.comNome(c.personagem, 270));
        }
        tituloCena.setText(c.titulo);
        contador.setText((indice + 1) + " / " + cenas.size());
        btnContinuar.setText(indice == cenas.size() - 1 ? "Criar meu mercador" : "Continuar");
        escrever(c.texto);
    }

    /** Efeito de máquina de escrever (clicar em Continuar mostra o texto todo na hora). */
    private void escrever(String t) {
        if (digitando != null) digitando.stop();
        textoAtual = t;
        textoCena.setText("");
        if (t == null || t.isEmpty()) return;
        final int[] n = {0};
        digitando = new Timeline(new KeyFrame(Duration.millis(14), e -> {
            n[0] += 2;
            textoCena.setText(textoAtual.substring(0, Math.min(n[0], textoAtual.length())));
        }));
        digitando.setCycleCount((t.length() + 1) / 2);
        digitando.play();
    }

    private boolean aindaDigitando() {
        return digitando != null && digitando.getStatus() == javafx.animation.Animation.Status.RUNNING;
    }

    @FXML private void continuar() {
        if (aindaDigitando()) {
            digitando.stop();
            textoCena.setText(textoAtual);
            return;
        }
        indice++;
        if (indice >= cenas.size()) { pular(); return; }
        mostrar();
    }

    @FXML private void pular() {
        if (digitando != null) digitando.stop();
        try { App.setRoot("personagem"); } catch (Exception e) { e.printStackTrace(); }
    }
}
