package com.mycompany.hell.market.simulador.Controller;

import com.mycompany.hell.market.simulador.App;
import com.mycompany.hell.market.simulador.DAO.ContratoDAO;
import com.mycompany.hell.market.simulador.DAO.ProdutoDAO;
import com.mycompany.hell.market.simulador.DAO.UpgradeDAO;
import com.mycompany.hell.market.simulador.Game.Conquistas;
import com.mycompany.hell.market.simulador.Game.EventoJogo;
import com.mycompany.hell.market.simulador.Game.Eventos;
import com.mycompany.hell.market.simulador.Game.Finais;
import com.mycompany.hell.market.simulador.Game.Fornecedores;
import com.mycompany.hell.market.simulador.Game.Funcionarios;
import com.mycompany.hell.market.simulador.Game.Habilidades;
import com.mycompany.hell.market.simulador.Game.Missoes;
import com.mycompany.hell.market.simulador.Game.Narrativa;
import com.mycompany.hell.market.simulador.Game.Personagens;
import com.mycompany.hell.market.simulador.Model.ItemContrato;
import com.mycompany.hell.market.simulador.Model.Produto;
import com.mycompany.hell.market.simulador.Model.Upgrade;
import com.mycompany.hell.market.simulador.Model.contrato;
import com.mycompany.hell.market.simulador.Util.Dialogo;
import com.mycompany.hell.market.simulador.Util.GameState;
import com.mycompany.hell.market.simulador.Util.Icones;
import com.mycompany.hell.market.simulador.Util.Loja;
import com.mycompany.hell.market.simulador.Util.Retratos;
import com.mycompany.hell.market.simulador.Util.Ui;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/** Tela principal do jogo: contratos, loja, estoque, upgrades, habilidades, equipe, missões e prestígio. */
public class MercadoController {
    @FXML private VBox cabecalho;
    @FXML private TabPane abas;

    private VBox boxContratos, boxLoja, boxEstoque, boxUpgrades, boxHabilidades, boxEquipe, boxMissoes, boxPrestigio;

    private List<contrato> visiveis = new ArrayList<>();
    private List<Produto> produtos = new ArrayList<>();
    private List<Upgrade> upgrades = new ArrayList<>();

    // recados que ficam no cabeçalho
    private String msgFixa = "";
    private String[] falaFixa = null;
    private final List<String> avisosFixos = new ArrayList<>();
    private String msgAcao = "";

    // relógio da escolha de contrato: corre enquanto o jogador compara os pedidos e compra os produtos
    private Timeline relogio;
    private boolean tempoAtivo = false;
    private Label lblTempo;
    private ProgressBar barTempo;

    private static final String[] CATEGORIAS = {"Armamentos", "Ritual", "Pacto", "Lendário"};

    @FXML private void initialize() {
        if (!GameState.isAtivo()) {
            Platform.runLater(() -> ir("primary"));
            return;
        }
        msgFixa = GameState.consumirMensagem();
        falaFixa = GameState.consumirFala();
        avisosFixos.addAll(GameState.consumirAvisos());

        boxContratos = novaAba("Contratos");
        boxLoja = novaAba("Loja");
        boxEstoque = novaAba("Estoque");
        boxUpgrades = novaAba("Upgrades");
        boxHabilidades = novaAba("Habilidades");
        boxEquipe = novaAba("Equipe e Expansão");
        boxMissoes = novaAba("Missões");
        boxPrestigio = novaAba("Prestígio");

        atualizar();
        // diálogos, eventos e falência só depois que a tela já está visível
        Platform.runLater(this::processarPendentes);
    }

    private VBox novaAba(String titulo) {
        VBox v = new VBox(10);
        v.setPadding(new Insets(12));
        ScrollPane sp = new ScrollPane(v);
        sp.setFitToWidth(true);
        sp.getStyleClass().add("scroll-escuro");
        Tab t = new Tab(titulo, sp);
        t.setClosable(false);
        abas.getTabs().add(t);
        return v;
    }

    private void ir(String tela) {
        pararRelogio();
        try { App.setRoot(tela); } catch (Exception e) { e.printStackTrace(); }
    }

    // ---------------------------------------------------------------- fluxo principal
    /** Cenas da história, evento do momento e verificação de falência. */
    private void processarPendentes() {
        if (!GameState.isAtivo()) return;
        Dialogo.cenas(GameState.consumirCenas());

        EventoJogo ev = Eventos.proximo();
        if (ev != null) Dialogo.evento(ev);

        atualizar();
        if (!resolverFalencia()) return;
        Conquistas.verificar();
        avisosFixos.addAll(GameState.consumirAvisos());
        Dialogo.cenas(GameState.consumirCenas());
        atualizar();
        iniciarRelogio(); // o tempo só começa a correr depois dos diálogos
    }

