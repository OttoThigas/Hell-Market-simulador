package com.mycompany.hell.market.simulador.Controller;

import com.mycompany.hell.market.simulador.App;
import com.mycompany.hell.market.simulador.DAO.ContratoDAO;
import com.mycompany.hell.market.simulador.DAO.PedidoDAO;
import com.mycompany.hell.market.simulador.DAO.ProdutoDAO;
import com.mycompany.hell.market.simulador.Model.ItemContrato;
import com.mycompany.hell.market.simulador.Model.Produto;
import com.mycompany.hell.market.simulador.Model.contrato;
import com.mycompany.hell.market.simulador.Util.GameState;
import com.mycompany.hell.market.simulador.Util.Imagens;
import com.mycompany.hell.market.simulador.Util.Loja;
import java.util.Map;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/** Tela de atendimento: o demônio chega, diz o que quer, e você tem pouco tempo para atendê-lo. */
public class AtendimentoController {
    @FXML private Label demonioNome;
    @FXML private Label dificuldade;
    @FXML private Label saldo;
    @FXML private Label tempo;
    @FXML private Label inicial;
    @FXML private Label fala;
    @FXML private Label pagamento;
    @FXML private Label mensagem;
    @FXML private ProgressBar paciencia;
    @FXML private ImageView arte;
    @FXML private VBox itensBox;
    @FXML private Button btnEntregar;

    private contrato ct;
    private Timeline relogio;
    private int total;
    private int restante;

    @FXML private void initialize() {
        ct = GameState.getContratoAtual();
        if (!GameState.isAtivo() || ct == null) {
            final String destino = GameState.isAtivo() ? "mercado" : "primary";
            Platform.runLater(() -> ir(destino));
            return;
        }

        demonioNome.setText(ct.getDemonio());
        dificuldade.setText("[" + ct.getDificuldade() + "]");

        // Arte do demônio: images/demonios/<nome sem acento>.png (ex.: mamon.png). Sem arte, mostra a inicial.
        inicial.setText(ct.getDemonio().substring(0, 1).toUpperCase());
        Image img = Imagens.carregar("images/demonios/" + Imagens.slug(ct.getDemonio()) + ".png");
        if (img != null) {
            arte.setImage(img);
            arte.setSmooth(false);
            inicial.setVisible(false);
        }

        double ganho = ct.getRecompensa() * (1 + GameState.getBonusLucro() / 100.0);
        String premio = String.format("Pagamento: R$ %.2f", ganho);
        if (ct.getBonusRecompensa() > 0) premio += "  +  " + (int) ct.getBonusRecompensa() + "% de lucro permanente";
        pagamento.setText(premio + String.format("   (aluguel: -R$ %.0f)", GameState.CUSTO_ENTREGA));

        if (ct.isChefe()) {
            fala.setText("Eu sou Lúcifer. Seu mercadinho só continua de pé se você me entregar tudo o que eu pedi. Não existe recusa, mortal.");
        } else {
            fala.setText("Mortal, " + ct.getDescricao().toLowerCase() + ". Traga o que eu pedi, e rápido: minha paciência é curta!");
        }

        total = GameState.getPaciencia(ct.isChefe());
        restante = total;
        paciencia.setProgress(1.0);
        tempo.setText(formatar(restante));

        relogio = new Timeline(new KeyFrame(Duration.seconds(1), e -> tick()));
        relogio.setCycleCount(Timeline.INDEFINITE);
        relogio.play();

        atualizar();
    }

    private void ir(String tela) {
        try { App.setRoot(tela); } catch (Exception e) { e.printStackTrace(); }
    }

    private String formatar(int segundos) {
        return String.format("%d:%02d", segundos / 60, segundos % 60);
    }

    private void tick() {
        restante--;
        paciencia.setProgress(Math.max(0, (double) restante / total));
        tempo.setText(formatar(Math.max(0, restante)));
        if (restante <= total / 4 && !paciencia.getStyleClass().contains("perigo")) {
            paciencia.getStyleClass().add("perigo");
        }
        if (restante <= 0) {
            relogio.stop();
            GameState.mudarDinheiro(-GameState.MULTA_DESISTENCIA);
            GameState.setMensagem(String.format("%s perdeu a paciência e foi embora! Multa de R$ %.0f.", ct.getDemonio(), GameState.MULTA_DESISTENCIA));
            voltarAoMercado();
        }
    }

