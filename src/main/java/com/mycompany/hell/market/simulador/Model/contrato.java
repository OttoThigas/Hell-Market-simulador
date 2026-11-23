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

    public contrato(int id, String demonio, String descricao, double recompensa, String dificuldade, boolean concluido) {
        this.id = id;
        this.demonio = demonio;
        this.descricao = descricao;
        this.recompensa = recompensa;
        this.dificuldade = dificuldade;
        this.concluido = concluido;
    }

    public int getId() {
        return id;
    }

    public String getDemonio() {
        return demonio;
    }

    public String getDescricao() {
        return descricao;
    }

    public double getRecompensa() {
        return recompensa;
    }

    public String getDificuldade() {
        return dificuldade;
    }

    public boolean isConcluido() {
        return concluido;
    }

    @Override
    public String toString() {
        return "contrato{" + "id=" + id + ", demonio=" + demonio + ", descricao=" + descricao + ", recompensa=" + recompensa + ", dificuldade=" + dificuldade + ", concluido=" + concluido + '}';
    }
    
}
