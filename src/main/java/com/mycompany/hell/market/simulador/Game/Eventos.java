package com.mycompany.hell.market.simulador.Game;

import com.mycompany.hell.market.simulador.DAO.ProdutoDAO;
import com.mycompany.hell.market.simulador.Model.ItemContrato;
import com.mycompany.hell.market.simulador.Model.Produto;
import com.mycompany.hell.market.simulador.Model.contrato;
import com.mycompany.hell.market.simulador.Util.GameState;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Eventos do jogo. proximo() devolve um evento roteirizado (história) ou, com chance controlada,
 * um evento aleatório. Todo evento tem uma opção gratuita, para nunca prender o jogador.
 */
public class Eventos {

    /** Próximo evento a mostrar depois de fechar um contrato, ou null. */
    public static EventoJogo proximo() {
        EventoJogo e = roteiro();
        if (e == null && GameState.podeEventoAleatorio()) e = sortear();
        if (e != null) GameState.registrarEvento(e.id);
        return e;
    }

    // ------------------------------------------------------------------ utilidades
    private static List<Produto> produtos() {
        try { return new ProdutoDAO().listar(); } catch (Exception e) { return new ArrayList<>(); }
    }

    private static double perda(double v) { return Math.round(v * GameState.getFatorPerdaEvento()); }

    private static boolean tem(double dinheiro) { return GameState.getDinheiro() >= dinheiro; }

    private static String r(double v) { return "R$ " + (int) v; }

    private static void estoque(int produtoId, int delta) {
        try { new ProdutoDAO().adicionarEstoque(produtoId, delta); } catch (Exception ex) { System.err.println(ex.getMessage()); }
    }

    // ------------------------------------------------------------------ roteiro (história)
    private static EventoJogo roteiro() {
        if (GameState.getEtapa() >= 5) return null;
        int ent = GameState.getEntregas();
        if (ent >= 3 && GameState.getDivida() > 0 && !GameState.foiVisto("cobranca1")) return cobranca("cobranca1");
        if (ent >= 7 && GameState.getDivida() > 0 && !GameState.foiVisto("cobranca2")) return cobranca("cobranca2");
        if (GameState.getReputacao() >= 20 && GameState.getEtapa() >= 2 && !GameState.foiVisto("lilith_intro")
                && !GameState.temEspecialAtivo()) {
            EventoJogo e = lilithNegocio("lilith_intro", true);
            if (e != null) return e;
        }
        if (GameState.flag("lilithEspecialFeito") && !GameState.foiVisto("lilith_alianca")) return lilithAlianca();
        if (GameState.flag("pactoMisterioso") && !GameState.compromissoAtivo() && !GameState.foiVisto("misterioso_cobra")) {
            return misteriosoCobra();
        }
        return null;
    }

    private static EventoJogo cobranca(String id) {
        final double parcela = Math.min(GameState.PARCELA_DIVIDA, GameState.getDivida());
        EventoJogo e = new EventoJogo(id, "A Cobrança de Belzebu", "Belzebu",
            String.format("Belzebu aparece sem fazer barulho, sorrindo. \"Uma parcela pequena, querido: %s. Dívida atual: %s. Sem pressa... só um pouquinho.\"",
                r(parcela), r(GameState.getDivida())));
        e.opcao("Pagar a parcela (" + r(parcela) + ")", () -> tem(parcela), () -> {
            double pago = GameState.pagarDivida(parcela);
            GameState.mudarReputacao(3);
            return "Você pagou " + r(pago) + ". Belzebu anota algo no pergaminho. (+3 reputação)";
        });
        e.opcao("Oferecer lealdade secreta e pagar só R$ 50", () -> tem(50) && !GameState.flag("aliancaBelzebu"), () -> {
            GameState.pagarDivida(50);
            GameState.setFlag("aliancaBelzebu");
            return "Belzebu sorri mais do que o normal. \"Eu sabia que você era esperto.\" Você agora tem um aliado... ou um dono. (Aliança com Belzebu)";
        });
        e.opcao("Adiar o pagamento (+R$ 30 de juros)", () -> {
            GameState.aumentarDivida(30);
            GameState.mudarReputacao(-3);
            return "\"Claro, claro.\" Belzebu soma os juros na hora. (Dívida +R$ 30, -3 reputação)";
        });
        return e;
    }

