package com.mycompany.hell.market.simulador.Model;

/**
 *
 * @author aluno
 */
public class contrato {
    private int id;
    private String demonio;
    private String descricao;
    private double recompensa;
    private String dificuldade;
    private boolean concluido;
    // Novos campos para o jogo funcionar
    private int produtoId;
    private String produtoNome;
    private int quantidade;
    private double bonusRecompensa;
    private int grupo;

    public contrato(int id, String demonio, String descricao, double recompensa, String dificuldade, boolean concluido) {
        this(id, demonio, descricao, recompensa, dificuldade, concluido, 0, null, 1, 0, 0);
    }

    public contrato(int id, String demonio, String descricao, double recompensa, String dificuldade, boolean concluido,
                    int produtoId, String produtoNome, int quantidade, double bonusRecompensa, int grupo) {
        this.id = id;
        this.demonio = demonio;
        this.descricao = descricao;
        this.recompensa = recompensa;
        this.dificuldade = dificuldade;
        this.concluido = concluido;
        this.produtoId = produtoId;
        this.produtoNome = produtoNome;
        this.quantidade = quantidade;
        this.bonusRecompensa = bonusRecompensa;
        this.grupo = grupo;
    }

    public int getId() { return id; }
    public String getDemonio() { return demonio; }
    public String getDescricao() { return descricao; }
    public double getRecompensa() { return recompensa; }
    public String getDificuldade() { return dificuldade; }
    public boolean isConcluido() { return concluido; }
    public int getProdutoId() { return produtoId; }
    public String getProdutoNome() { return produtoNome; }
    public int getQuantidade() { return quantidade; }
    public double getBonusRecompensa() { return bonusRecompensa; }
    public int getGrupo() { return grupo; }

    /** Lúcifer é o chefe final. */
    public boolean isChefe() {
        String d = demonio == null ? "" : demonio.toLowerCase();
        return d.contains("lucifer") || d.contains("lúcifer");
    }

    @Override
    public String toString() {
        return "contrato{" + "id=" + id + ", demonio=" + demonio + ", descricao=" + descricao + ", recompensa=" + recompensa + ", dificuldade=" + dificuldade + ", concluido=" + concluido + '}';
    }
}
