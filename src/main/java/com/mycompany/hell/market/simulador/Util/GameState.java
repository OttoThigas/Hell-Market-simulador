package com.mycompany.hell.market.simulador.Util;

import com.mycompany.hell.market.simulador.DAO.JogadorDAO;
import com.mycompany.hell.market.simulador.DAO.JornadaDAO;
import com.mycompany.hell.market.simulador.Game.Cena;
import com.mycompany.hell.market.simulador.Game.Finais;
import com.mycompany.hell.market.simulador.Game.Funcionarios;
import com.mycompany.hell.market.simulador.Game.Habilidades;
import com.mycompany.hell.market.simulador.Game.Missoes;
import com.mycompany.hell.market.simulador.Game.Narrativa;
import com.mycompany.hell.market.simulador.Model.Jogador;
import com.mycompany.hell.market.simulador.Model.contrato;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Estado da partida atual (estático, todas as telas enxergam o mesmo jogo).
 * Guarda dinheiro, reputação, dívida, classe/habilidades, funcionários, modificadores de eventos e escolhas.
 */
public class GameState {
    // ---- Regras do jogo (mude aqui para balancear) ----
    public static final double DINHEIRO_INICIAL = 350.0;
    public static final double DIVIDA_INICIAL = 1100.0;
    public static final double PARCELA_DIVIDA = 140.0;
    public static final int CAPACIDADE_BASE = 10;
    public static final int EMPRESTIMOS_MAX = 2;
    public static final double EMPRESTIMO_VALOR = 150.0;
    public static final double EMPRESTIMO_DIVIDA = 260.0;
    public static final int REP_MAX = 100;
    public static final Random RNG = new Random();

    private static final double[] ALUGUEL = {0, 35, 50, 65, 90, 115};
    private static final double[] MULTA = {0, 45, 75, 110, 150, 200};
    /** Segundos para ESCOLHER o contrato (e comprar o que ele pede) em cada etapa. */
    private static final int[] TEMPO_SELECAO = {0, 80, 70, 60, 55, 110};
    private static final int TEMPO_EXTRA_CHEFE_MENOR = 25;
    private static final double[] EXP_CUSTO = {0, 450, 800, 1200};
    private static final int[] EXP_ETAPA = {0, 2, 3, 4};
    public static final int EXP_MAX = 3;

    private static boolean ativo = false;
    private static int jogadorId;
    private static int partidaId;
    private static String nome = "";
    private static String classe = "";
    private static String classeId = Habilidades.ARMEIRO;
    private static double dinheiro;
    private static double bonusLucro;
    private static int pacienciaExtra;
    private static int capacidadeExtra;
    private static int entregas;
    private static int upgradesComprados;
    private static contrato contratoAtual;
    private static String mensagemMercado = "";
    private static String falaDemonio = "";
    private static String falaTexto = "";

    private static int etapa;
    private static int reputacao;
    private static double divida;
    private static double dividaPaga;
    private static int pontosHabilidade;
    private static final Set<String> habilidades = new LinkedHashSet<>();
    private static final Set<String> funcionarios = new LinkedHashSet<>();
    private static int expansao;
    private static final Set<String> flags = new HashSet<>();
    private static final Set<String> eventosVistos = new HashSet<>();
    private static final Set<String> encontrados = new HashSet<>();
    private static final Set<String> missoesResgatadas = new LinkedHashSet<>();
    private static final Set<String> conquistas = new LinkedHashSet<>();
    private static final List<Cena> cenas = new ArrayList<>();
    private static final List<String> avisos = new ArrayList<>();
    private static final List<contrato> especiais = new ArrayList<>();
    private static final List<Integer> especiaisValidade = new ArrayList<>();
    private static List<String> recusados = new ArrayList<>();
    private static int proximoIdEspecial;

    // relógio da escolha de contrato (corre na aba Contratos, enquanto o jogador compara e compra)
    private static int selecaoRestante, selecaoTotal;
    private static String selecaoChave = "";
    private static boolean entregaRapida;
    // fator de variação da recompensa de cada contrato (sorteado uma vez por partida)
    private static final java.util.Map<Integer, Double> fatorRecompensa = new java.util.HashMap<>();

    private static int rodadas, ultimoEventoRodada, streak, maxStreak, atrasos, dispensas, eventosVividos, emprestimos;
    private static int unidadesCompradas, lendariosComprados;
    private static double totalGanho, maxDinheiro;
    private static String ultimoEvento = "";