    private static EventoJogo lilithNegocio(String id, boolean primeira) {
        List<Produto> base = new ArrayList<>();
        for (Produto p : produtos()) if (!"Lendário".equals(p.getCategoria())) base.add(p);
        if (base.size() < 2) return null;
        Collections.shuffle(base, GameState.RNG);
        List<ItemContrato> itens = new ArrayList<>();
        double custo = 0;
        for (int i = 0; i < 2; i++) {
            Produto p = base.get(i);
            int q = 1 + GameState.RNG.nextInt(2);
            itens.add(new ItemContrato(p.getId(), p.getNome(), q, p.getPreco(), p.getCategoria()));
            custo += q * p.getPreco();
        }
        final double recompensa = Math.round(custo * 1.35 + 25 * GameState.getEtapa());
        final contrato c = new contrato(GameState.novoIdEspecial(), "Lilith", "Encomenda sussurrada", recompensa,
                "Especial", false, 0, 0, itens);
        String intro = primeira
            ? "Lilith surge das sombras. \"Tenho um negócio especial para você... daqueles que não se pedem em voz alta.\""
            : "Lilith volta a sussurrar no seu balcão. \"Outro negócio especial, querido?\"";
        EventoJogo e = new EventoJogo(id, "Negócio Especial de Lilith", "Lilith",
            intro + "\n\nEla pede: " + c.resumoItens() + ".\nPaga: " + r(recompensa) + " + reputação. Validade: 4 contratos.");
        e.opcao("Aceitar o negócio", () -> {
            GameState.adicionarEspecial(c, 4);
            return "O contrato especial apareceu na aba Contratos. Lilith desaparece com um sorriso.";
        });
        e.opcao("Recusar", () -> "Lilith dá de ombros. \"As portas que se fecham também guardam segredos.\"");
        return e;
    }

    private static EventoJogo lilithAlianca() {
        EventoJogo e = new EventoJogo("lilith_alianca", "A Proposta de Lilith", "Lilith",
            "\"Você cumpriu meu pedido com elegância.\" Lilith aproxima-se e baixa a voz. \"Há quem queira mudar as regras do Inferno. Quando chegar a hora, posso ficar ao seu lado... ou não.\"");
        e.opcao("Aceitar a aliança secreta", () -> {
            GameState.setFlag("aliancaLilith");
            GameState.mudarReputacao(3);
            return "Lilith seleciona uma vela escura do balcão e a acende. \"Selado.\" (Aliança com Lilith, +3 reputação)";
        });
        e.opcao("Recusar com educação", () -> "\"Uma pena.\" Ela sai sem olhar para trás. A aliança fica para outra vida.");
        e.opcao("Denunciá-la a Lúcifer", () -> {
            GameState.mudarReputacao(6);
            GameState.setFlag("denunciouLilith");
            return "Lúcifer fica sabendo. Sua lealdade é notada pela corte... e por Lilith. (+6 reputação, Lilith nunca será aliada)";
        });
        return e;
    }

    private static EventoJogo misteriosoCobra() {
        EventoJogo e = new EventoJogo("misterioso_cobra", "O Favor do Misterioso", "Mamon",
            "O mercador encapuzado volta e tira o capuz: é Mammon! \"Você me pagou bem, {jogador}. Que tal virarmos sócios? Meus cofres, seus mercados.\""
            .replace("{jogador}", GameState.getNome()));
        e.opcao("Aceitar a sociedade com Mammon", () -> !GameState.flag("denunciouMammon"), () -> {
            GameState.setFlag("aliancaMammon");
            GameState.mudarDinheiro(60);
            GameState.mudarReputacao(2);
            return "Mammon joga uma bolsa de moedas no balcão. (Aliança com Mammon, +R$ 60, +2 reputação)";
        });
        e.opcao("Recusar polidamente", () -> "Mammon ri. \"Os tolos recusam. Os espertos pensam. Volte quando pensar.\"");
        e.opcao("Denunciar a Lúcifer", () -> {
            GameState.setFlag("denunciouMammon");
            GameState.mudarReputacao(6);
            return "Lúcifer adora delatores. Mammon, nem tanto. (+6 reputação, Mammon nunca será aliado)";
        });
        return e;
    }

