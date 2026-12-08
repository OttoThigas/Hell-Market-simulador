package com.mycompany.hell.market.simulador.Model;

import java.util.ArrayList;
import java.util.List;

/**
 * Contrato de um demônio. Contratos do banco têm id &gt; 0; contratos especiais criados durante a
 * partida (ofertas de Lilith, etc.) têm id negativo e dificuldade "Especial".
 */
public class contrato {
    private int id;
    private String demonio;
    private String descricao;
    private double recompensa;
    private String dificuldade;
    private boolean concluido;
    private double bonusRecompensa; // % de lucro permanente que o contrato dá
    private int grupo;              // contratos do mesmo grupo = mesmo nível (escolhe um)
    private List<ItemContrato> itens = new ArrayList<>();

    public contrato(int id, String demonio, String descricao, double recompensa, String dificuldade,
                    boolean concluido, double bonusRecompensa, int grupo, List<ItemContrato> itens) {
        this.id = id;
        this.demonio = demonio;
        this.descricao = descricao;
        this.recompensa = recompensa;
        this.dificuldade = dificuldade;
        this.concluido = concluido;
        this.bonusRecompensa = bonusRecompensa;
        this.grupo = grupo;
        if (itens != null) this.itens = itens;
    }

    public int getId() { return id; }
    public String getDemonio() { return demonio; }
    public String getDescricao() { return descricao; }
    public double getRecompensa() { return recompensa; }
    public String getDificuldade() { return dificuldade; }
    public boolean isConcluido() { return concluido; }
    public double getBonusRecompensa() { return bonusRecompensa; }
    public int getGrupo() { return grupo; }
    public List<ItemContrato> getItens() { return itens; }

    /** Lúcifer é o chefe final. */
    public boolean isChefe() {
        String d = demonio == null ? "" : demonio.toLowerCase();
        return d.contains("lucifer") || d.contains("lúcifer");
    }

    /** Chefe intermediário (fim de cada etapa). */
    public boolean isChefeMenor() {
        return dificuldade != null && dificuldade.toLowerCase().startsWith("chefe menor");
    }

    /** Contrato especial criado durante a partida (não existe no banco). */
    public boolean isEspecial() {
        return id < 0 || "Especial".equalsIgnoreCase(dificuldade);
    }

    public boolean temCategoria(String categoria) {
        for (ItemContrato it : itens) {
            if (it.getCategoria().equalsIgnoreCase(categoria)) return true;
        }
        return false;
    }

    /** Ex.: "2x Tridente de Ferro Infernal, 1x Água do Mal" */
    public String resumoItens() {
        if (itens.isEmpty()) return "nada";
        StringBuilder sb = new StringBuilder();
        for (ItemContrato it : itens) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(it.getQuantidade()).append("x ").append(it.getProdutoNome());
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        return "contrato{" + "id=" + id + ", demonio=" + demonio + ", descricao=" + descricao + ", recompensa=" + recompensa + ", dificuldade=" + dificuldade + ", concluido=" + concluido + '}';
    }
}
