package com.mycompany.hell.market.simulador.Util;

import com.mycompany.hell.market.simulador.Game.Personagens;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.effect.DropShadow;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.ArcType;

/**
 * Retratos dos demônios. Usa images/demonios/&lt;nome&gt;.png se existir (ex.: mamon.png, mefistofeles.png);
 * se não houver arte, desenha um retrato padrão com as cores do personagem.
 */
public class Retratos {

    public static StackPane criar(String nome, double largura, double altura) {
        StackPane sp = new StackPane();
        sp.getStyleClass().add("retrato");
        sp.setMinSize(largura, altura);
        sp.setPrefSize(largura, altura);
        sp.setMaxSize(largura, altura);

        Image img = Imagens.carregar("images/demonios/" + Texto.slug(nome) + ".png");
        if (img == null && Texto.slug(nome).equals("mammon")) img = Imagens.carregar("images/demonios/mamon.png");
        Node conteudo;
        if (img != null) {
            ImageView v = new ImageView(img);
            v.setPreserveRatio(true);
            v.setSmooth(img.getWidth() > largura);
            v.setFitWidth(largura - 6);
            v.setFitHeight(altura - 6);
            conteudo = v;
        } else {
            conteudo = desenhar(nome, largura - 6, altura - 6);
        }
        sp.getChildren().add(conteudo);
        return sp;
    }

    /** Retrato grande com moldura dourada e uma placa com o nome e o titulo do personagem (usado nas cenas da historia). */
    public static VBox comNome(String nome, double tamanho) {
        StackPane ret = criar(nome, tamanho, tamanho);
        ret.getStyleClass().add("retrato-destaque");
        ret.setEffect(new DropShadow(28, Color.web("#000000", 0.85)));
        Personagens.Perfil p = Personagens.de(nome);
        Label placa = new Label(p.nome.toUpperCase());
        placa.getStyleClass().add("placa-nome");
        placa.setMaxWidth(tamanho);
        Label titulo = new Label(p.titulo);
        titulo.getStyleClass().add("placa-titulo");
        titulo.setMaxWidth(tamanho);
        VBox v = new VBox(0, ret, placa, titulo);
        v.setAlignment(Pos.CENTER);
        v.setMaxWidth(tamanho);
        v.setMaxHeight(VBox.USE_PREF_SIZE);
        return v;
    }

    private static Canvas desenhar(String nome, double w, double h) {
        Canvas c = new Canvas(w, h);
        GraphicsContext g = c.getGraphicsContext2D();
        Personagens.Perfil p = Personagens.de(nome);
        Color pele = Color.web(p.corPele);
        Color acento = Color.web(p.corAcento);

        g.setFill(new RadialGradient(0, 0, 0.5, 0.4, 0.8, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#5a1010")), new Stop(1, Color.web("#1a0508"))));
        g.fillRect(0, 0, w, h);

        double cx = w / 2, cy = h * 0.46, r = Math.min(w, h) * 0.27;

        // manto
        g.setFill(acento.darker().darker());
        g.fillPolygon(new double[]{cx - r * 1.5, cx + r * 1.5, cx + r * 2.1, cx - r * 2.1},
                new double[]{h * 0.74, h * 0.74, h, h}, 4);
        g.setFill(pele.darker());
        g.fillRect(cx - r * 0.45, cy + r * 0.8, r * 0.9, h * 0.74 - (cy + r * 0.8));

        // chifres
        g.setFill(Color.web("#e8d9b0"));
        g.fillPolygon(new double[]{cx - r * 0.85, cx - r * 1.45, cx - r * 0.35},
                new double[]{cy - r * 0.35, cy - r * 1.7, cy - r * 0.95}, 3);
        g.fillPolygon(new double[]{cx + r * 0.85, cx + r * 1.45, cx + r * 0.35},
                new double[]{cy - r * 0.35, cy - r * 1.7, cy - r * 0.95}, 3);

        // cabeça
        g.setFill(pele);
        g.fillOval(cx - r, cy - r * 1.1, r * 2, r * 2.2);

        // faixa de acento (coroa / adorno)
        g.setFill(acento);
        g.fillRect(cx - r * 0.95, cy - r * 0.85, r * 1.9, r * 0.14);

        // olhos brilhantes
        g.setFill(Color.web("#ffd24a"));
        g.fillOval(cx - r * 0.6, cy - r * 0.35, r * 0.4, r * 0.22);
        g.fillOval(cx + r * 0.2, cy - r * 0.35, r * 0.4, r * 0.22);
        g.setFill(Color.web("#2a0505"));
        g.fillOval(cx - r * 0.45, cy - r * 0.32, r * 0.1, r * 0.16);
        g.fillOval(cx + r * 0.35, cy - r * 0.32, r * 0.1, r * 0.16);

        // sorriso
        g.setStroke(Color.web("#2a0505"));
        g.setLineWidth(Math.max(2, r * 0.06));
        g.strokeArc(cx - r * 0.5, cy + r * 0.05, r, r * 0.6, 200, 140, ArcType.OPEN);

        // moldura dourada
        g.setStroke(Color.web("#8a6a1a"));
        g.setLineWidth(2);
        g.strokeRect(1, 1, w - 2, h - 2);
        return c;
    }
}