    // ---------------------------------------------------------------- relógio de escolha
    private void iniciarRelogio() {
        pararRelogio();
        if (!GameState.isAtivo() || !tempoAtivo) return;
        relogio = new Timeline(new KeyFrame(Duration.seconds(1), e -> tick()));
        relogio.setCycleCount(Timeline.INDEFINITE);
        relogio.play();
    }

    private void pararRelogio() {
        if (relogio != null) { relogio.stop(); relogio = null; }
    }

    private void tick() {
        if (!GameState.isAtivo() || !tempoAtivo) return;
        int restante = GameState.tickSelecao();
        atualizarRelogioUi();
        if (restante <= 0) esgotouTempo();
    }

    private void atualizarRelogioUi() {
        if (lblTempo == null || barTempo == null) return;
        int r = GameState.getSelecaoRestante(), t = Math.max(1, GameState.getSelecaoTotal());
        lblTempo.setText(String.format("TEMPO PARA ESCOLHER: %d:%02d", r / 60, r % 60));
        barTempo.setProgress(r / (double) t);
        lblTempo.getStyleClass().remove("alerta");
        if (r <= Math.max(10, t / 4)) lblTempo.getStyleClass().add("alerta");
    }

    /** Acabou o tempo sem aceitar nenhum contrato: multa, reputação e a oferta recomeça. */
    private void esgotouTempo() {
        pararRelogio();
        String demonio = visiveis.isEmpty() ? null : visiveis.get(0).getDemonio();
        double multa = GameState.registrarFalhaSelecao();
        GameState.setMensagem(String.format(
                "O tempo acabou! Você demorou demais e os demônios foram embora. Multa de R$ %.0f e -6 de reputação. Eles voltaram, e o relógio recomeçou.", multa));
        if (demonio != null) {
            String f = Personagens.fala(demonio, Personagens.Situacao.PEDIDO_ATRASADO);
            if (f != null) GameState.setFala(demonio, f);
        }
        ir("mercado");
    }

    private void atualizar() {
        try {
            produtos = new ProdutoDAO().listar();
            upgrades = new UpgradeDAO().listar();
            List<contrato> todos = new ContratoDAO().listarDisponiveis();
            montarContratos(todos);
            montarCabecalho();
            montarLoja();
            montarEstoque();
            montarUpgrades();
            montarHabilidades();
            montarEquipe();
            montarMissoes();
            montarPrestigio();
        } catch (Exception e) {
            msgAcao = "Erro ao carregar o mercado (rodou o script SQL?): " + e.getMessage();
            e.printStackTrace();
        }
    }

    private void acao(String texto) {
        msgAcao = texto;
        atualizar();
    }