    // ------------------------------------------------------------------ eventos aleatórios
    private static EventoJogo sortear() {
        List<EventoJogo> pool = new ArrayList<>();
        pool.add(inspecao());
        pool.add(festival());
        pool.add(promocao());
        pool.add(gorjeta());
        pool.add(rumor());
        int unidades = 0;
        for (Produto p : produtos()) unidades += p.getQuantidade();
        if (unidades >= 3) pool.add(roubo());
        if (GameState.getEtapa() >= 2) {
            pool.add(greve());
            EventoJogo m = misterioso();
            if (m != null) pool.add(m);
            if (!GameState.concorrenteAtivo()) pool.add(concorrente());
            if (unidades >= 3 && !GameState.flag("pactoMisterioso") && !GameState.flag("recusouMisterioso")) pool.add(ofertaDobro());
        }
        if (GameState.getReputacao() >= 20 && GameState.foiVisto("lilith_intro") && !GameState.temEspecialAtivo()) {
            EventoJogo l = lilithNegocio("lilith_negocio", false);
            if (l != null) pool.add(l);
        }
        pool.removeIf(ev -> ev.id.equals(GameState.getUltimoEvento()));
        if (pool.isEmpty()) return null;
        return pool.get(GameState.RNG.nextInt(pool.size()));
    }

    private static EventoJogo inspecao() {
        final double taxa = perda(Math.max(40, Math.min(GameState.getDinheiro() * 0.12, 50.0 * GameState.getEtapa())));
        final double multa = Math.round(taxa * 1.5);
        final double chance = GameState.tem("RIT_1") ? 0.75 : 0.50;
        EventoJogo e = new EventoJogo("inspecao", "Inspeção Infernal", "Azazel",
            "Azazel entra no mercado com uma prancheta em chamas. \"Inspeção! Alvará, selos, pesos e medidas. Taxa de fiscalização: " + r(taxa) + ".\"");
        e.opcao("Pagar a taxa (" + r(taxa) + ")", () -> tem(taxa), () -> {
            GameState.mudarDinheiro(-taxa);
            GameState.mudarReputacao(2);
            return "Azazel carimba tudo e sai bufando. (-" + r(taxa) + ", +2 reputação)";
        });
        e.opcao("Esconder o estoque (" + (int) (chance * 100) + "% de chance; se falhar, multa de " + r(multa) + ")", () -> tem(multa), () -> {
            if (GameState.RNG.nextDouble() < chance) return "Azazel revira tudo e não encontra nada. Sai furioso e de mãos abanando. Você economizou " + r(taxa) + "!";
            GameState.mudarDinheiro(-multa);
            GameState.mudarReputacao(-3);
            return "Descobriram o esconderijo! Multa de " + r(multa) + " e -3 reputação.";
        });
        e.opcao("Recusar e discutir (-6 reputação, sem custo)", () -> {
            GameState.mudarReputacao(-6);
            return "Azazel anota seu nome numa lista nada simpática. (-6 reputação)";
        });
        return e;
    }

    private static EventoJogo roubo() {
        EventoJogo e = new EventoJogo("roubo", "Roubo de Estoque", "Belzebu",
            "Durante a madrugada, ladrões invadiram o depósito. Belzebu aparece depois, curioso: \"Que azar... ou será que não?\"");
        e.opcao("Aceitar a perda", () -> aplicarRoubo(false));
        e.opcao("Contratar um caçador de ladrões (R$ 90) e recuperar metade", () -> tem(90), () -> {
            GameState.mudarDinheiro(-90);
            return aplicarRoubo(true);
        });
        return e;
    }

    private static String aplicarRoubo(boolean cacador) {
        List<Produto> com = new ArrayList<>();
        for (Produto p : produtos()) if (p.getQuantidade() > 0) com.add(p);
        if (com.isEmpty()) return "Os ladrões encontraram o depósito vazio e foram embora de mãos abanando.";
        Collections.shuffle(com, GameState.RNG);
        int quantos = GameState.getFuncionarios().contains(Funcionarios.CERBERO) ? 1 : 2;
        StringBuilder sb = new StringBuilder("Desapareceram: ");
        int itens = 0;
        for (int i = 0; i < Math.min(quantos, com.size()); i++) {
            Produto p = com.get(i);
            int q = Math.min(2, p.getQuantidade());
            if (GameState.tem("RIT_1")) q = Math.max(1, q / 2);
            if (cacador) q = q / 2;
            if (q <= 0) continue;
            estoque(p.getId(), -q);
            if (itens > 0) sb.append(", ");
            sb.append(q).append("x ").append(p.getNome());
            itens++;
        }
        if (itens == 0) return "O caçador recuperou tudo antes de sair do beco. Nada foi perdido!";
        return sb.toString() + ".";
    }

