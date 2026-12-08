package com.mycompany.hell.market.simulador.Util;

import com.mycompany.hell.market.simulador.DAO.ProdutoDAO;
import com.mycompany.hell.market.simulador.Game.Fornecedores;
import com.mycompany.hell.market.simulador.Model.ItemContrato;
import com.mycompany.hell.market.simulador.Model.Produto;
import com.mycompany.hell.market.simulador.Model.contrato;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Regras de compra de produtos, usadas pela aba Loja e pela tela de atendimento. */
public class Loja {

    /** Preço de 1 unidade agora (fornecedor mais barato liberado + efeitos), ou -1 se ninguém vende. */
    public static double preco(Produto p) { return Fornecedores.precoUnitario(p, true); }

    /** Compra qtd unidades do produto. Retorna null se deu certo, ou o texto do erro. */
    public static String comprar(Produto p, int qtd) {
        if (!GameState.isAtivo()) return "Nenhuma jornada ativa.";
        if (qtd <= 0) return "Quantidade inválida.";
        double unit = preco(p);
        if (unit < 0) return "Nenhum fornecedor liberado vende " + p.getNome() + " ainda. Ganhe reputação ou avance de etapa.";
        int cap = GameState.getCapacidade();
        if (p.getQuantidade() + qtd > cap) {
            return "As prateleiras só comportam " + cap + " unidades de cada produto. Compre upgrades, expanda o mercado ou contrate ajuda.";
        }
        double custo = unit * qtd;
        if (custo > GameState.getDinheiro()) {
            return String.format("Dinheiro insuficiente. Custa R$ %.0f.", custo);
        }
        try {
            new ProdutoDAO().adicionarEstoque(p.getId(), qtd);
            GameState.mudarDinheiro(-custo);
            GameState.registrarCompra(qtd, p.getCategoria());
            return null;
        } catch (Exception e) {
            return "Erro ao comprar: " + e.getMessage();
        }
    }

    public static Map<Integer, Produto> mapa(List<Produto> produtos) {
        Map<Integer, Produto> m = new HashMap<>();
        for (Produto p : produtos) m.put(p.getId(), p);
        return m;
    }

    /** Quanto custaria comprar tudo o que falta no estoque (sem contar efeitos temporários, para ser justo). */
    public static double custoFalta(contrato c, Map<Integer, Produto> mapa) {
        double total = 0;
        for (ItemContrato it : c.getItens()) {
            Produto p = mapa.get(it.getProdutoId());
            int tem = p == null ? 0 : p.getQuantidade();
            int falta = Math.max(0, it.getQuantidade() - tem);
            double unit = it.getPreco();
            if (p != null) {
                double u = Fornecedores.precoUnitario(p, false);
                unit = u < 0 ? p.getPreco() * 1.1 : u;
            }
            total += falta * unit;
        }
        return total;
    }
}
