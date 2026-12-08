package com.mycompany.hell.market.simulador.Util;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

/** Ícones de produtos: images/produtos/&lt;nome&gt;.png ou um selo colorido com as iniciais. */
public class Icones {

    public static Node produto(String nome, String categoria, double tamanho) {
        Image img = Imagens.carregar("images/produtos/" + Texto.slug(nome) + ".png");
        if (img != null) {
            ImageView v = new ImageView(img);
            v.setPreserveRatio(true);
            v.setSmooth(false);
            v.setFitWidth(tamanho);
            v.setFitHeight(tamanho);
            StackPane sp = new StackPane(v);
            sp.setMinSize(tamanho, tamanho);
            sp.setPrefSize(tamanho, tamanho);
            sp.setMaxSize(tamanho, tamanho);
            return sp;
        }
        String cor = "#5a1a1a";
        if ("Ritual".equals(categoria)) cor = "#4a1a5a";
        else if ("Pacto".equals(categoria)) cor = "#1a4a5a";
        else if ("Lendário".equals(categoria)) cor = "#8a6a10";

        String[] palavras = nome.split(" ");
        String ini = palavras[0].substring(0, 1).toUpperCase();
        if (palavras.length > 1) ini += palavras[palavras.length > 2 ? 2 : 1].substring(0, 1).toUpperCase();

        javafx.scene.control.Label l = new javafx.scene.control.Label(ini);
        l.getStyleClass().add("icone-inicial");
        l.setStyle("-fx-font-size: " + (int) (tamanho * 0.36) + "px;");
        StackPane sp = new StackPane(l);
        sp.setAlignment(Pos.CENTER);
        sp.setMinSize(tamanho, tamanho);
        sp.setPrefSize(tamanho, tamanho);
        sp.setMaxSize(tamanho, tamanho);
        sp.setStyle("-fx-background-color: " + cor + "; -fx-border-color: #c8962a; -fx-border-width: 2; -fx-background-radius: 6; -fx-border-radius: 6;");
        return sp;
    }
}