    private static EventoJogo festival() {
        String[] cats = {"Armamentos", "Ritual", "Pacto"};
        final String cat = cats[GameState.RNG.nextInt(cats.length)];
        EventoJogo e = new EventoJogo("festival", "Festival do Pecado", "Mamon",
            "O Festival do Pecado começou! Os demônios estão enlouquecidos por produtos de " + cat + ". Mamon esfrega as mãos: \"Hora de lucrar!\"");
        e.opcao("Aproveitar a alta (+20% nos contratos de " + cat + " por 3 contratos)", () -> {
            GameState.ativarFestival(cat, 20, 3);
            return "Contratos com " + cat + " pagam +20% pelos próximos 3 contratos.";
        });
        e.opcao("Patrocinar o festival (R$ 100): +35% e +3 reputação", () -> tem(100), () -> {
            GameState.mudarDinheiro(-100);
            GameState.mudarReputacao(3);
            GameState.ativarFestival(cat, 35, 3);
            return "Seu nome está em todos os cartazes! Contratos com " + cat + " pagam +35% por 3 contratos. (+3 reputação)";
        });
        return e;
    }

    private static EventoJogo promocao() {
        EventoJogo e = new EventoJogo("promocao", "Promoção Infernal", "Mamon",
            "Uma promoção infernal movimenta o mercado: os clientes estão dispostos a oferecer recompensas maiores!");
        e.opcao("Aproveitar (+15% de pagamento por 2 contratos)", () -> {
            GameState.ativarPromocao(15, 2);
            return "Todos os contratos pagam +15% pelos próximos 2 contratos.";
        });
        e.opcao("Divulgar a promoção (R$ 70): +30% e +2 reputação", () -> tem(70), () -> {
            GameState.mudarDinheiro(-70);
            GameState.mudarReputacao(2);
            GameState.ativarPromocao(30, 2);
            return "Cartazes em chamas por toda parte! +30% por 2 contratos. (+2 reputação)";
        });
        return e;
    }

    private static EventoJogo gorjeta() {
        final double v = 30.0 * GameState.getEtapa();
        EventoJogo e = new EventoJogo("gorjeta", "Gorjeta da Corte", "Lilith",
            "Um cortesão satisfeito deixa uma bolsa sobre o balcão: " + r(v) + " de gorjeta, sem explicar por quê.");
        e.opcao("Guardar a gorjeta", () -> {
            GameState.mudarDinheiro(v);
            return "Você guarda " + r(v) + " no caixa.";
        });
        e.opcao("Distribuir entre as almas penadas (+5 reputação)", () -> {
            GameState.mudarReputacao(5);
            return "As almas penadas espalham seu nome pelo Inferno. (+5 reputação)";
        });
        return e;
    }

    private static EventoJogo rumor() {
        EventoJogo e = new EventoJogo("rumor", "Rumores do Inferno", "Belzebu",
            "Corre um rumor pelo Inferno: dizem que o seu mercado serve mercadoria de segunda. Belzebu sorri: \"Rumores... tão baratos de começar, tão caros de parar.\"");
        e.opcao("Pagar por boatos favoráveis (R$ 55, +4 reputação)", () -> tem(55), () -> {
            GameState.mudarDinheiro(-55);
            GameState.mudarReputacao(4);
            return "Os novos boatos são bem mais simpáticos. (+4 reputação)";
        });
        e.opcao("Ignorar o rumor", () -> {
            if (GameState.RNG.nextBoolean()) {
                GameState.mudarReputacao(-2);
                return "O rumor pegou um pouco. (-2 reputação)";
            }
            return "O rumor morreu sozinho. Ninguém lembra.";
        });
        return e;
    }

    private static EventoJogo greve() {
        EventoJogo e = new EventoJogo("greve", "Greve dos Fornecedores", "Mamon",
            "Os fornecedores cruzaram os braços e os preços dispararam. Mamon, claro, vende caro: \"Posso intermediar... por uma comissão.\"");
        e.opcao("Aceitar os preços altos (+45% por 2 contratos)", () -> {
            GameState.ativarGreve(1.45, 2);
            return "Os produtos custam 45% mais nos próximos 2 contratos. Planeje as compras!";
        });
        e.opcao("Pagar propina aos fornecedores (R$ 90)", () -> tem(90), () -> {
            GameState.mudarDinheiro(-90);
            return "Os fornecedores esquecem a greve por um momento. Preços normais.";
        });
        e.opcao("Negociar com Mamon (+20% por 2 contratos, -2 reputação)", () -> {
            GameState.ativarGreve(1.20, 2);
            GameState.mudarReputacao(-2);
            return "Mamon fecha um acordo parcial: preços 20% mais altos por 2 contratos. (-2 reputação)";
        });
        return e;
    }