    // ---------------------------------------------------------------- cabeçalho
    private void montarCabecalho() {
        cabecalho.getChildren().clear();

        Label nome = Ui.label(GameState.getNome() + "  -  " + GameState.getClasse(), "titulo-menor");
        Label etapa = Ui.label("ETAPA " + GameState.getEtapa() + "/5:  " + GameState.getNomeEtapa(), "badge", "badge-etapa");
        Button menu = Ui.botao("Sair para o menu", () -> ir("primary"));
        cabecalho.getChildren().add(Ui.caixaH(16, nome, etapa, Ui.espaco(), menu));

        // indicadores
        HBox stats = Ui.caixaH(18,
                Ui.label(String.format("Dinheiro: R$ %.0f", GameState.getDinheiro()), "saldo"),
                Ui.label(String.format("Lucro extra: +%.0f%%", GameState.getBonusLucro()), "saldo"),
                Ui.label(String.format("Aluguel por contrato: R$ %.0f", GameState.getAluguel() + GameState.getSalarios()), "aviso"),
                Ui.label("Prateleiras: " + GameState.getCapacidade() + " por produto", "aviso"),
                Ui.label("Pontos de habilidade: " + GameState.getPontosHabilidade(), "saldo"));
        cabecalho.getChildren().add(stats);

        // relógio da escolha de contrato
        lblTempo = null;
        barTempo = null;
        if (tempoAtivo) {
            lblTempo = Ui.label("", "saldo");
            barTempo = Ui.barra(1.0, "barra-divida");
            barTempo.setPrefWidth(320);
            cabecalho.getChildren().add(Ui.caixaH(12, lblTempo, barTempo));
            atualizarRelogioUi();
        }

        // reputação e dívida
        ProgressBar rep = Ui.barra(GameState.getReputacao() / (double) GameState.REP_MAX, "barra-rep");
        rep.setPrefWidth(200);
        ProgressBar div = Ui.barra(GameState.getDividaPaga() / Math.max(1.0, GameState.getDividaPaga() + GameState.getDivida()), "barra-divida");
        div.setPrefWidth(200);
        HBox barras = Ui.caixaH(10,
                Ui.label("Reputação: " + GameState.getReputacao() + " (" + GameState.getNivelReputacao() + ")", "saldo"), rep,
                Ui.label(String.format("Dívida com Belzebu: R$ %.0f", GameState.getDivida()), "mensagem"), div);
        barras.setSpacing(12);
        cabecalho.getChildren().add(barras);

        // efeitos temporários
        List<String> mods = GameState.getModificadores();
        if (!mods.isEmpty()) {
            FlowPane fp = new FlowPane(8, 6);
            for (String m : mods) fp.getChildren().add(Ui.label(m, "badge"));
            cabecalho.getChildren().add(fp);
        }

        // fala de demônio + recados
        if (falaFixa != null) {
            HBox f = Ui.caixaH(12, Retratos.criar(falaFixa[0], 64, 64), Ui.texto(falaFixa[0] + ": \"" + falaFixa[1] + "\"", "fala"));
            HBox.setHgrow(f.getChildren().get(1), Priority.ALWAYS);
            cabecalho.getChildren().add(f);
        }
        if (msgFixa != null && !msgFixa.isEmpty()) cabecalho.getChildren().add(Ui.texto(msgFixa, "mensagem"));
        for (String a : avisosFixos) cabecalho.getChildren().add(Ui.texto(a, "aviso-ouro"));
        if (!msgAcao.isEmpty()) cabecalho.getChildren().add(Ui.texto(msgAcao, "mensagem"));
    }

    // ---------------------------------------------------------------- contratos
    private void montarContratos(List<contrato> todos) {
        List<contrato> normais = new ArrayList<>();
        List<contrato> chefes = new ArrayList<>();
        for (contrato c : todos) {
            if (c.isChefe()) chefes.add(c); else normais.add(c);
        }
        boolean forcado = !chefes.isEmpty() && normais.isEmpty();
        boolean menorChefe = false;
        String info;
        if (forcado) {
            visiveis = chefes;
            GameState.atualizarEtapa(5);
            info = "LÚCIFER EXIGE O CONTRATO FINAL! Prepare estoque e dinheiro. Não há como recusar. "
                    + "Dívida, reputação e alianças decidem o seu final.";
        } else {
            int menor = Integer.MAX_VALUE;
            for (contrato c : normais) menor = Math.min(menor, c.getGrupo());
            visiveis = new ArrayList<>();
            for (contrato c : normais) if (c.getGrupo() == menor) visiveis.add(c);
            if (!normais.isEmpty()) GameState.atualizarEtapa(GameState.etapaDoGrupo(menor));
            boolean chefeMenor = visiveis.size() == 1 && visiveis.get(0).isChefeMenor();
            menorChefe = chefeMenor;
            info = chefeMenor
                    ? "CHEFE INTERMEDIÁRIO: este contrato fecha a etapa. Pedido grande, prazo mais curto e muita reputação em jogo."
                    : "Escolha UM contrato. Eles pedem o mesmo, mas a recompensa muda. Os outros do nível somem.";
            info += "\nCORRA: veja o que cada um quer, compre na Loja o que faltar e aceite antes do relógio zerar. "
                    + "Só dá para aceitar com TODOS os produtos já no estoque. Se o tempo acabar, os demônios vão embora: multa e -6 de reputação.";
            if (!chefes.isEmpty()) info += "\nLúcifer vai pedir: " + chefes.get(0).resumoItens() + ". Guarde dinheiro para isso!";
        }

        // liga o relógio desta oferta (voltar para a tela não reinicia a contagem)
        tempoAtivo = !visiveis.isEmpty();
        if (tempoAtivo) {
            StringBuilder chave = new StringBuilder("e" + GameState.getEtapa());
            for (contrato c : visiveis) chave.append('-').append(c.getId());
            GameState.sincronizarSelecao(chave.toString(), GameState.getTempoSelecao(forcado, menorChefe));
            if (forcado) info += "\nVocê tem pouco tempo para juntar tudo: compre agora!";
        }

        boxContratos.getChildren().clear();
        boxContratos.getChildren().add(Ui.texto(info, forcado ? "alerta" : "aviso"));

        Map<Integer, Produto> mapa = Loja.mapa(produtos);
        for (contrato c : visiveis) boxContratos.getChildren().add(cartaoContrato(c, mapa));

        if (!GameState.getEspeciais().isEmpty()) {
            boxContratos.getChildren().add(Ui.label("Contratos especiais (ofertas por tempo limitado)", "subtitulo"));
            for (contrato c : GameState.getEspeciais()) boxContratos.getChildren().add(cartaoContrato(c, mapa));
        }
    }

