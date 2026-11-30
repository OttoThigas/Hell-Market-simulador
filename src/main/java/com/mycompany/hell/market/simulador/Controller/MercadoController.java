package com.mycompany.hell.market.simulador.Controller;

import com.mycompany.hell.market.simulador.App;
import com.mycompany.hell.market.simulador.DAO.ContratoDAO;
import com.mycompany.hell.market.simulador.DAO.ProdutoDAO;
import com.mycompany.hell.market.simulador.DAO.UpgradeDAO;
import com.mycompany.hell.market.simulador.Model.Produto;
import com.mycompany.hell.market.simulador.Model.Upgrade;
import com.mycompany.hell.market.simulador.Model.contrato;
import com.mycompany.hell.market.simulador.Util.GameState;
import com.mycompany.hell.market.simulador.Util.Loja;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

/** Tela principal do jogo: contratos, compra de produtos, estoque e upgrades. */
public class MercadoController {
    @FXML private Label nomeJogador;
    @FXML private Label dinheiro;
    @FXML private Label bonus;
    @FXML private Label nivel;
    @FXML private Label mensagem;
    @FXML private Label infoContratos;
    @FXML private ListView<String> listaContratos;
    @FXML private ListView<String> listaLoja;
    @FXML private ListView<String> listaEstoque;
    @FXML private ListView<String> listaUpgrades;
    @FXML private TextField qtdCompra;

    private List<contrato> visiveis = new ArrayList<>();
    private List<Produto> produtos = new ArrayList<>();
    private List<Upgrade> upgrades = new ArrayList<>();

    @FXML private void initialize() {
        if (!GameState.isAtivo()) {
            Platform.runLater(() -> ir("primary"));
            return;
        }
        mensagem.setText(GameState.consumirMensagem());
        atualizar();
    }

    private void ir(String tela) {
        try { App.setRoot(tela); } catch (Exception e) { e.printStackTrace(); }
    }

    private void atualizar() {
        try {
            produtos = new ProdutoDAO().listar();
            upgrades = new UpgradeDAO().listar();
            List<contrato> todos = new ContratoDAO().listarDisponiveis();
            montarCabecalho();
            montarContratos(todos);
            montarLoja();
            montarEstoque();
            montarUpgrades();
            verificarFalencia();
        } catch (Exception e) {
            mensagem.setText("Erro ao carregar o mercado (rodou o script SQL?): " + e.getMessage());
        }
    }

    // ---------------------------------------------------------------- cabeçalho
    private void montarCabecalho() {
        nomeJogador.setText(GameState.getNome() + "  -  " + GameState.getClasse());
        dinheiro.setText(String.format("Dinheiro: R$ %.2f", GameState.getDinheiro()));
        bonus.setText(String.format("Lucro extra: +%.0f%%", GameState.getBonusLucro()));
    }

    // ---------------------------------------------------------------- contratos
    private void montarContratos(List<contrato> todos) {
        List<contrato> normais = new ArrayList<>();
        List<contrato> chefes = new ArrayList<>();
        for (contrato c : todos) {
            if (c.isChefe()) chefes.add(c); else normais.add(c);
        }
        boolean nivelAtingido = GameState.getUpgradesComprados() >= GameState.UPGRADES_PARA_CHEFE
                && GameState.getEntregas() >= GameState.CONTRATOS_PARA_CHEFE;
        boolean forcado = !chefes.isEmpty() && (normais.isEmpty() || nivelAtingido);

        if (forcado) {
            visiveis = chefes;
            nivel.setText("LÚCIFER EXIGE O CONTRATO FINAL! Prepare o estoque e aceite o contrato.");
            nivel.getStyleClass().remove("aviso");
            if (!nivel.getStyleClass().contains("alerta")) nivel.getStyleClass().add("alerta");
            infoContratos.setText("Não há como recusar: só o contrato de Lúcifer está disponível.");
        } else {
            int menor = Integer.MAX_VALUE;
            for (contrato c : normais) menor = Math.min(menor, c.getGrupo());
            visiveis = new ArrayList<>();
            for (contrato c : normais) if (c.getGrupo() == menor) visiveis.add(c);
            nivel.getStyleClass().remove("alerta");
            if (!nivel.getStyleClass().contains("aviso")) nivel.getStyleClass().add("aviso");
            nivel.setText(String.format("Lúcifer vem cobrar quando você tiver %d/%d upgrades e %d/%d contratos feitos.",
                    Math.min(GameState.getUpgradesComprados(), GameState.UPGRADES_PARA_CHEFE), GameState.UPGRADES_PARA_CHEFE,
                    Math.min(GameState.getEntregas(), GameState.CONTRATOS_PARA_CHEFE), GameState.CONTRATOS_PARA_CHEFE));
            String aviso = "Escolha UM contrato. Eles pedem o mesmo, mas a recompensa muda. Os outros do nível somem.";
            if (!chefes.isEmpty()) aviso += "\nLúcifer vai pedir: " + chefes.get(0).resumoItens() + ". Guarde dinheiro para isso!";
            infoContratos.setText(aviso);
        }

        Map<Integer, Produto> mapa = Loja.mapa(produtos);
        int idx = listaContratos.getSelectionModel().getSelectedIndex();
        listaContratos.getItems().clear();
        for (contrato c : visiveis) {
            String premio = String.format("R$ %.0f", c.getRecompensa());
            if (c.getBonusRecompensa() > 0) premio += " + " + (int) c.getBonusRecompensa() + "% de lucro permanente";
            double falta = Loja.custoFalta(c, mapa);
            String situacao = falta <= 0 ? "PRONTO PARA ENTREGAR" : String.format("faltam R$ %.0f em produtos", falta);
            listaContratos.getItems().add((c.isChefe() ? "[CHEFE] " : "") + c.getDemonio()
                    + "  -  pede: " + c.resumoItens() + "  |  paga: " + premio
                    + "  |  " + c.getDificuldade() + "  |  " + situacao);
        }
        if (idx >= 0 && idx < visiveis.size()) listaContratos.getSelectionModel().select(idx);
    }

