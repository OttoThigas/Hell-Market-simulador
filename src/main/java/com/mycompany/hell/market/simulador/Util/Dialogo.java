package com.mycompany.hell.market.simulador.Util;

import com.mycompany.hell.market.simulador.App;
import com.mycompany.hell.market.simulador.Game.Cena;
import com.mycompany.hell.market.simulador.Game.EventoJogo;
import com.mycompany.hell.market.simulador.Game.Personagens;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

/**
 * Janelas de diálogo do jogo (modais): cenas de história, escolhas e eventos.
 * Mostre sempre depois que a tela já está visível (ex.: Platform.runLater), nunca dentro de initialize().
 */
public class Dialogo {

    private static class Janela {
        Stage st;
        Label titulo, pers, texto;
        VBox botoes;
    }

    private static Janela criar(String personagem) {
        Janela j = new Janela();
        j.st = new Stage();
        if (App.getStage() != null) j.st.initOwner(App.getStage());
        j.st.initModality(Modality.APPLICATION_MODAL);
        j.st.initStyle(StageStyle.UNDECORATED);
        j.st.setOnCloseRequest(e -> e.consume());

        Personagens.Perfil pf = Personagens.de(personagem);
        j.titulo = Ui.texto("", "titulo-menor");
        j.titulo.setPrefWidth(480);
        j.titulo.setMaxWidth(480);
        j.titulo.setMinHeight(Region.USE_PREF_SIZE);
        j.pers = Ui.label(pf.nome + "  -  " + pf.titulo, "subtitulo");
        j.texto = Ui.texto("", "fala");
        j.texto.setPrefWidth(480);
        j.texto.setMaxWidth(480);
        j.texto.setMinHeight(Region.USE_PREF_SIZE);
        j.botoes = new VBox(8);
        j.botoes.setPrefWidth(480);

        VBox direita = new VBox(10, j.titulo, j.pers, j.texto, j.botoes);
        HBox corpo = new HBox(18, Retratos.criar(personagem, 220, 220), direita);
        corpo.setPadding(new Insets(20));
        VBox raiz = new VBox(corpo);
        raiz.getStyleClass().add("dialogo-raiz");
        // cenas do Lucifer ganham a arte do salao do trono no topo
        if (Texto.slug(personagem).equals("lucifer")) {
            Image banner = Imagens.carregar("images/finais/cena_lucifer.png");
            if (banner != null) {
                ImageView bv = new ImageView(banner);
                bv.setPreserveRatio(true);
                bv.setSmooth(true);
                bv.setFitWidth(740);
                bv.setStyle("-fx-effect: dropshadow(gaussian, #000000, 12, 0.5, 0, 4);");
                VBox.setMargin(bv, new Insets(3, 3, 0, 3));
                raiz.getChildren().add(0, bv);
            }
        }

        Scene sc = new Scene(raiz);
        sc.getStylesheets().add(App.class.getResource("style.css").toExternalForm());
        j.st.setScene(sc);
        return j;
    }

    private static Button botao(String texto) {
        Button b = new Button(texto);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setWrapText(true);
        return b;
    }

    /** Mostra um texto com vários botões e devolve o índice do botão escolhido. */
    public static int mostrar(String personagem, String titulo, String texto, List<String> botoes) {
        final Janela j = criar(personagem);
        final int[] escolha = {0};
        j.titulo.setText(titulo);
        j.texto.setText(texto);
        for (int i = 0; i < botoes.size(); i++) {
            final int idx = i;
            Button b = botao(botoes.get(i));
            b.setOnAction(e -> { escolha[0] = idx; j.st.close(); });
            j.botoes.getChildren().add(b);
        }
        j.st.showAndWait();
        return escolha[0];
    }

    /** Cena simples com o botão Continuar. */
    public static void cena(String personagem, String titulo, String texto) {
        mostrar(personagem, titulo, texto, Arrays.asList("Continuar"));
    }

    public static void cena(Cena c) {
        cena(c.personagem, c.titulo, c.texto);
    }

    public static void cenas(List<Cena> lista) {
        for (Cena c : lista) cena(c);
    }

    /** Evento com escolhas: mostra a descrição, executa a escolha e mostra a consequência. */
    public static void evento(EventoJogo ev) {
        final Janela j = criar(ev.personagem);
        escolhas(j, ev);
        j.st.showAndWait();
    }

    private static void escolhas(final Janela j, final EventoJogo ev) {
        j.titulo.setText(ev.titulo);
        j.texto.setText(ev.texto);
        j.botoes.getChildren().clear();
        for (final EventoJogo.Opcao op : ev.opcoes) {
            Button b = botao(op.texto);
            b.setDisable(!op.habilitada());
            b.setOnAction(e -> {
                String resultado = op.efeito.get();
                resultado(j, resultado);
            });
            j.botoes.getChildren().add(b);
        }
    }

    private static void resultado(final Janela j, String texto) {
        j.titulo.setText("Consequência");
        j.texto.setText(texto);
        j.botoes.getChildren().clear();
        Button ok = botao("Continuar");
        ok.setOnAction(e -> j.st.close());
        j.botoes.getChildren().add(ok);
    }

    /** Auxiliar: lista de textos a partir de varargs. */
    public static List<String> lista(String... itens) {
        return new ArrayList<>(Arrays.asList(itens));
    }
}
