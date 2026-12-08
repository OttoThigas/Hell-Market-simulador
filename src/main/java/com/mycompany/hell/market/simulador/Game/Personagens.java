package com.mycompany.hell.market.simulador.Game;

import com.mycompany.hell.market.simulador.Util.GameState;
import com.mycompany.hell.market.simulador.Util.Texto;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/** Personalidade e falas dos demônios. Use fala(nome, situacao). "{jogador}" vira o nome do mercador. */
public class Personagens {
    private static final Random RNG = new Random();

    public enum Situacao {
        PRIMEIRO_ENCONTRO, PEDIDO_ACEITO, PEDIDO_ENTREGUE, PEDIDO_ATRASADO, CONTRATO_RECUSADO, EVENTO_ESPECIAL
    }

    public static class Perfil {
        public final String chave, nome, titulo, personalidade, corPele, corAcento;
        private final Map<Situacao, String[]> falas = new EnumMap<>(Situacao.class);

        Perfil(String chave, String nome, String titulo, String personalidade, String corPele, String corAcento) {
            this.chave = chave; this.nome = nome; this.titulo = titulo; this.personalidade = personalidade;
            this.corPele = corPele; this.corAcento = corAcento;
        }

        Perfil f(Situacao s, String... linhas) { falas.put(s, linhas); return this; }

        String sortear(Situacao s) {
            String[] v = falas.get(s);
            if (v == null || v.length == 0) return null;
            return v[RNG.nextInt(v.length)];
        }
    }

    private static final Map<String, Perfil> MAPA = new HashMap<>();

    private static void reg(Perfil p, String... aliases) {
        MAPA.put(p.chave, p);
        for (String a : aliases) MAPA.put(a, p);
    }