    private HBox cartaoContrato(final contrato c, Map<Integer, Produto> mapa) {
        boolean destaque = c.isChefe() || c.isChefeMenor();
        HBox card = new HBox(14);
        card.getStyleClass().add("cartao");
        if (destaque) card.getStyleClass().add("cartao-chefe");
        if (c.isEspecial()) card.getStyleClass().add("cartao-especial");
        card.setPadding(new Insets(10, 14, 10, 14));
        card.setAlignment(Pos.CENTER_LEFT);

        String prefixo = c.isChefe() ? "[CHEFE FINAL] " : (c.isChefeMenor() ? "[CHEFE] " : (c.isEspecial() ? "[ESPECIAL] " : ""));
        VBox info = new VBox(5);
        info.getChildren().add(Ui.caixaH(10, Ui.label(prefixo + c.getDemonio(), "titulo-menor"),
                Ui.label("[" + c.getDificuldade() + "]", "aviso")));
        info.getChildren().add(Ui.texto(c.getDescricao() + "  -  " + Personagens.de(c.getDemonio()).personalidade, "subtitulo-claro"));

        FlowPane itens = new FlowPane(14, 6);
        for (ItemContrato it : c.getItens()) {
            itens.getChildren().add(Ui.caixaH(6, Icones.produto(it.getProdutoNome(), it.getCategoria(), 34),
                    Ui.label(it.getQuantidade() + "x " + it.getProdutoNome(), "item-nome")));
        }
        info.getChildren().add(itens);

        String premio = String.format("Paga R$ %.0f", GameState.calcularPagamento(c));
        if (c.getBonusRecompensa() > 0) premio += "  +  " + (int) c.getBonusRecompensa() + "% de lucro permanente";
        if (c.isEspecial()) premio += "   |   válido por mais " + GameState.validadeEspecial(c) + " contratos";
        info.getChildren().add(Ui.label(premio, "saldo"));

        double falta = Loja.custoFalta(c, mapa);
        boolean pronto = temTudo(c, mapa);
        info.getChildren().add(Ui.label(pronto ? "PRONTO PARA ENTREGAR" : String.format("faltam R$ %.0f em produtos", falta),
                pronto ? "item-ok" : "item-falta"));
        HBox.setHgrow(info, Priority.ALWAYS);

        Button aceitar = Ui.botao(!pronto ? "Faltam produtos" : (c.isChefe() ? "Enfrentar Lúcifer" : "Aceitar contrato"), () -> aceitar(c));
        aceitar.setDisable(!pronto); // não dá mais para comprar na hora do atendimento
        card.getChildren().addAll(Retratos.criar(c.getDemonio(), 104, 104), info, aceitar);
        return card;
    }

    /** Todos os produtos do contrato já estão no estoque? */
    private boolean temTudo(contrato c, Map<Integer, Produto> mapa) {
        for (ItemContrato it : c.getItens()) {
            Produto p = mapa.get(it.getProdutoId());
            if (p == null || p.getQuantidade() < it.getQuantidade()) return false;
        }
        return true;
    }

    private void aceitar(contrato c) {
        pararRelogio();
        GameState.marcarAceite();
        GameState.setContratoAtual(c);
        List<String> recusados = new ArrayList<>();
        if (!c.isEspecial()) {
            for (contrato o : visiveis) if (o.getId() != c.getId()) recusados.add(o.getDemonio());
        }
        GameState.setRecusados(recusados);
        ir("atendimento");
    }

    // ---------------------------------------------------------------- loja
    private void montarLoja() {
        boxLoja.getChildren().clear();
        boxLoja.getChildren().add(Ui.texto("A compra é automática no fornecedor liberado mais barato. Fornecedores e produtos novos se abrem com reputação ou etapa. O relógio de escolha NÃO para enquanto você compra: só dá para aceitar um contrato com todos os produtos já no estoque.", "aviso"));

        VBox forn = Ui.cartao();
        forn.getChildren().add(Ui.label("Fornecedores", "subtitulo"));
        for (Fornecedores.Fornecedor f : Fornecedores.todos()) {
            String estado = f.disponivel() ? "LIBERADO" : "bloqueado (" + f.requisito() + ")";
            forn.getChildren().add(Ui.texto(f.nome + "  -  " + f.descricao + "  [" + estado + "]", f.disponivel() ? "item-ok" : "item-falta"));
        }
        boxLoja.getChildren().add(forn);

        int cap = GameState.getCapacidade();
        for (String cat : CATEGORIAS) {
            FlowPane fp = new FlowPane(12, 12);
            boolean algum = false;
            for (final Produto p : produtos) {
                if (!p.getCategoria().equals(cat)) continue;
                algum = true;
                fp.getChildren().add(cartaoProduto(p, cap));
            }
            if (!algum) continue;
            boxLoja.getChildren().add(Ui.label(cat, "subtitulo"));
            boxLoja.getChildren().add(fp);
        }
    }