    private static EventoJogo concorrente() {
        EventoJogo e = new EventoJogo("concorrente", "Um Concorrente Surge", "Belzebu",
            "Um novo mercado, o Bazar do Pecado, abre bem ao lado do seu e começa a disputar clientes. Belzebu observa a briga como quem assiste a teatro.");
        e.opcao("Ignorar (-20% de pagamento por 3 contratos)", () -> {
            GameState.ativarConcorrente(3);
            return "O concorrente leva parte dos clientes. Contratos pagam -20% por 3 contratos.";
        });
        e.opcao("Campanha agressiva (R$ 130): expulsa o concorrente, +3 reputação", () -> tem(130), () -> {
            GameState.mudarDinheiro(-130);
            GameState.mudarReputacao(3);
            return "O Bazar fecha em uma semana. Seu mercado volta a ser o único. (+3 reputação)";
        });
        e.opcao("Sabotar o rival (-10 reputação, sem custo)", () -> {
            GameState.mudarReputacao(-10);
            return "O Bazar pega fogo (literalmente). Ninguém prova nada, mas todos suspeitam. (-10 reputação)";
        });
        return e;
    }

    private static EventoJogo misterioso() {
        List<Produto> raros = new ArrayList<>();
        for (Produto p : produtos()) if ("Lendário".equals(p.getCategoria())) raros.add(p);
        if (raros.isEmpty()) return null;
        Collections.shuffle(raros, GameState.RNG);
        EventoJogo e = new EventoJogo("misterioso", "O Mercador Misterioso", "Lilith",
            "Um mercador encapuzado abre a capa no meio da loja, revelando produtos raros. \"Preço de amigo... só hoje.\"");
        double desc = GameState.tem("RIT_2") ? 0.8 * 0.8 : 0.8;
        for (int i = 0; i < Math.min(2, raros.size()); i++) {
            final Produto p = raros.get(i);
            final double preco = Math.round(p.getPreco() * desc);
            e.opcao("Comprar " + p.getNome() + " (" + r(preco) + ")",
                () -> tem(preco) && p.getQuantidade() < GameState.getCapacidade(),
                () -> {
                    GameState.mudarDinheiro(-preco);
                    estoque(p.getId(), 1);
                    GameState.registrarCompra(1, "Lendário");
                    return "Você adquiriu 1x " + p.getNome() + " por " + r(preco) + ".";
                });
        }
        e.opcao("Recusar", () -> "O mercador some tão rápido quanto apareceu.");
        return e;
    }

    private static EventoJogo ofertaDobro() {
        EventoJogo e = new EventoJogo("oferta_dobro", "A Oferta do Comerciante Misterioso", "Mamon",
            "Um comerciante encapuzado oferece dobrar o seu estoque em troca de 30% dos próximos três lucros. \"Confie em mim\", sussurra. \"Eu sou ótimo em acordos.\"");
        e.opcao("Aceitar: dobro do estoque por 30% dos próximos 3 lucros", () -> {
            multiplicarEstoque(1.0);
            GameState.ativarCompromisso(30, 3);
            GameState.setFlag("pactoMisterioso");
            return "As prateleiras ficam cheias! Mas os próximos 3 contratos pagam 30% a menos. Algo me diz que ele voltará...";
        });
        e.opcao("Contraproposta: +50% de estoque por 15% dos próximos 3 lucros", () -> {
            multiplicarEstoque(0.5);
            GameState.ativarCompromisso(15, 3);
            GameState.setFlag("pactoMisterioso");
            return "O comerciante resmunga, mas aceita. Estoque +50%, e 15% dos próximos 3 lucros serão dele.";
        });
        e.opcao("Recusar", () -> {
            GameState.setFlag("recusouMisterioso");
            return "O comerciante dá de ombros e desaparece. Você nunca saberá o que perdeu.";
        });
        return e;
    }

    private static void multiplicarEstoque(double fator) {
        int cap = GameState.getCapacidade();
        for (Produto p : produtos()) {
            if (p.getQuantidade() <= 0) continue;
            int extra = (int) Math.ceil(p.getQuantidade() * fator);
            extra = Math.min(extra, cap - p.getQuantidade());
            if (extra > 0) estoque(p.getId(), extra);
        }
    }
}