    static {
        reg(new Perfil("belzebu", "Belzebu", "O Senhor das Moscas", "Manipulador e misterioso", "#6b3a5a", "#9a9a2a")
            .f(Situacao.PRIMEIRO_ENCONTRO,
                "Ah, {jogador}... eu estava esperando por você. Sorria, estamos fechando um ótimo negócio. Para mim, é claro.",
                "Não precisa me agradecer pelo contrato. Ainda não. Agradeça quando entender as letras miúdas.")
            .f(Situacao.PEDIDO_ACEITO,
                "Veja como é fácil agradar um amigo. Traga o que pedi, {jogador}, e seremos sócios... de certa forma.",
                "Tudo tem seu preço, querido. O meu é pequeno, quase simpático.")
            .f(Situacao.PEDIDO_ENTREGUE,
                "Perfeito. Quase me esqueci de que você me deve. Quase.",
                "Você aprende rápido, {jogador}. Isso me agrada... e me preocupa.")
            .f(Situacao.PEDIDO_ATRASADO,
                "Tsc, tsc... Esperei tanto que as moscas dormiram. Isso vai constar nos meus registros.",
                "Atrasos são pequenas dívidas. E eu coleciono dívidas.")
            .f(Situacao.CONTRATO_RECUSADO,
                "Preferiu outro cliente? Compreensível. Eu não esqueço, mas compreendo.",
                "Recusar-me é uma escolha. Só não espere que eu a esqueça.")
            .f(Situacao.EVENTO_ESPECIAL,
                "Ouvi rumores, {jogador}. No meu reino, rumores valem mais que ouro."));

        reg(new Perfil("azazel", "Azazel", "O Fiscal Implacável", "Impaciente e exigente", "#a02a1a", "#c8c8c8")
            .f(Situacao.PRIMEIRO_ENCONTRO,
                "Você é o novo mercador? Espero que seja mais rápido que o anterior. Ele virou tapete.")
            .f(Situacao.PEDIDO_ACEITO,
                "Sem enrolação, {jogador}! Cada segundo que passa, eu perco a vontade de ser gentil.",
                "Rápido! Meu exército não espera, e eu espero menos ainda.")
            .f(Situacao.PEDIDO_ENTREGUE,
                "Finalmente. Não foi bonito, mas foi feito. Pode ir.",
                "Hmpf. Dentro do prazo... por pouco.")
            .f(Situacao.PEDIDO_ATRASADO,
                "CHEGA! Minha paciência acabou. Isso é inaceitável!",
                "Cada minuto de atraso é uma ofensa. Eu conto todos.")
            .f(Situacao.CONTRATO_RECUSADO,
                "Então eu não era bom o bastante? Vou lembrar disso na próxima inspeção.")
            .f(Situacao.EVENTO_ESPECIAL,
                "Fiscalizar é meu esporte favorito, {jogador}. E você é um adversário interessante."));

        reg(new Perfil("mamon", "Mammon", "O Príncipe da Ganância", "Ganancioso, só pensa em dinheiro", "#b03a1a", "#ffd24a")
            .f(Situacao.PRIMEIRO_ENCONTRO,
                "Ora, ora, um mercador novo! Quanto você cobra? Espero que muito pouco. Eu cobro muito.")
            .f(Situacao.PEDIDO_ACEITO,
                "Ouro, ouro, ouro... digo, olá! Entregue meu pedido e eu faço você prosperar.",
                "Negócio é negócio, {jogador}. Principalmente quando o lucro é meu.")
            .f(Situacao.PEDIDO_ENTREGUE,
                "Hehe, que belo negócio! Quase tão bom quanto o lucro que fiz.",
                "Cada moeda no lugar certo. Você tem futuro, {jogador}.")
            .f(Situacao.PEDIDO_ATRASADO,
                "Tempo é dinheiro, {jogador}, e você acabou de me custar uma fortuna!")
            .f(Situacao.CONTRATO_RECUSADO,
                "Recusou o meu ouro? Ninguém recusa o meu ouro... exceto os tolos.")
            .f(Situacao.EVENTO_ESPECIAL,
                "Farejei lucro por aqui... e você, querido, tem cheiro de investimento."),
            "mammon");

        reg(new Perfil("lilith", "Lilith", "A Dama dos Segredos", "Misteriosa, oferece negócios especiais", "#7a2a6a", "#e0a0ff")
            .f(Situacao.PRIMEIRO_ENCONTRO,
                "Shhh... não precisa dizer nada, {jogador}. Eu sei o que você deseja. Todos sabem, no fundo.")
            .f(Situacao.PEDIDO_ACEITO,
                "Um pedido delicado, para um mercador delicado. Não me decepcione.",
                "Cuide bem do que é meu, {jogador}. Eu cuido bem de quem cuida.")
            .f(Situacao.PEDIDO_ENTREGUE,
                "Exatamente como sonhei. Guarde meu nome, ele pode valer mais do que ouro.",
                "Delicioso. Voltarei com algo... mais interessante.")
            .f(Situacao.PEDIDO_ATRASADO,
                "Esperar me entedia... e quando me entedio, as coisas ficam perigosas.")
            .f(Situacao.CONTRATO_RECUSADO,
                "Tudo bem. As portas que se fecham também guardam segredos.")
            .f(Situacao.EVENTO_ESPECIAL,
                "Tenho um negócio especial para você... daqueles que não se pedem em voz alta."));

        reg(new Perfil("leviata", "Leviatã", "O Soberano dos Abismos", "Orgulhoso e extremamente exigente", "#1a5a6a", "#9ad0e0")
            .f(Situacao.PRIMEIRO_ENCONTRO,
                "Eu sou Leviatã, soberano dos abismos. Poucos mortais merecem meu olhar. Não desperdice o seu momento.")
            .f(Situacao.PEDIDO_ACEITO,
                "Qualidade impecável. Qualquer falha será considerada um insulto à minha linhagem.",
                "Entregue a perfeição, mortal. Nada menos.")
            .f(Situacao.PEDIDO_ENTREGUE,
                "Aceitável... Para um mortal, é impressionante. Não se acostume.",
                "Hmm. Você me poupou de uma decepção. Raro.")
            .f(Situacao.PEDIDO_ATRASADO,
                "Você ousa me fazer esperar? Um insulto desse tamanho exige reparação!")
            .f(Situacao.CONTRATO_RECUSADO,
                "Preferiu outro a mim? Que audácia. Lembrarei do seu nome.")
            .f(Situacao.EVENTO_ESPECIAL,
                "Reconheço poucos como dignos. Mostre-me que é um deles."),
            "leviatan");

        reg(new Perfil("lucifer", "Lúcifer", "Senhor do Inferno", "Autoridade máxima e chefe final", "#c01818", "#ffd24a")
            .f(Situacao.PRIMEIRO_ENCONTRO,
                "Então você é o mercador que meu criado tanto elogiou. Não me decepcione, {jogador}. Eu me entedio com facilidade.")
            .f(Situacao.PEDIDO_ACEITO,
                "Eu sou Lúcifer. Seu mercadinho só continua de pé se você me entregar tudo o que eu pedi. Não existe recusa, mortal.")
            .f(Situacao.PEDIDO_ENTREGUE,
                "Interessante... Você realmente cumpriu. Há muito tempo ninguém me surpreende.")
            .f(Situacao.PEDIDO_ATRASADO,
                "Minha paciência é eterna... até o instante em que deixa de ser.")
            .f(Situacao.CONTRATO_RECUSADO,
                "Ninguém recusa Lúcifer. Ninguém.")
            .f(Situacao.EVENTO_ESPECIAL,
                "O Inferno inteiro observa você, {jogador}."));
    }