    private VBox cartaoProduto(final Produto p, int cap) {
        VBox card = Ui.cartao();
        card.setPrefWidth(250);
        card.setMinWidth(250);
        double unit = Loja.preco(p);

        VBox titulo = new VBox(2, Ui.label(p.getNome(), "item-nome"), Ui.label(p.getCategoria(), "aviso"));
        titulo.setMaxWidth(170);
        ((Label) titulo.getChildren().get(0)).setWrapText(true);
        card.getChildren().add(Ui.caixaH(10, Icones.produto(p.getNome(), p.getCategoria(), 56), titulo));

        if (unit < 0) {
            card.getChildren().add(Ui.texto("Bloqueado: nenhum fornecedor liberado vende este produto ainda.", "item-falta"));
        } else {
            Fornecedores.Fornecedor f = Fornecedores.melhorPara(p.getCategoria());
            card.getChildren().add(Ui.label(String.format("R$ %.0f por unidade", unit), "saldo"));
            card.getChildren().add(Ui.label(f == null ? "" : f.nome, "aviso"));
        }
        ProgressBar b = Ui.barra(p.getQuantidade() / (double) cap, "barra-estoque");
        b.setPrefWidth(220);
        card.getChildren().add(b);
        card.getChildren().add(Ui.label("No estoque: " + p.getQuantidade() + "/" + cap, "subtitulo-claro"));

        Button b1 = Ui.botao("+1", () -> comprarProduto(p, 1));
        Button b5 = Ui.botao("+5", () -> comprarProduto(p, 5));
        b1.setDisable(unit < 0);
        b5.setDisable(unit < 0);
        card.getChildren().add(Ui.caixaH(8, b1, b5));
        return card;
    }

    private void comprarProduto(Produto p, int q) {
        String erro = Loja.comprar(p, q);
        acao(erro == null ? String.format("Você comprou %dx %s.", q, p.getNome()) : erro);
    }

    // ---------------------------------------------------------------- estoque
    private void montarEstoque() {
        boxEstoque.getChildren().clear();
        int cap = GameState.getCapacidade();
        int total = 0;
        double valor = 0;
        for (Produto p : produtos) { total += p.getQuantidade(); valor += p.getQuantidade() * p.getPreco(); }
        boxEstoque.getChildren().add(Ui.label(String.format("Total: %d unidades  (valor base aproximado R$ %.0f).  Capacidade: %d por produto.", total, valor, cap), "saldo"));
        for (Produto p : produtos) {
            if (p.getCategoria().equals("Lendário") && p.getQuantidade() == 0 && Loja.preco(p) < 0) continue;
            ProgressBar b = Ui.barra(p.getQuantidade() / (double) cap, "barra-estoque");
            b.setPrefWidth(240);
            Label nome = Ui.label(p.getNome(), "item-nome");
            nome.setMinWidth(260);
            HBox linha = Ui.caixaH(12, Icones.produto(p.getNome(), p.getCategoria(), 34), nome, b,
                    Ui.label(p.getQuantidade() + " / " + cap, p.getQuantidade() == 0 ? "item-falta" : "item-ok"));
            linha.getStyleClass().add("linha-item");
            boxEstoque.getChildren().add(linha);
        }
    }

    // ---------------------------------------------------------------- upgrades
    private void montarUpgrades() {
        boxUpgrades.getChildren().clear();
        boxUpgrades.getChildren().add(Ui.texto("Melhorias permanentes do mercado. Você não consegue comprar tudo: escolha o que combina com o seu estilo.", "aviso"));
        for (final Upgrade u : upgrades) {
            if (u.getValor() <= 0) continue;
            VBox card = Ui.cartao();
            Label nome = Ui.label(u.getNome() + "   (" + u.efeito() + ")", "titulo-menor");
            Label desc = Ui.texto(u.getDescricao(), "subtitulo-claro");
            HBox linha;
            if (u.isComprado()) {
                linha = Ui.caixaH(12, Ui.label("COMPRADO", "item-ok"));
            } else {
                Button comprar = Ui.botao(String.format("Comprar (R$ %.0f)", u.getCusto()), () -> comprarUpgrade(u));
                comprar.setDisable(GameState.getDinheiro() < u.getCusto());
                linha = Ui.caixaH(12, comprar);
            }
            card.getChildren().addAll(nome, desc, linha);
            boxUpgrades.getChildren().add(card);
        }
    }

