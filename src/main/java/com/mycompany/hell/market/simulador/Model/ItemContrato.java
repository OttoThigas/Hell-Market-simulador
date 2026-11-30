package com.mycompany.hell.market.simulador.Model;

/** Um produto pedido por um contrato (ex.: 2x Tridente). */
public class ItemContrato {
    private final int produtoId;
    private final String produtoNome;
    private final int quantidade;
    private final double preco;

    public ItemContrato(int produtoId, String produtoNome, int quantidade, double preco) {
        this.produtoId = produtoId;
        this.produtoNome = produtoNome;
        this.quantidade = quantidade;
        this.preco = preco;
    }

    public int getProdutoId() { return produtoId; }
    public String getProdutoNome() { return produtoNome; }
    public int getQuantidade() { return quantidade; }
    public double getPreco() { return preco; }
}