    private static final String[][] GEN_PELE = {{"#a03020", "#c0c0c0"}, {"#5a3a7a", "#e0c070"}, {"#2a6a4a", "#d0d0a0"}, {"#8a4a1a", "#ffb060"}};

    /** Perfil do demônio; para quem não tem perfil próprio cria um genérico (soberbo, brutal ou sarcástico). */
    public static Perfil de(String nome) {
        String chave = Texto.slug(nome);
        Perfil p = MAPA.get(chave);
        if (p != null) return p;
        int h = Math.abs(chave.hashCode());
        String[] cores = GEN_PELE[h % GEN_PELE.length];
        int estilo = h % 3;
        Perfil g;
        if (estilo == 0) {
            g = new Perfil(chave, nome, "Nobre do Inferno", "Soberbo e elegante", cores[0], cores[1])
                .f(Situacao.PRIMEIRO_ENCONTRO, "Sou " + nome + ". Um mortal comerciando no Inferno... que ideia deliciosamente absurda.")
                .f(Situacao.PEDIDO_ACEITO, "Espero elegância na entrega, {jogador}. Detesto improviso.", "Faça direito e serei generoso. Faça errado e serei memorável.")
                .f(Situacao.PEDIDO_ENTREGUE, "Muito bem. Você tem estilo, para um mortal.")
                .f(Situacao.PEDIDO_ATRASADO, "Que deselegante. Esperei demais.")
                .f(Situacao.CONTRATO_RECUSADO, "Uma pena. Eu teria sido um ótimo cliente.")
                .f(Situacao.EVENTO_ESPECIAL, "Algo interessante acontece em seu mercado, {jogador}.");
        } else if (estilo == 1) {
            g = new Perfil(chave, nome, "Brutamontes Infernal", "Brutal e direto", cores[0], cores[1])
                .f(Situacao.PRIMEIRO_ENCONTRO, nome + " quer comprar. Você vender. Simples.")
                .f(Situacao.PEDIDO_ACEITO, "Traz logo, {jogador}! Eu não gosta de esperar!", "Eu quer isso. Agora. Rápido.")
                .f(Situacao.PEDIDO_ENTREGUE, "Bom! Eu gostou! Você pode viver.")
                .f(Situacao.PEDIDO_ATRASADO, "DEMOROU! Eu cansa! Eu vai embora!")
                .f(Situacao.CONTRATO_RECUSADO, "Você não gosta de " + nome + "? Eu lembra.")
                .f(Situacao.EVENTO_ESPECIAL, "Tem confusão no mercado! Eu gosta de confusão.");
        } else {
            g = new Perfil(chave, nome, "Cliente Sarcástico", "Sarcástico e debochado", cores[0], cores[1])
                .f(Situacao.PRIMEIRO_ENCONTRO, "Então você é o mercador? Esperava alguém... mais morto.")
                .f(Situacao.PEDIDO_ACEITO, "Ah, que eficiência! Vamos ver quanto tempo dura.", "Trouxe o pedido ou só o seu charme, {jogador}?")
                .f(Situacao.PEDIDO_ENTREGUE, "Olha só, funciona! Anote aí: um milagre.")
                .f(Situacao.PEDIDO_ATRASADO, "Estou envelhecendo aqui. E olha que sou eterno.")
                .f(Situacao.CONTRATO_RECUSADO, "Ah, ficou com o outro cliente? Que surpresa, que susto, que tédio.")
                .f(Situacao.EVENTO_ESPECIAL, "Ouvi dizer que o seu mercado está animado, {jogador}.");
        }
        MAPA.put(chave, g);
        return g;
    }

    public static String fala(String demonio, Situacao s) {
        Perfil p = de(demonio);
        String t = p.sortear(s);
        if (t == null) t = "...";
        return t.replace("{jogador}", GameState.getNome());
    }
}