    private void comprarUpgrade(Upgrade u) {
        if (u.isComprado()) { acao("Você já comprou esse upgrade."); return; }
        if (GameState.getDinheiro() < u.getCusto()) { acao("Dinheiro insuficiente para esse upgrade."); return; }
        try {
            new UpgradeDAO().marcarComprado(u.getId());
            GameState.mudarDinheiro(-u.getCusto());
            GameState.aplicarUpgrade(u.getTipo(), u.getValor());
            acao("Upgrade comprado: " + u.getNome() + "!");
        } catch (Exception e) {
            acao("Erro ao comprar upgrade: " + e.getMessage());
        }
    }

    // ---------------------------------------------------------------- habilidades
    private void montarHabilidades() {
        boxHabilidades.getChildren().clear();
        String id = GameState.getClasseId();
        VBox topo = Ui.cartao("cartao-classe");
        topo.getChildren().add(Ui.label(Habilidades.nomeClasse(id), "titulo-menor"));
        topo.getChildren().add(Ui.texto(Habilidades.estilo(id), "subtitulo-claro"));
        topo.getChildren().add(Ui.texto("Passiva: " + Habilidades.passiva(id), "saldo"));
        topo.getChildren().add(Ui.label("Pontos de habilidade disponíveis: " + GameState.getPontosHabilidade()
                + "   (ganhe pontos ao avançar de etapa e em missões)", "aviso"));
        boxHabilidades.getChildren().add(topo);

        for (final Habilidades.Hab h : Habilidades.da(id)) {
            VBox card = Ui.cartao();
            card.getChildren().add(Ui.label(h.nome + "   (custo: " + h.custo + (h.custo == 1 ? " ponto" : " pontos") + ")", "titulo-menor"));
            card.getChildren().add(Ui.texto(h.descricao, "subtitulo-claro"));
            if (GameState.tem(h.id)) {
                card.getChildren().add(Ui.label("APRENDIDA", "item-ok"));
            } else {
                Button b = Ui.botao("Aprender", () -> aprender(h));
                boolean etapaOk = GameState.getEtapa() >= h.etapaMin;
                b.setDisable(!etapaOk || GameState.getPontosHabilidade() < h.custo);
                card.getChildren().add(Ui.caixaH(12, b, Ui.label(etapaOk ? "" : "Requer etapa " + h.etapaMin, "item-falta")));
            }
            boxHabilidades.getChildren().add(card);
        }
    }

    private void aprender(Habilidades.Hab h) {
        acao(GameState.aprenderHabilidade(h.id) ? "Habilidade aprendida: " + h.nome + "!" : "Não foi possível aprender essa habilidade agora.");
    }

    // ---------------------------------------------------------------- equipe e expansão
    private void montarEquipe() {
        boxEquipe.getChildren().clear();
        boxEquipe.getChildren().add(Ui.texto(String.format("Funcionários ajudam, mas cobram salário a cada contrato entregue. Equipe: %d/%d  -  salários atuais: R$ %.0f por contrato.",
                GameState.getFuncionarios().size(), Funcionarios.MAXIMO, GameState.getSalarios()), "aviso"));
        for (final Funcionarios.Func f : Funcionarios.todos()) {
            VBox card = Ui.cartao();
            card.getChildren().add(Ui.label(f.nome, "titulo-menor"));
            card.getChildren().add(Ui.texto(f.descricao, "subtitulo-claro"));
            card.getChildren().add(Ui.label(String.format("Contratação: R$ %.0f   |   salário: R$ %.0f por contrato   |   a partir da etapa %d", f.custo, f.salario, f.etapaMin), "saldo"));
            if (GameState.getFuncionarios().contains(f.id)) {
                card.getChildren().add(Ui.caixaH(12, Ui.label("CONTRATADO", "item-ok"), Ui.botao("Demitir", () -> {
                    GameState.demitir(f.id);
                    acao(f.nome + " foi demitido.");
                })));
            } else {
                Button b = Ui.botao("Contratar", () -> {
                    String erro = GameState.contratar(f.id);
                    acao(erro == null ? f.nome + " agora trabalha para você!" : erro);
                });
                b.setDisable(GameState.getEtapa() < f.etapaMin);
                card.getChildren().add(b);
            }
            boxEquipe.getChildren().add(card);
        }

        VBox exp = Ui.cartao("cartao-classe");
        exp.getChildren().add(Ui.label("Expansão do mercado   (nível " + GameState.getExpansao() + "/" + GameState.EXP_MAX + ")", "titulo-menor"));
        exp.getChildren().add(Ui.texto("Cada nível: +4 de capacidade e +5% de pagamento, mas o aluguel sobe R$ 10 por contrato.", "subtitulo-claro"));
        if (GameState.getExpansao() >= GameState.EXP_MAX) {
            exp.getChildren().add(Ui.label("TAMANHO MÁXIMO", "item-ok"));
        } else {
            Button b = Ui.botao(String.format("Expandir (R$ %.0f)", GameState.getCustoExpansao()), () -> {
                String erro = GameState.expandir();
                acao(erro == null ? "Seu mercado cresceu!" : erro);
            });
            b.setDisable(GameState.getEtapa() < GameState.getEtapaExpansao());
            exp.getChildren().add(Ui.caixaH(12, b, Ui.label("Disponível a partir da etapa " + GameState.getEtapaExpansao(), "aviso")));
        }
        boxEquipe.getChildren().add(exp);
    }

