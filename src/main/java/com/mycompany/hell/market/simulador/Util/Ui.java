package com.mycompany.hell.market.simulador.Util;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/** Atalhos para montar telas em código com o visual do Hell Market. */
public class Ui {

    public static Label label(String texto, String... classes) {
        Label l = new Label(texto);
        for (String c : classes) l.getStyleClass().add(c);
        return l;
    }

    /** Label que quebra linha. */
    public static Label texto(String texto, String... classes) {
        Label l = label(texto, classes);
        l.setWrapText(true);
        return l;
    }

    public static Button botao(String texto, Runnable acao, String... classes) {
        Button b = new Button(texto);
        for (String c : classes) b.getStyleClass().add(c);
        b.setOnAction(e -> acao.run());
        return b;
    }

    public static ProgressBar barra(double progresso, String... classes) {
        ProgressBar p = new ProgressBar(Math.max(0, Math.min(1, progresso)));
        for (String c : classes) p.getStyleClass().add(c);
        return p;
    }

    public static Region espaco() {
        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);
        return r;
    }

    public static VBox caixaV(double espacamento, Node... filhos) {
        VBox v = new VBox(espacamento);
        v.getChildren().addAll(filhos);
        return v;
    }

    public static HBox caixaH(double espacamento, Node... filhos) {
        HBox h = new HBox(espacamento);
        h.setAlignment(Pos.CENTER_LEFT);
        h.getChildren().addAll(filhos);
        return h;
    }

    /** Cartão com moldura escura e detalhe dourado. */
    public static VBox cartao(String... classes) {
        VBox v = new VBox(6);
        v.getStyleClass().add("cartao");
        for (String c : classes) v.getStyleClass().add(c);
        v.setPadding(new Insets(10, 14, 10, 14));
        return v;
    }
}