    // modificadores temporários (contam por contrato fechado)
    private static String festivalCat = "";
    private static int festivalPct, festivalRestante;
    private static double precoMult = 1.0;
    private static int precoRestante;
    private static int promoPct, promoRestante;
    private static int concorrenteRestante;
    private static int compromissoPct, compromissoRestante;

    private static Finais.Tipo fimTipo = Finais.Tipo.FALENCIA;
    private static String fimTexto = "";

    public static void iniciar(int jogadorId, int partidaId, String nome, String classeNome) {
        GameState.jogadorId = jogadorId;
        GameState.partidaId = partidaId;
        GameState.nome = nome;
        GameState.classe = classeNome;
        GameState.classeId = Habilidades.idDaClasse(classeNome);
        dinheiro = DINHEIRO_INICIAL;
        bonusLucro = 0; pacienciaExtra = 0; capacidadeExtra = 0;
        entregas = 0; upgradesComprados = 0; contratoAtual = null;
        etapa = 1; reputacao = 0; divida = DIVIDA_INICIAL; dividaPaga = 0; pontosHabilidade = 1; expansao = 0;
        habilidades.clear(); funcionarios.clear(); flags.clear(); eventosVistos.clear(); encontrados.clear();
        missoesResgatadas.clear(); conquistas.clear(); cenas.clear(); avisos.clear();
        especiais.clear(); especiaisValidade.clear(); recusados = new ArrayList<>();
        proximoIdEspecial = -1;
        selecaoRestante = 0; selecaoTotal = 0; selecaoChave = ""; entregaRapida = false; fatorRecompensa.clear();
        rodadas = 0; ultimoEventoRodada = 0; streak = 0; maxStreak = 0; atrasos = 0; dispensas = 0;
        eventosVividos = 0; emprestimos = 0; unidadesCompradas = 0; lendariosComprados = 0;
        totalGanho = 0; maxDinheiro = dinheiro; ultimoEvento = "";
        festivalCat = ""; festivalPct = 0; festivalRestante = 0; precoMult = 1.0; precoRestante = 0;
        promoPct = 0; promoRestante = 0; concorrenteRestante = 0; compromissoPct = 0; compromissoRestante = 0;
        fimTipo = Finais.Tipo.FALENCIA; fimTexto = "";
        falaDemonio = ""; falaTexto = "";
        mensagemMercado = "Bem-vindo ao seu mercado no Inferno! Escolha um contrato na aba Contratos.";
        ativo = true;
    }