    // ---------------------------------------------------------------- missões
    private void montarMissoes() {
        boxMissoes.getChildren().clear();
        boxMissoes.getChildren().add(Ui.texto("Missões secundárias dão dinheiro, reputação e pontos de habilidade. Novas missões aparecem a cada etapa.", "aviso"));
        for (final Missoes.Missao m : Missoes.visiveis()) {
            VBox card = Ui.cartao();
            card.getChildren().add(Ui.label(m.nome, "titulo-menor"));
            card.getChildren().add(Ui.label(m.descricao, "subtitulo-claro"));
            ProgressBar b = Ui.barra(m.progresso() / (double) m.meta, "barra-rep");
            b.setPrefWidth(300);
            card.getChildren().add(Ui.caixaH(10, b, Ui.label(m.progresso() + " / " + m.meta, "saldo")));
            card.getChildren().add(Ui.label("Prêmio: " + m.premio(), "aviso"));
            if (m.resgatada()) {
                card.getChildren().add(Ui.label("RESGATADA", "item-ok"));
            } else {
                Button r = Ui.botao("Resgatar prêmio", () -> {
                    acao(GameState.resgatarMissao(m) ? "Missão concluída: " + m.nome + "! Prêmio recebido." : "A missão ainda não foi cumprida.");
                });
                r.setDisable(!m.concluida());
                card.getChildren().add(r);
            }
            boxMissoes.getChildren().add(card);
        }
    }

