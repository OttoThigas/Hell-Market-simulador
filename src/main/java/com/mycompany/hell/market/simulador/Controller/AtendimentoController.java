package com.mycompany.hell.market.simulador.Controller;

import com.mycompany.hell.market.simulador.App;
import com.mycompany.hell.market.simulador.DAO.ContratoDAO;
import com.mycompany.hell.market.simulador.DAO.PedidoDAO;
import com.mycompany.hell.market.simulador.DAO.ProdutoDAO;
import com.mycompany.hell.market.simulador.Game.Cena;
import com.mycompany.hell.market.simulador.Game.Conquistas;
import com.mycompany.hell.market.simulador.Game.Finais;
import com.mycompany.hell.market.simulador.Game.Narrativa;
import com.mycompany.hell.market.simulador.Game.Personagens;
import com.mycompany.hell.market.simulador.Model.ItemContrato;
import com.mycompany.hell.market.simulador.Model.Produto;
import com.mycompany.hell.market.simulador.Model.contrato;
import com.mycompany.hell.market.simulador.Util.Dialogo;
import com.mycompany.hell.market.simulador.Util.GameState;
import com.mycompany.hell.market.simulador.Util.Icones;
import com.mycompany.hell.market.simulador.Util.Loja;
import com.mycompany.hell.market.simulador.Util.Retratos;
import com.mycompany.hell.market.simulador.Util.Texto;
import java.util.List;
import java.util.Map;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Tela de atendimento: o demônio confere o pedido e você entrega.
 * O relógio e a compra de produtos agora ficam na escolha do contrato (aba Contratos do mercado):
 * aqui só dá para entregar o que já está no estoque.
 */
public class AtendimentoController {
    @FXML private Label demonioNome;
    @FXML private Label dificuldade;
    @FXML private Label saldo;
    @FXML private Label tempo;
    @FXML private Label perfilInfo;
    @FXML private Label fala;
    @FXML private Label pagamento;
    @FXML private Label mensagem;
    @FXML private ProgressBar paciencia;
    @FXML private StackPane retratoBox;
    @FXML private VBox itensBox;
    @FXML private Button btnEntregar;
    @FXML private Button btnDispensar;

    private contrato ct;

    @FXML private void initialize() {
        ct = GameState.getContratoAtual();
        if (!GameState.isAtivo() || ct == null) {
            final String destino = GameState.isAtivo() ? "mercado" : "primary";
            Platform.runLater(() -> ir(destino));
            return;
        }

        Personagens.Perfil pf = Personagens.de(ct.getDemonio());
        demonioNome.setText(ct.getDemonio());
        dificuldade.setText("[" + ct.getDificuldade() + "]");
        perfilInfo.setText(pf.titulo + "  -  " + pf.personalidade);
        retratoBox.getChildren().add(Retratos.criar(ct.getDemonio(), 276, 276));

        double ganho = GameState.calcularPagamento(ct);
        String premio = String.format("Pagamento: R$ %.0f", ganho);
        if (ct.getBonusRecompensa() > 0) premio += "  +  " + (int) ct.getBonusRecompensa() + "% de lucro permanente";
        pagamento.setText(premio + String.format("   (aluguel: -R$ %.0f", GameState.getAluguel())
                + (GameState.getSalarios() > 0 ? String.format(", salários: -R$ %.0f", GameState.getSalarios()) : "") + ")");

        // Falas: primeiro encontro (janela de diálogo) e fala do pedido (balão na tela)
        final String slug = Texto.slug(ct.getDemonio());
        final boolean primeiro = !GameState.jaEncontrou(slug);
        final boolean chefe = ct.isChefe() || ct.isChefeMenor();
        fala.setText(Personagens.fala(ct.getDemonio(), Personagens.Situacao.PEDIDO_ACEITO));

        // sem relógio aqui: o tempo corre na escolha do contrato
        paciencia.setVisible(false);
        paciencia.setManaged(false);
        tempo.setText(GameState.isEntregaRapida() ? "Escolha rápida: +1 de reputação" : "");

        if (ct.isChefe()) {
            btnDispensar.setText("Não há como recusar Lúcifer");
            btnDispensar.setDisable(true);
        } else {
            btnDispensar.setText(String.format("Dispensar demônio (multa R$ %.0f, -10 reputação)", GameState.getMulta()));
        }

        atualizar();

        // Segurança: se por algum motivo faltar produto, volta para o mercado sem punição
        if (!tudoPronto) {
            GameState.setMensagem("Faltam produtos no estoque para este contrato. Compre na Loja antes de aceitar.");
            Platform.runLater(() -> ir("mercado"));
            return;
        }

        // Diálogos de apresentação
        Platform.runLater(() -> {
            if (primeiro) {
                GameState.marcarEncontro(slug);
                Dialogo.cena(ct.getDemonio(), "Primeiro encontro",
                        Personagens.fala(ct.getDemonio(), Personagens.Situacao.PRIMEIRO_ENCONTRO));
            }
            if (chefe) {
                Dialogo.cena(ct.getDemonio(), ct.isChefe() ? "O Contrato Final" : "Chefe intermediário",
                        Narrativa.introChefe(ct.getDemonio(), ct.isChefe()) + "\n\n" + fala.getText());
            }
        });
    }

    private void ir(String tela) {
        try { App.setRoot(tela); } catch (Exception e) { e.printStackTrace(); }
    }