    /** Monta a lista do que o demônio quer, com o estoque atual e botões de compra. */
    private void atualizar() {
        try {
            Map<Integer, Produto> mapa = Loja.mapa(new ProdutoDAO().listar());
            saldo.setText(String.format("Dinheiro: R$ %.2f", GameState.getDinheiro()));
            itensBox.getChildren().clear();
            boolean tudoPronto = true;

            for (ItemContrato it : ct.getItens()) {
                final Produto p = mapa.get(it.getProdutoId());
                int tem = p == null ? 0 : p.getQuantidade();
                final int falta = Math.max(0, it.getQuantidade() - tem);
                if (falta > 0) tudoPronto = false;

                Label nome = new Label(it.getQuantidade() + "x  " + it.getProdutoNome());
                nome.setMinWidth(300);
                nome.getStyleClass().add("item-nome");
                Label status = new Label(falta == 0
                        ? "Estoque: " + tem + "  (OK)"
                        : "Estoque: " + tem + "  (faltam " + falta + ")");
                status.setMinWidth(150);
                status.getStyleClass().add(falta == 0 ? "item-ok" : "item-falta");

                HBox linha = new HBox(12, nome, status);
                linha.setAlignment(Pos.CENTER_LEFT);
                linha.getStyleClass().add("linha-item");

                if (p != null) {
                    Button mais = new Button(String.format("+1  (R$ %.0f)", p.getPreco()));
                    mais.setOnAction(e -> comprar(p, 1));
                    linha.getChildren().add(mais);
                    if (falta > 1) {
                        Button todos = new Button(String.format("Comprar %d  (R$ %.0f)", falta, falta * p.getPreco()));
                        todos.setOnAction(e -> comprar(p, falta));
                        linha.getChildren().add(todos);
                    }
                }
                itensBox.getChildren().add(linha);
            }
            btnEntregar.setDisable(!tudoPronto);
        } catch (Exception e) {
            mensagem.setText("Erro ao carregar estoque: " + e.getMessage());
        }
    }

    private void comprar(Produto p, int qtd) {
        String erro = Loja.comprar(p, qtd);
        mensagem.setText(erro == null ? "Você comprou " + qtd + "x " + p.getNome() + "." : erro);
        atualizar();
    }

    @FXML private void entregar() {
        try {
            if (!new ContratoDAO().entregar(ct)) {
                mensagem.setText("Ainda faltam produtos no estoque.");
                atualizar();
                return;
            }
            relogio.stop();
            double ganho = ct.getRecompensa() * (1 + GameState.getBonusLucro() / 100.0);
            GameState.mudarDinheiro(ganho - GameState.CUSTO_ENTREGA);
            GameState.somarBonusLucro(ct.getBonusRecompensa());
            GameState.registrarEntrega();
            try {
                new PedidoDAO().registrar(GameState.getPartidaId(), ct.getId());
            } catch (Exception ignorada) {
                System.err.println("Pedido não registrado: " + ignorada.getMessage());
            }

            if (ct.isChefe()) {
                GameState.terminar(true, String.format("Lúcifer assinou o contrato final e reconheceu o seu mercado como o maior do Inferno! Você recebeu R$ %.2f.", ganho));
                ir("fim");
                return;
            }
            GameState.setMensagem(String.format("%s ficou satisfeito! Você recebeu R$ %.2f (aluguel de R$ %.0f já descontado).",
                    ct.getDemonio(), ganho, GameState.CUSTO_ENTREGA));
            voltarAoMercado();
        } catch (Exception e) {
            mensagem.setText("Erro ao entregar: " + e.getMessage());
        }
    }

    @FXML private void desistir() {
        if (relogio != null) relogio.stop();
        GameState.mudarDinheiro(-GameState.MULTA_DESISTENCIA);
        GameState.setMensagem(String.format("Você dispensou %s. Multa de R$ %.0f.", ct.getDemonio(), GameState.MULTA_DESISTENCIA));
        voltarAoMercado();
    }

    private void voltarAoMercado() {
        if (GameState.getDinheiro() < 0) {
            GameState.terminar(false, "Seu dinheiro ficou negativo. O Inferno cobra caro de quem falha.");
            ir("fim");
        } else {
            ir("mercado");
        }
    }
}
