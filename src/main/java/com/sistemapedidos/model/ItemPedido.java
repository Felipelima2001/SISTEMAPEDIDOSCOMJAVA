package com.sistemapedidos.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.math.BigDecimal;

/**
 * Entidade que representa um item de um pedido individual.
 */
public class ItemPedido {

    private Long id;
    @JsonIgnore
    private Pedido pedido;
    private Produto produto;
    private Integer quantidade;
    private BigDecimal precoUnitario;
    private BigDecimal subtotal;

    public ItemPedido() {
        this.quantidade = 0;
        this.precoUnitario = BigDecimal.ZERO;
        this.subtotal = BigDecimal.ZERO;
    }

    public ItemPedido(Long id, Pedido pedido, Produto produto, Integer quantidade, BigDecimal precoUnitario) {
        this.id = id;
        this.pedido = pedido;
        this.produto = produto;
        this.quantidade = quantidade != null ? quantidade : 0;
        this.precoUnitario = precoUnitario != null ? precoUnitario : BigDecimal.ZERO;
        calculateSubtotal();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Pedido getPedido() {
        return pedido;
    }

    public void setPedido(Pedido pedido) {
        this.pedido = pedido;
    }

    public Produto getProduto() {
        return produto;
    }

    public void setProduto(Produto produto) {
        this.produto = produto;
        if (produto != null && this.precoUnitario == null) {
            this.precoUnitario = produto.getPreco();
        }
        calculateSubtotal();
    }

    public Integer getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade != null ? quantidade : 0;
        calculateSubtotal();
    }

    public BigDecimal getPrecoUnitario() {
        return precoUnitario;
    }

    public void setPrecoUnitario(BigDecimal precoUnitario) {
        this.precoUnitario = precoUnitario != null ? precoUnitario : BigDecimal.ZERO;
        calculateSubtotal();
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void recalculateSubtotal() {
        if (produto != null && produto.getPreco() != null) {
            this.precoUnitario = produto.getPreco();
        }
        if (this.precoUnitario == null) {
            this.precoUnitario = BigDecimal.ZERO;
        }
        int qtd = this.quantidade != null ? this.quantidade : 0;
        this.subtotal = this.precoUnitario.multiply(BigDecimal.valueOf(qtd));
    }
}