    /** Encerra a partida e registra no banco. As estatísticas continuam disponíveis para a tela final. */
    public static void terminar(Finais.Tipo tipo, String texto) {
        fimTipo = tipo;
        fimTexto = texto;
        ativo = false;
        contratoAtual = null;
        try {
            new JornadaDAO().finalizar(partidaId, tipo.status());
        } catch (Exception e) {
            System.err.println("Partida não finalizada no banco: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------------ getters básicos
    public static boolean isAtivo() { return ativo; }
    public static int getJogadorId() { return jogadorId; }
    public static int getPartidaId() { return partidaId; }
    public static String getNome() { return nome; }
    public static String getClasse() { return classe; }
    public static String getClasseId() { return classeId; }
    public static double getDinheiro() { return dinheiro; }
    public static double getBonusLucro() { return bonusLucro; }
    public static int getEntregas() { return entregas; }
    public static int getUpgradesComprados() { return upgradesComprados; }
    public static Finais.Tipo getFimTipo() { return fimTipo; }
    public static boolean isFimVenceu() { return fimTipo != Finais.Tipo.FALENCIA; }
    public static String getFimTexto() { return fimTexto; }
    public static int getEtapa() { return etapa; }
    public static int getReputacao() { return reputacao; }
    public static double getDivida() { return divida; }
    public static double getDividaPaga() { return dividaPaga; }
    public static int getPontosHabilidade() { return pontosHabilidade; }
    public static int getExpansao() { return expansao; }
    public static int getRodadas() { return rodadas; }
    public static int getStreak() { return streak; }
    public static int getMaxStreak() { return maxStreak; }
    public static int getAtrasos() { return atrasos; }
    public static int getDispensas() { return dispensas; }
    public static int getEventosVividos() { return eventosVividos; }
    public static int getEmprestimos() { return emprestimos; }
    public static int getUnidadesCompradas() { return unidadesCompradas; }
    public static int getLendariosComprados() { return lendariosComprados; }
    public static double getTotalGanho() { return totalGanho; }
    public static double getMaxDinheiro() { return maxDinheiro; }
    public static String getUltimoEvento() { return ultimoEvento; }
    public static Set<String> getHabilidades() { return habilidades; }
    public static Set<String> getFuncionarios() { return funcionarios; }
    public static Set<String> getConquistas() { return conquistas; }
    public static Set<String> getMissoesResgatadas() { return missoesResgatadas; }

    public static contrato getContratoAtual() { return contratoAtual; }
    public static void setContratoAtual(contrato c) { contratoAtual = c; }

    // ------------------------------------------------------------------ etapas e dificuldade
    public static String getNomeEtapa() { return Narrativa.nomeEtapa(etapa); }

    /** Grupo do contrato -> etapa (1..5). */
    public static int etapaDoGrupo(int grupo) {
        if (grupo >= 99) return 5;
        if (grupo <= 2) return 1;
        if (grupo <= 5) return 2;
        if (grupo <= 8) return 3;
        return 4;
    }

    /** Avança de etapa (nunca volta). Dá 1 ponto de habilidade e enfileira a cena. Retorna true se avançou. */
    public static boolean atualizarEtapa(int nova) {
        if (nova <= etapa) return false;
        etapa = Math.min(5, nova);
        pontosHabilidade++;
        cenas.add(Narrativa.novaEtapa(etapa));
        return true;
    }

    public static double getAluguel() { return ALUGUEL[etapa] + expansao * 10; }
    public static double getMulta() { return MULTA[etapa]; }

    /** Segundos que o jogador tem para escolher o contrato e comprar o que ele pede. */
    public static int getTempoSelecao(boolean chefeFinal, boolean chefeMenor) {
        int base = TEMPO_SELECAO[etapa];
        if (chefeFinal) base = TEMPO_SELECAO[5];
        else if (chefeMenor) base += TEMPO_EXTRA_CHEFE_MENOR;
        return Math.max(30, base + pacienciaExtra + pacienciaDeHabilidades() + pacienciaDeFuncionarios());
    }

    /**
     * Liga o relógio de uma nova oferta de contratos (chave diferente) ou só confere o tempo total.
     * Voltar para a tela não reinicia o relógio. Retorna true se começou uma contagem nova.
     */
    public static boolean sincronizarSelecao(String chave, int tempo) {
        if (!chave.equals(selecaoChave)) {
            selecaoChave = chave;
            selecaoTotal = tempo;
            selecaoRestante = tempo;
            return true;
        }
        if (tempo > selecaoTotal) { // comprou upgrade/habilidade de paciência durante a escolha
            selecaoRestante += tempo - selecaoTotal;
            selecaoTotal = tempo;
        }
        return false;
    }

    public static int tickSelecao() { if (selecaoRestante > 0) selecaoRestante--; return selecaoRestante; }
    public static int getSelecaoRestante() { return selecaoRestante; }
    public static int getSelecaoTotal() { return selecaoTotal; }

    /** Chamado ao aceitar um contrato: entregar com pelo menos metade do tempo sobrando conta como "rápido". */
    public static void marcarAceite() { entregaRapida = selecaoRestante >= selecaoTotal / 2; }
    public static boolean isEntregaRapida() { return entregaRapida; }

    /** O tempo acabou sem o jogador aceitar nada: multa, reputação e a oferta recomeça. */
    public static double registrarFalhaSelecao() {
        double multa = getMulta();
        mudarDinheiro(-multa);
        mudarReputacao(-6);
        streak = 0;
        atrasos++;
        selecaoChave = ""; // a mesma oferta volta com o relógio cheio
        fecharRodada();
        return multa;
    }

    /**
     * Recompensa do contrato com variação: cada contrato sorteia um fator uma vez por partida
     * (sempre em torno do valor da etapa, então respeita o nível). Chefe final não varia.
     */
    public static double recompensaVariada(int id, double base, boolean chefeFinal, boolean chefeMenor) {
        if (chefeFinal || id <= 0) return base;
        double lo = chefeMenor ? 0.94 : 0.88;
        double hi = chefeMenor ? 1.08 : 1.12;
        Double f = fatorRecompensa.get(id);
        if (f == null) {
            f = lo + RNG.nextDouble() * (hi - lo);
            fatorRecompensa.put(id, f);
        }
        return Math.round(base * f / 5.0) * 5.0;
    }

    private static int pacienciaDeHabilidades() {
        int s = 0;
        if (classeId.equals(Habilidades.ALQUIMISTA)) s += 8;
        if (tem("ARM_2")) s += 8;
        return s;
    }

    private static int pacienciaDeFuncionarios() { return funcionarios.contains(Funcionarios.IMP) ? 6 : 0; }

    public static int getCapacidade() {
        int c = CAPACIDADE_BASE + capacidadeExtra + expansao * 4;
        if (funcionarios.contains(Funcionarios.DIABRETE)) c += 3;
        if (tem("ARM_3")) c += 3;
        return c;
    }

    // ------------------------------------------------------------------ dinheiro
    public static void somarBonusLucro(double percentual) { bonusLucro += percentual; }

    public static void aplicarUpgrade(String tipo, double valor) {
        switch (tipo) {
            case "PACIENCIA": pacienciaExtra += (int) valor; break;
            case "CAPACIDADE": capacidadeExtra += (int) valor; break;
            default: bonusLucro += valor; break;
        }
        upgradesComprados++;
    }

    /** Soma (ou subtrai, se negativo) dinheiro e salva no banco. */
    public static void mudarDinheiro(double valor) {
        dinheiro += valor;
        if (dinheiro > maxDinheiro) maxDinheiro = dinheiro;
        try {
            new JogadorDAO().atualizar(new Jogador(jogadorId, nome, dinheiro));
        } catch (Exception e) {
            System.err.println("Não foi possível salvar o dinheiro: " + e.getMessage());
        }
    }

    public static void registrarCompra(int qtd, String categoria) {
        unidadesCompradas += qtd;
        if ("Lendário".equals(categoria)) lendariosComprados += qtd;
    }

    // ------------------------------------------------------------------ reputação
    public static void mudarReputacao(int delta) {
        reputacao = Math.max(0, Math.min(REP_MAX, reputacao + delta));
    }

    public static String getNivelReputacao() {
        if (reputacao >= 85) return "Lendário";
        if (reputacao >= 60) return "Temido";
        if (reputacao >= 35) return "Respeitado";
        if (reputacao >= 15) return "Conhecido";
        return "Desconhecido";
    }

    // ------------------------------------------------------------------ habilidades e efeitos
    public static boolean tem(String habId) { return habilidades.contains(habId); }
    public static boolean eClasse(String id) { return classeId.equals(id); }

    /** Fração de desconto (0..1) na compra de produtos da categoria. */
    public static double descontoCategoria(String cat) {
        double d = 0;
        if (eClasse(Habilidades.ARMEIRO) && "Armamentos".equals(cat)) d += 0.10;
        if (tem("ARM_3") && "Armamentos".equals(cat)) d += 0.10;
        if (tem("ALQ_1") && "Pacto".equals(cat)) d += 0.15;
        return d;
    }

    /** Fator que reduz taxas/perdas de eventos ruins (1.0 = sem redução). */
    public static double getFatorPerdaEvento() {
        double f = 1.0;
        if (eClasse(Habilidades.RITUALISTA)) f *= 0.80;
        if (funcionarios.contains(Funcionarios.CERBERO)) f *= 0.75;
        return f;
    }

    private static int bonusPagamentoClasse(contrato ct) {
        int p = 0;
        if (tem("ARM_1") && ct.temCategoria("Armamentos")) p += 15;
        if (tem("RIT_2") && ct.temCategoria("Ritual")) p += 12;
        if (eClasse(Habilidades.ALQUIMISTA)) p += 4;
        if (eClasse(Habilidades.ALQUIMISTA) && ct.temCategoria("Pacto")) p += 10;
        if (tem("ALQ_3") && (ct.temCategoria("Pacto") || ct.temCategoria("Lendário"))) p += 20;
        return p;
    }

    private static int bonusLucroFuncionarios() { return funcionarios.contains(Funcionarios.SUCUBA) ? 6 : 0; }

    public static double bonusFixoEntrega() { return tem("ALQ_2") ? 15.0 * etapa : 0; }

    /** Pagamento final do contrato com todos os bônus e penalidades (arredondado). */
    public static double calcularPagamento(contrato ct) {
        double pct = 100 + bonusLucro + bonusPagamentoClasse(ct) + bonusLucroFuncionarios() + expansao * 4;
        if (promoRestante > 0) pct += promoPct;
        if (festivalRestante > 0 && !festivalCat.isEmpty() && ct.temCategoria(festivalCat)) pct += festivalPct;
        if (concorrenteRestante > 0) pct -= 20;
        if (compromissoRestante > 0) pct -= compromissoPct;
        pct = Math.max(30, pct);
        return Math.round(ct.getRecompensa() * pct / 100.0);
    }

    public static double getSalarios() {
        double s = 0;
        for (String id : funcionarios) {
            Funcionarios.Func f = Funcionarios.buscar(id);
            if (f != null) s += f.salario;
        }
        return s;
    }

    public static boolean aprenderHabilidade(String id) {
        Habilidades.Hab h = Habilidades.buscar(id);
        if (h == null || !h.classeId.equals(classeId) || habilidades.contains(id)) return false;
        if (pontosHabilidade < h.custo || etapa < h.etapaMin) return false;
        pontosHabilidade -= h.custo;
        habilidades.add(id);
        return true;
    }

    public static void ganharPonto(int n) { pontosHabilidade += n; }

    // ------------------------------------------------------------------ equipe e expansão
    /** Retorna null se deu certo ou o texto do erro. */
    public static String contratar(String id) {
        Funcionarios.Func f = Funcionarios.buscar(id);
        if (f == null) return "Funcionário desconhecido.";
        if (funcionarios.contains(id)) return "Ele já trabalha para você.";
        if (funcionarios.size() >= Funcionarios.MAXIMO) return "Seu mercado só comporta " + Funcionarios.MAXIMO + " funcionários.";
        if (etapa < f.etapaMin) return "Disponível a partir da etapa " + f.etapaMin + ".";
        if (dinheiro < f.custo) return "Dinheiro insuficiente.";
        mudarDinheiro(-f.custo);
        funcionarios.add(id);
        return null;
    }

    public static void demitir(String id) { funcionarios.remove(id); }

    public static double getCustoExpansao() { return expansao >= EXP_MAX ? 0 : EXP_CUSTO[expansao + 1]; }
    public static int getEtapaExpansao() { return expansao >= EXP_MAX ? 0 : EXP_ETAPA[expansao + 1]; }

    public static String expandir() {
        if (expansao >= EXP_MAX) return "O mercado já está no tamanho máximo.";
        if (etapa < EXP_ETAPA[expansao + 1]) return "Disponível a partir da etapa " + EXP_ETAPA[expansao + 1] + ".";
        if (dinheiro < EXP_CUSTO[expansao + 1]) return "Dinheiro insuficiente.";
        mudarDinheiro(-EXP_CUSTO[expansao + 1]);
        expansao++;
        return null;
    }

    // ------------------------------------------------------------------ dívida
    /** Paga até 'valor' da dívida (limitado ao que você tem e deve). Retorna quanto foi pago. */
    public static double pagarDivida(double valor) {
        double v = Math.min(valor, Math.min(divida, Math.max(0, dinheiro)));
        if (v <= 0) return 0;
        mudarDinheiro(-v);
        divida -= v;
        dividaPaga += v;
        return v;
    }

    public static void aumentarDivida(double v) { divida += v; }
    public static void reduzirDivida(double v) { divida = Math.max(0, divida - v); dividaPaga += v; }

    public static boolean podePedirEmprestimo() { return emprestimos < EMPRESTIMOS_MAX; }

    public static void tomarEmprestimo() {
        emprestimos++;
        mudarDinheiro(EMPRESTIMO_VALOR);
        divida += EMPRESTIMO_DIVIDA;
        mudarReputacao(-2);
    }

    // ------------------------------------------------------------------ contratos: entrega e falha
    public static class ResultadoEntrega {
        public double pagamento, aluguel, salarios, extra, liquido;
        public int repGanha;
    }

    /** Aplica tudo o que acontece quando o jogador entrega um contrato. */
    public static ResultadoEntrega concluirEntrega(contrato ct, boolean rapido) {
        ResultadoEntrega r = new ResultadoEntrega();
        r.pagamento = calcularPagamento(ct);
        r.aluguel = getAluguel();
        r.salarios = getSalarios();
        r.extra = bonusFixoEntrega();
        r.liquido = r.pagamento + r.extra - r.aluguel - r.salarios;
        mudarDinheiro(r.liquido);
        somarBonusLucro(ct.getBonusRecompensa());
        totalGanho += r.pagamento;
        entregas++;
        streak++;
        if (streak > maxStreak) maxStreak = streak;

        int rep;
        if (ct.isChefe()) rep = 0;
        else if (ct.isChefeMenor()) rep = 8;
        else if (ct.isEspecial()) rep = 5;
        else if ("Difícil".equalsIgnoreCase(ct.getDificuldade())) rep = 5;
        else rep = 3;
        if (rapido) rep += 1;
        if (eClasse(Habilidades.RITUALISTA)) rep += 1;
        if (tem("RIT_3")) rep += 2;
        mudarReputacao(rep);
        r.repGanha = rep;

        if (ct.isEspecial()) {
            removerEspecial(ct);
            if (ct.getDemonio().toLowerCase().contains("lilith")) flags.add("lilithEspecialFeito");
        }
        fecharRodada();
        return r;
    }

    /** Falha (demônio perdeu a paciência ou foi dispensado). Retorna a multa cobrada. */
    public static double registrarFalha(contrato ct, boolean porPaciencia) {
        double multa = getMulta();
        mudarDinheiro(-multa);
        mudarReputacao(porPaciencia ? -6 : -10);
        streak = 0;
        if (porPaciencia) atrasos++; else dispensas++;
        if (ct != null && ct.isEspecial()) removerEspecial(ct);
        fecharRodada();
        return multa;
    }

    /** Passa uma rodada: modificadores temporários e ofertas especiais envelhecem. */
    private static void fecharRodada() {
        rodadas++;
        if (festivalRestante > 0) festivalRestante--;
        if (precoRestante > 0) precoRestante--;
        if (promoRestante > 0) promoRestante--;
        if (concorrenteRestante > 0) concorrenteRestante--;
        if (compromissoRestante > 0) compromissoRestante--;
        for (int i = especiais.size() - 1; i >= 0; i--) {
            int v = especiaisValidade.get(i) - 1;
            if (v <= 0) {
                avisos.add("A oferta especial de " + especiais.get(i).getDemonio() + " expirou.");
                especiais.remove(i);
                especiaisValidade.remove(i);
            } else {
                especiaisValidade.set(i, v);
            }
        }
    }

    // ------------------------------------------------------------------ contratos especiais
    public static List<contrato> getEspeciais() { return especiais; }
    public static boolean temEspecialAtivo() { return !especiais.isEmpty(); }
    public static int novoIdEspecial() { return proximoIdEspecial--; }

    public static void adicionarEspecial(contrato c, int validadeRodadas) {
        especiais.add(c);
        especiaisValidade.add(validadeRodadas);
    }

    private static void removerEspecial(contrato c) {
        for (int i = 0; i < especiais.size(); i++) {
            if (especiais.get(i).getId() == c.getId()) {
                especiais.remove(i);
                especiaisValidade.remove(i);
                break;
            }
        }
    }

    public static int validadeEspecial(contrato c) {
        int i = especiais.indexOf(c);
        return i < 0 ? 0 : especiaisValidade.get(i);
    }

    // ------------------------------------------------------------------ eventos e escolhas
    public static boolean foiVisto(String id) { return eventosVistos.contains(id); }

    public static void registrarEvento(String id) {
        eventosVistos.add(id);
        ultimoEvento = id;
        ultimoEventoRodada = rodadas;
        eventosVividos++;
    }

    /** Eventos aleatórios: não nas duas primeiras rodadas, no mínimo 2 rodadas de intervalo, 60% de chance. */
    public static boolean podeEventoAleatorio() {
        if (etapa >= 5) return false;
        if (rodadas < 2 || rodadas - ultimoEventoRodada < 2) return false;
        return RNG.nextDouble() < 0.6;
    }

    public static void setFlag(String f) { flags.add(f); }
    public static boolean flag(String f) { return flags.contains(f); }

    public static int getAliancas() {
        int n = 0;
        if (flags.contains("aliancaLilith")) n++;
        if (flags.contains("aliancaBelzebu")) n++;
        if (flags.contains("aliancaMammon")) n++;
        return n;
    }

    public static List<String> getAliados() {
        List<String> l = new ArrayList<>();
        if (flags.contains("aliancaLilith")) l.add("Lilith");
        if (flags.contains("aliancaBelzebu")) l.add("Belzebu");
        if (flags.contains("aliancaMammon")) l.add("Mammon");
        return l;
    }

    // modificadores
    public static void ativarFestival(String cat, int pct, int rodadasN) { festivalCat = cat; festivalPct = pct; festivalRestante = rodadasN; }
    public static void ativarGreve(double mult, int rodadasN) { precoMult = mult; precoRestante = rodadasN; }
    public static void ativarPromocao(int pct, int rodadasN) { promoPct = pct; promoRestante = rodadasN; }
    public static void ativarConcorrente(int rodadasN) { concorrenteRestante = rodadasN; }
    public static void ativarCompromisso(int pct, int rodadasN) { compromissoPct = pct; compromissoRestante = rodadasN; }
    public static void encerrarConcorrente() { concorrenteRestante = 0; }
    public static boolean compromissoAtivo() { return compromissoRestante > 0; }
    public static boolean concorrenteAtivo() { return concorrenteRestante > 0; }
    public static double getMultPrecoEvento() { return precoRestante > 0 ? precoMult : 1.0; }

    /** Textos curtos dos efeitos temporários ativos (viram "etiquetas" no cabeçalho). */
    public static List<String> getModificadores() {
        List<String> l = new ArrayList<>();
        if (festivalRestante > 0) l.add("Festival do Pecado: " + festivalCat + " +" + festivalPct + "% (" + festivalRestante + ")");
        if (precoRestante > 0) l.add("Greve: preços x" + String.format("%.2f", precoMult) + " (" + precoRestante + ")");
        if (promoRestante > 0) l.add("Promoção Infernal +" + promoPct + "% (" + promoRestante + ")");
        if (concorrenteRestante > 0) l.add("Concorrente: -20% (" + concorrenteRestante + ")");
        if (compromissoRestante > 0) l.add("Dívida com o Misterioso: -" + compromissoPct + "% (" + compromissoRestante + ")");
        return l;
    }

    // ------------------------------------------------------------------ diálogos pendentes e mensagens
    public static void enfileirarCena(Cena c) { cenas.add(c); }

    public static List<Cena> consumirCenas() {
        List<Cena> l = new ArrayList<>(cenas);
        cenas.clear();
        return l;
    }

    public static void avisar(String texto) { avisos.add(texto); }

    public static List<String> consumirAvisos() {
        List<String> l = new ArrayList<>(avisos);
        avisos.clear();
        return l;
    }

    public static boolean jaEncontrou(String slugDemonio) { return encontrados.contains(slugDemonio); }
    public static void marcarEncontro(String slugDemonio) { encontrados.add(slugDemonio); }

    public static void setRecusados(List<String> nomes) { recusados = nomes; }
    public static List<String> getRecusados() { return recusados; }

    public static boolean desbloquearConquista(String id) { return conquistas.add(id); }

    /** Marca a missão como resgatada e entrega o prêmio. */
    public static boolean resgatarMissao(Missoes.Missao m) {
        if (missoesResgatadas.contains(m.id) || m.progresso() < m.meta) return false;
        missoesResgatadas.add(m.id);
        if (m.premioDinheiro > 0) mudarDinheiro(m.premioDinheiro);
        if (m.premioRep != 0) mudarReputacao(m.premioRep);
        if (m.premioPontos > 0) pontosHabilidade += m.premioPontos;
        return true;
    }

    /** Recado que a próxima tela do mercado mostra (ex.: resultado do último atendimento). */
    public static void setMensagem(String m) { mensagemMercado = m; }
    public static String consumirMensagem() {
        String m = mensagemMercado;
        mensagemMercado = "";
        return m;
    }

    /** Fala de um demônio exibida no cartão de fala do mercado. */
    public static void setFala(String demonio, String texto) { falaDemonio = demonio; falaTexto = texto; }
    public static String[] consumirFala() {
        if (falaTexto == null || falaTexto.isEmpty()) return null;
        String[] r = {falaDemonio, falaTexto};
        falaDemonio = "";
        falaTexto = "";
        return r;
    }
}
