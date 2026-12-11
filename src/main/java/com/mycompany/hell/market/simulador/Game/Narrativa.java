package com.mycompany.hell.market.simulador.Game;

import com.mycompany.hell.market.simulador.Util.GameState;
import java.util.ArrayList;
import java.util.List;

/** Textos da história: introdução, primeiro diálogo, mudança de etapa e chefes. */
public class Narrativa {

    /** Cena de introdução: fundo (arquivo em images/), personagem opcional (retrato), título e texto curto. */
    public static class CenaIntro {
        public final String fundo, personagem, titulo, texto;
        CenaIntro(String fundo, String personagem, String titulo, String texto) {
            this.fundo = fundo; this.personagem = personagem; this.titulo = titulo; this.texto = texto;
        }
    }

    public static List<CenaIntro> introducao() {
        List<CenaIntro> l = new ArrayList<>();
        l.add(new CenaIntro("images/intro_01_morte.png", null, "O Fim",
            "Tudo escureceu. Quando você abriu os olhos, o ar cheirava a enxofre e o chão estava quente demais para ser um sonho.\n\nVocê estava morto."));
        l.add(new CenaIntro("images/intro_02_inferno.png", null, "O Inferno",
            "O Inferno não era o caos que você imaginava. Havia ruas, lojas, mercados, comerciantes e fornecedores.\n\nE demônios. Muitos demônios, todos com vontade de comprar."));
        l.add(new CenaIntro("images/intro_03_crise.png", null, "A Crise",
            "Mas o comércio infernal passava por uma crise: prateleiras vazias, preços descontrolados e clientes furiosos.\n\nLúcifer, entediado, tomou uma decisão inédita: permitir que algumas almas administrassem estabelecimentos."));
        l.add(new CenaIntro("images/intro_04_proposta.png", "Belzebu", "A Proposta",
            "Um demônio misterioso se aproximou, sorrindo demais.\n\n\"Gostaria de abrir o seu próprio mercado, alma? Tenho um contrato... perfeito para você.\""));
        l.add(new CenaIntro("images/intro_05_contrato.png", null, "O Contrato",
            "Você aceitou. Um pergaminho brilhou em suas mãos.\n\nDesenvolver o mercado, conquistar reputação, ganhar dinheiro, cumprir contratos... e, quem sabe, conquistar a sua liberdade."));
        l.add(new CenaIntro("images/intro_06_letra_miuda.png", null, "A Letra Miúda",
            "A tinta ainda estava quente quando você percebeu: não havia cláusula de saída. Só uma dívida e um nome.\n\nO seu."));
        return l;
    }

    /** Diálogos logo depois da criação do personagem. */
    public static List<Cena> primeiroDialogo() {
        String n = GameState.getNome();
        List<Cena> l = new ArrayList<>();
        l.add(new Cena("Belzebu", "Bem-vindo ao negócio",
            "Muito bem, " + n + ". Eis o seu mercado: pequeno, empoeirado e... seu. Eu chamo isso de potencial."));
        l.add(new Cena("Belzebu", "A dívida",
            "Os pergaminhos custaram caro. Você me deve R$ " + (int) GameState.DIVIDA_INICIAL
            + ". Pague quando puder... mas eu vou cobrar de vez em quando. Educadamente."));
        l.add(new Cena("Belzebu", "Como funciona",
            "Os demônios pedem produtos por contrato. Entregue a tempo, ganhe dinheiro e reputação. Falhe, e eles me contam tudo. Ah, e Lúcifer observa. Sempre."));
        return l;
    }

    public static String nomeEtapa(int etapa) {
        switch (etapa) {
            case 1: return "Pequeno Comerciante";
            case 2: return "Comerciante Reconhecido";
            case 3: return "Magnata Infernal";
            case 4: return "Senhor do Comércio";
            default: return "Desafio de Lúcifer";
        }
    }

    /** Cena exibida quando o jogador entra em uma nova etapa. */
    public static Cena novaEtapa(int etapa) {
        String n = GameState.getNome();
        switch (etapa) {
            case 2: return new Cena("Mamon", "Etapa 2: " + nomeEtapa(2),
                "Seu nome já circula pelos corredores do Inferno, " + n + ". Clientes mais exigentes virão... e pagam melhor. Ganhou 1 ponto de habilidade!");
            case 3: return new Cena("Lilith", "Etapa 3: " + nomeEtapa(3),
                "Agora você joga entre os grandes, " + n + ". Os pedidos ficam mais caros, os prazos mais curtos... e os segredos, mais valiosos. Ganhou 1 ponto de habilidade!");
            case 4: return new Cena("Leviatã", "Etapa 4: " + nomeEtapa(4),
                "Poucos chegam até aqui, " + n + ". Os Lendários agora estão ao seu alcance. Não os desperdice. Ganhou 1 ponto de habilidade!");
            case 5: return new Cena("Lúcifer", "Etapa 5: " + nomeEtapa(5),
                "Você me divertiu, " + n + ". Chegou a hora do último contrato. Prepare o estoque, o dinheiro e... as suas alianças. Ganhou 1 ponto de habilidade!");
            default: return new Cena("Belzebu", nomeEtapa(1), "Tudo começa pequeno.");
        }
    }

    /** Fala extra de abertura dos chefes intermediários e do chefe final (além da fala normal do pedido). */
    public static String introChefe(String demonio, boolean chefeFinal) {
        if (chefeFinal) return "O CHEFE FINAL chegou. Lúcifer exige tudo de uma vez, e não aceita atrasos.";
        return "CHEFE INTERMEDIÁRIO! " + demonio + " testa se você merece avançar de etapa. Pedido grande, prazo curto.";
    }
}
