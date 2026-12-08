package com.mycompany.hell.market.simulador.Model;

/** Um produto pedido por um contrato (ex.: 2x Tridente). */
public class ItemContrato {
    private final int produtoId;
    private final String produtoNome;
    private final int quantidade;
    private final double preco;
    private final String categoria;

    public ItemContrato(int produtoId, String produtoNome, int quantidade, double preco) {
        this(produtoId, produtoNome, quantidade, preco, "");
    }

    public ItemContrato(int produtoId, String produtoNome, int quantidade, double preco, String categoria) {
        this.produtoId = produtoId;
        this.produtoNome = produtoNome;
        this.quantidade = quantidade;
        this.preco = preco;
        this.categoria = categoria == null ? "" : categoria;
    }

    public int getProdutoId() { return produtoId; }
    public String getProdutoNome() { return produtoNome; }
    public int getQuantidade() { return quantidade; }
    public double getPreco() { return preco; }
    public String getCategoria() { return categoria; }
}