    /** Monta a lista do que o demônio quer, com o estoque atual. Não há mais compra nesta tela. */
    private boolean tudoPronto = true;

    private void atualizar() {
        try {
            Map<Integer, Produto> mapa = Loja.mapa(new ProdutoDAO().listar());
            saldo.setText(String.format("Dinheiro: R$ %.2f", GameState.getDinheiro()));
            itensBox.getChildren().clear();
            tudoPronto = true;

            for (ItemContrato it : ct.getItens()) {
                final Produto p = mapa.get(it.getProdutoId());
                int tem = p == null ? 0 : p.getQuantidade();
                final int falta = Math.max(0, it.getQuantidade() - tem);
                if (falta > 0) tudoPronto = false;

                Label nome = new Label(it.getQuantidade() + "x  " + it.getProdutoNome());
                nome.setMinWidth(280);
                nome.getStyleClass().add("item-nome");
                Label status = new Label(falta == 0
                        ? "Estoque: " + tem + "  (OK)"
                        : "Estoque: " + tem + "  (faltam " + falta + ")");
                status.setMinWidth(150);
                status.getStyleClass().add(falta == 0 ? "item-ok" : "item-falta");

                HBox linha = new HBox(12, Icones.produto(it.getProdutoNome(), it.getCategoria(), 36), nome, status);
                linha.setAlignment(Pos.CENTER_LEFT);
                linha.getStyleClass().add("linha-item");

                itensBox.getChildren().add(linha);
            }
            btnEntregar.setDisable(!tudoPronto);
            mensagem.setText(tudoPronto ? "Tudo no estoque. Pode entregar!"
                    : "Faltam produtos. Aqui não dá mais para comprar: compre na Loja ANTES de aceitar o contrato.");
        } catch (Exception e) {
            mensagem.setText("Erro ao carregar estoque: " + e.getMessage());
        }
    }

    @FXML private void entregar() {
        try {
            if (!new ContratoDAO().entregar(ct)) {
                mensagem.setText("Ainda faltam produtos no estoque.");
                atualizar();
                return;
            }
            boolean rapido = GameState.isEntregaRapida();
            GameState.ResultadoEntrega r = GameState.concluirEntrega(ct, rapido);
            if (ct.getId() > 0) {
                try {
                    new PedidoDAO().registrar(GameState.getPartidaId(), ct.getId());
                } catch (Exception ignorada) {
                    System.err.println("Pedido não registrado: " + ignorada.getMessage());
                }
            }

            if (ct.isChefe()) {
                finalLucifer(r);
                return;
            }

            String falaDemonio = Personagens.fala(ct.getDemonio(), Personagens.Situacao.PEDIDO_ENTREGUE);
            GameState.setFala(ct.getDemonio(), falaDemonio);
            StringBuilder msg = new StringBuilder(String.format("Contrato de %s concluído! Pagamento R$ %.0f", ct.getDemonio(), r.pagamento));
            if (r.extra > 0) msg.append(String.format(" + R$ %.0f de ouro alquímico", r.extra));
            msg.append(String.format(" (aluguel -R$ %.0f", r.aluguel));
            if (r.salarios > 0) msg.append(String.format(", salários -R$ %.0f", r.salarios));
            msg.append(String.format("). Reputação +%d%s.", r.repGanha, rapido ? " (escolha rápida)" : ""));

            List<String> recusados = GameState.getRecusados();
            if (!ct.isEspecial() && recusados != null && !recusados.isEmpty()) {
                String rec = recusados.get(0);
                msg.append("\n").append(rec).append(" (contrato recusado): \"")
                   .append(Personagens.fala(rec, Personagens.Situacao.CONTRATO_RECUSADO)).append("\"");
            }
            GameState.setMensagem(msg.toString());
            GameState.setRecusados(new java.util.ArrayList<String>());

            if (ct.isChefeMenor()) {
                GameState.enfileirarCena(new Cena(ct.getDemonio(), "Prova superada",
                        falaDemonio + "\n\nVocê passou no meu teste, " + GameState.getNome() + ". O Inferno já sabe o seu nome."));
            }
            ir("mercado");
        } catch (Exception e) {
            mensagem.setText("Erro ao entregar: " + e.getMessage());
        }
    }

    /** Cena final com Lúcifer: o final depende das decisões e dos resultados da partida. */
    private void finalLucifer(GameState.ResultadoEntrega r) {
        int escolha = Dialogo.mostrar("Lúcifer", "O Contrato Final", Finais.falaLucifer(), Finais.opcoes());
        Finais.Tipo tipo = Finais.resolver(escolha);
        String texto = Finais.epilogo(tipo, r.pagamento);
        if (escolha == 0 && tipo == Finais.Tipo.SERVO) texto = Finais.motivoNegado() + "\n\n" + texto;
        Conquistas.registrarFinal(tipo);
        Conquistas.verificar();
        GameState.terminar(tipo, texto);
        ir("fim");
    }

    @FXML private void desistir() {
        double multa = GameState.registrarFalha(ct, false);
        GameState.setFala(ct.getDemonio(), Personagens.fala(ct.getDemonio(), Personagens.Situacao.CONTRATO_RECUSADO));
        GameState.setMensagem(String.format("Você dispensou %s. Multa de R$ %.0f e -10 de reputação.", ct.getDemonio(), multa));
        ir("mercado");
    }
}