    // ---------------------------------------------------------------- prestígio
    private void montarPrestigio() {
        boxPrestigio.getChildren().clear();

        VBox rep = Ui.cartao();
        rep.getChildren().add(Ui.label("Reputação: " + GameState.getReputacao() + " / " + GameState.REP_MAX + "  -  " + GameState.getNivelReputacao(), "titulo-menor"));
        ProgressBar bar = Ui.barra(GameState.getReputacao() / (double) GameState.REP_MAX, "barra-rep");
        bar.setPrefWidth(420);
        rep.getChildren().add(bar);
        String[][] marcos = {
            {"15", "Lilith passa a notar você"},
            {"20", "Feira do Pecado liberada e negócios especiais de Lilith"},
            {"30", "Contrabandista de Mammon (produtos Lendários)"},
            {"40", "Alquimia de Lilith liberada; possibilidade do Final do Traidor"},
            {"60", "Possibilidade do Final do Imperador"}};
        for (String[] m : marcos) {
            boolean ok = GameState.getReputacao() >= Integer.parseInt(m[0]);
            rep.getChildren().add(Ui.label((ok ? "[OK] " : "[  ] ") + "Reputação " + m[0] + ": " + m[1], ok ? "item-ok" : "subtitulo-claro"));
        }
        boxPrestigio.getChildren().add(rep);

        VBox div = Ui.cartao();
        div.getChildren().add(Ui.label(String.format("Dívida com Belzebu: R$ %.0f  (já paga: R$ %.0f)", GameState.getDivida(), GameState.getDividaPaga()), "titulo-menor"));
        div.getChildren().add(Ui.texto("Belzebu cobra parcelas durante a história. Pagar tudo é necessário para o Final do Imperador.", "subtitulo-claro"));
        if (GameState.getDivida() > 0) {
            Button p50 = Ui.botao("Pagar R$ 50", () -> pagar(50));
            Button p100 = Ui.botao("Pagar R$ 100", () -> pagar(100));
            Button tudo = Ui.botao("Pagar tudo", () -> pagar(GameState.getDivida()));
            p50.setDisable(GameState.getDinheiro() < 1);
            p100.setDisable(GameState.getDinheiro() < 1);
            tudo.setDisable(GameState.getDinheiro() < 1);
            div.getChildren().add(Ui.caixaH(10, p50, p100, tudo));
        } else {
            div.getChildren().add(Ui.label("DÍVIDA QUITADA", "item-ok"));
        }
        boxPrestigio.getChildren().add(div);

        VBox al = Ui.cartao();
        al.getChildren().add(Ui.label("Alianças secretas", "titulo-menor"));
        List<String> aliados = GameState.getAliados();
        al.getChildren().add(Ui.texto(aliados.isEmpty() ? "Nenhuma aliança ainda. Fique atento às propostas de Belzebu, Lilith e Mammon."
                : "Aliados: " + String.join(", ", aliados), "subtitulo-claro"));
        boxPrestigio.getChildren().add(al);

        VBox fin = Ui.cartao();
        fin.getChildren().add(Ui.label("Como cada final é alcançado", "titulo-menor"));
        fin.getChildren().add(Ui.texto("Imperador: dívida zerada e reputação " + Finais.REP_IMPERADOR + "+.   "
                + "Traidor: " + Finais.ALIANCAS_TRAIDOR + " alianças e reputação " + Finais.REP_TRAIDOR + "+.   "
                + "Servo: qualquer outro caso.", "subtitulo-claro"));
        boxPrestigio.getChildren().add(fin);

        VBox con = Ui.cartao();
        con.getChildren().add(Ui.label("Conquistas (" + GameState.getConquistas().size() + ")", "titulo-menor"));
        for (Conquistas.Conquista c : Conquistas.todas()) {
            boolean ok = c.desbloqueada();
            con.getChildren().add(Ui.label((ok ? "[OK] " : "[  ] ") + c.nome + " - " + c.descricao, ok ? "item-ok" : "subtitulo-claro"));
        }
        boxPrestigio.getChildren().add(con);
    }

    private void pagar(double valor) {
        double pago = GameState.pagarDivida(valor);
        acao(pago > 0 ? String.format("Você pagou R$ %.0f da dívida.", pago) : "Você não tem dinheiro para pagar agora.");
    }

    // ---------------------------------------------------------------- falência
    /** Se nenhum contrato pode ser atendido (ou o caixa ficou negativo), Mamon oferece empréstimo. false = fim de jogo. */
    private boolean resolverFalencia() {
        while (true) {
            atualizar();
            boolean negativo = GameState.getDinheiro() < 0;
            boolean semCondicao = semCondicaoDeAtender();
            if (!negativo && !semCondicao) return true;

            String motivo = negativo
                    ? "Seu caixa ficou negativo."
                    : "Você não tem dinheiro para repor o estoque e nenhum contrato pode ser atendido.";
            if (GameState.podePedirEmprestimo()) {
                int esc = Dialogo.mostrar("Mamon", "Ruína à vista",
                        motivo + String.format("\n\nMamon sorri: \"Eu posso ajudar, {jogador}. R$ %.0f agora, e você me deve R$ %.0f a mais na dívida.\"",
                                GameState.EMPRESTIMO_VALOR, GameState.EMPRESTIMO_DIVIDA).replace("{jogador}", GameState.getNome()),
                        Dialogo.lista(String.format("Aceitar o empréstimo (+R$ %.0f, dívida +R$ %.0f, -2 reputação)", GameState.EMPRESTIMO_VALOR, GameState.EMPRESTIMO_DIVIDA),
                                "Recusar e aceitar a falência"));
                if (esc == 0) {
                    GameState.tomarEmprestimo();
                    continue;
                }
            }
            GameState.terminar(Finais.Tipo.FALENCIA, motivo + " O Inferno tomou o seu mercado.");
            ir("fim");
            return false;
        }
    }

    private boolean semCondicaoDeAtender() {
        if (visiveis.isEmpty()) return false;
        Map<Integer, Produto> mapa = Loja.mapa(produtos);
        for (contrato c : visiveis) {
            if (Loja.custoFalta(c, mapa) <= GameState.getDinheiro()) return false;
        }
        for (contrato c : GameState.getEspeciais()) {
            if (Loja.custoFalta(c, mapa) <= GameState.getDinheiro()) return false;
        }
        return true;
    }
}
