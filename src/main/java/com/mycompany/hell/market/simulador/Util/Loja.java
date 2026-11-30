package com.mycompany.hell.market.simulador.Util;

import com.mycompany.hell.market.simulador.DAO.ProdutoDAO;
import com.mycompany.hell.market.simulador.Model.ItemContrato;
import com.mycompany.hell.market.simulador.Model.Produto;
import com.mycompany.hell.market.simulador.Model.contrato;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Regras de compra de produtos, usadas pela aba Comprar e pela tela de atendimento. */
public class Loja {

    /** Compra qtd unidades do produto. Retorna null se deu certo, ou o texto do erro. */
    public static String comprar(Produto p, int qtd) {
        if (!GameState.isAtivo()) return "Nenhuma jornada ativa.";
        if (qtd <= 0) return "Quantidade inválida.";
        int cap = GameState.getCapacidade();
        if (p.getQuantidade() + qtd > cap) {
            return "As prateleiras só comportam " + cap + " unidades de cada produto. Compre upgrades de prateleira.";
        }
        double custo = p.getPreco() * qtd;
        if (custo > GameState.getDinheiro()) {
            return String.format("Dinheiro insuficiente. Custa R$ %.2f.", custo);
        }
        try {
            new ProdutoDAO().adicionarEstoque(p.getId(), qtd);
            GameState.mudarDinheiro(-custo);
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

    /** Quanto custaria comprar tudo o que falta no estoque para atender o contrato. */
    public static double custoFalta(contrato c, Map<Integer, Produto> mapa) {
        double total = 0;
        for (ItemContrato it : c.getItens()) {
            Produto p = mapa.get(it.getProdutoId());
            int tem = p == null ? 0 : p.getQuantidade();
            int falta = Math.max(0, it.getQuantidade() - tem);
            total += falta * (p == null ? it.getPreco() : p.getPreco());
        }
        return total;
    }
}