    @FXML private void aceitarContrato() {
        int i = listaContratos.getSelectionModel().getSelectedIndex();
        if (i < 0) { mensagem.setText("Escolha um contrato na lista."); return; }
        GameState.setContratoAtual(visiveis.get(i));
        ir("atendimento");
    }

    // ---------------------------------------------------------------- loja
    private void montarLoja() {
        int idx = listaLoja.getSelectionModel().getSelectedIndex();
        listaLoja.getItems().clear();
        for (Produto p : produtos) {
            listaLoja.getItems().add(String.format("%s  |  %s  |  R$ %.0f cada  |  no estoque: %d/%d",
                    p.getNome(), p.getCategoria(), p.getPreco(), p.getQuantidade(), GameState.getCapacidade()));
        }
        if (idx >= 0 && idx < produtos.size()) listaLoja.getSelectionModel().select(idx);
    }

    @FXML private void comprarProduto() {
        int i = listaLoja.getSelectionModel().getSelectedIndex();
        if (i < 0) { mensagem.setText("Selecione um produto para comprar."); return; }
        int q;
        try { q = Integer.parseInt(qtdCompra.getText().trim()); } catch (Exception e) { q = 1; }
        if (q <= 0) q = 1;
        Produto p = produtos.get(i);
        String erro = Loja.comprar(p, q);
        mensagem.setText(erro == null ? String.format("Você comprou %dx %s.", q, p.getNome()) : erro);
        atualizar();
    }

    // ---------------------------------------------------------------- estoque
    private void montarEstoque() {
        listaEstoque.getItems().clear();
        for (Produto p : produtos) {
            listaEstoque.getItems().add(String.format("%s  -  %d / %d", p.getNome(), p.getQuantidade(), GameState.getCapacidade()));
        }
    }

    // ---------------------------------------------------------------- upgrades
    private void montarUpgrades() {
        int idx = listaUpgrades.getSelectionModel().getSelectedIndex();
        listaUpgrades.getItems().clear();
        for (Upgrade u : upgrades) {
            listaUpgrades.getItems().add((u.isComprado() ? "[COMPRADO]  " : "")
                    + u.getNome() + "  |  " + u.efeito() + "  |  " + u.getDescricao()
                    + String.format("  |  R$ %.0f", u.getCusto()));
        }
        if (idx >= 0 && idx < upgrades.size()) listaUpgrades.getSelectionModel().select(idx);
    }

    @FXML private void comprarUpgrade() {
        int i = listaUpgrades.getSelectionModel().getSelectedIndex();
        if (i < 0) { mensagem.setText("Selecione um upgrade."); return; }
        Upgrade u = upgrades.get(i);
        if (u.isComprado()) { mensagem.setText("Você já comprou esse upgrade."); return; }
        if (GameState.getDinheiro() < u.getCusto()) { mensagem.setText("Dinheiro insuficiente para esse upgrade."); return; }
        try {
            new UpgradeDAO().marcarComprado(u.getId());
            GameState.mudarDinheiro(-u.getCusto());
            GameState.aplicarUpgrade(u.getTipo(), u.getValor());
            mensagem.setText("Upgrade comprado: " + u.getNome() + "!");
        } catch (Exception e) {
            mensagem.setText("Erro ao comprar upgrade: " + e.getMessage());
        }
        atualizar();
    }

    // ---------------------------------------------------------------- falência
    /** Se nenhum contrato disponível pode ser atendido com o dinheiro que sobrou, você faliu. */
    private void verificarFalencia() {
        if (visiveis.isEmpty()) return;
        Map<Integer, Produto> mapa = Loja.mapa(produtos);
        for (contrato c : visiveis) {
            if (Loja.custoFalta(c, mapa) <= GameState.getDinheiro()) return;
        }
        Platform.runLater(() -> {
            GameState.terminar(false, "Você não tem dinheiro para repor o estoque e nenhum contrato pode ser atendido. O Inferno tomou o seu mercado.");
            ir("fim");
        });
    }

    @FXML private void menu() { ir("primary"); }
}
