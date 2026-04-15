package com.sistemapedidos.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidade de domínio que representa um pedido realizado pelo cliente.
 */
public class Pedido {

    private Long id;
    private String cliente;
    private String enderecoEntrega;
    private LocalDateTime dataCriacao;
    private PedidoStatus status;
    private List<ItemPedido> itens;
    private BigDecimal total;

    public Pedido() {
        this.itens = new ArrayList<>();
        this.total = BigDecimal.ZERO;
        this.status = PedidoStatus.CRIADO;
        this.dataCriacao = LocalDateTime.now();
    }

    public Pedido(Long id, String cliente, String enderecoEntrega, LocalDateTime dataCriacao,
                  PedidoStatus status, List<ItemPedido> itens, BigDecimal total) {
        this.id = id;
        this.cliente = cliente;
        this.enderecoEntrega = enderecoEntrega;
        this.dataCriacao = dataCriacao;
        this.status = status;
        this.itens = itens != null ? itens : new ArrayList<>();
        this.total = total != null ? total : BigDecimal.ZERO;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCliente() {
        return cliente;
    }

    public void setCliente(String cliente) {
        this.cliente = cliente;
    }

    public String getEnderecoEntrega() {
        return enderecoEntrega;
    }

    public void setEnderecoEntrega(String enderecoEntrega) {
        this.enderecoEntrega = enderecoEntrega;
    }

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(LocalDateTime dataCriacao) {
        this.dataCriacao = dataCriacao;
    }

    public PedidoStatus getStatus() {
        return status;
    }

    public void setStatus(PedidoStatus status) {
        this.status = status;
    }

    public List<ItemPedido> getItens() {
        return itens;
    }

    public void setItens(List<ItemPedido> itens) {
        this.itens = itens != null ? itens : new ArrayList<>();
        recalculateTotal();
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    /**
     * Recalcula o total do pedido com base nos subtotais dos itens.
     */
    public void recalculateTotal() {
        this.total = itens.stream()
                .map(ItemPedido::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Adiciona um item ao pedido e atualiza o total.
     */
    public void adicionarItem(ItemPedido item) {
        if (item != null) {
            this.itens.add(item);
            recalculateTotal();
        }
    }
}
