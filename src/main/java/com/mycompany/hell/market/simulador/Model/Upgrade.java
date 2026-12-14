package com.mycompany.hell.market.simulador.Model;

/** Melhoria permanente do mercado. tipo: LUCRO (%), PACIENCIA (segundos) ou CAPACIDADE (unidades por produto). */
public class Upgrade {
    private final int id;
    private final String nome;
    private final String descricao;
    private final double custo;
    private final String tipo;
    private final double valor;
    private final boolean comprado;

    public Upgrade(int id, String nome, String descricao, double custo, String tipo, double valor, boolean comprado) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.custo = custo;
        this.tipo = tipo;
        this.valor = valor;
        this.comprado = comprado;
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public String getDescricao() { return descricao; }
    public double getCusto() { return custo; }
    public String getTipo() { return tipo; }
    public double getValor() { return valor; }
    public boolean isComprado() { return comprado; }

    public String efeito() {
        switch (tipo) {
            case "PACIENCIA": return "+" + (int) valor + "s no relógio de escolha dos contratos";
            case "CAPACIDADE": return "+" + (int) valor + " de capacidade por produto";
            default: return "+" + (int) valor + "% de lucro nos contratos";
        }
    }
}
