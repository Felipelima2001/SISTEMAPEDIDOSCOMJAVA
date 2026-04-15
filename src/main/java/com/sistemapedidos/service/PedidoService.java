package com.sistemapedidos.service;

import com.sistemapedidos.exception.BusinessException;
import com.sistemapedidos.model.ItemPedido;
import com.sistemapedidos.model.Pedido;
import com.sistemapedidos.model.PedidoStatus;
import com.sistemapedidos.model.Produto;
import com.sistemapedidos.repository.ItemPedidoRepository;
import com.sistemapedidos.repository.PedidoRepository;
import com.sistemapedidos.repository.ProdutoRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ItemPedidoRepository itemPedidoRepository;
    private final ProdutoRepository produtoRepository;

    public PedidoService(PedidoRepository pedidoRepository,
                         ItemPedidoRepository itemPedidoRepository,
                         ProdutoRepository produtoRepository) {
        this.pedidoRepository = pedidoRepository;
        this.itemPedidoRepository = itemPedidoRepository;
        this.produtoRepository = produtoRepository;
    }

    public List<Pedido> listarTodos() {
        return pedidoRepository.findAll();
    }

    public Pedido buscarPorId(Long id) {
        Pedido pedido = pedidoRepository.findById(id);
        if (pedido == null) {
            throw new BusinessException("Pedido não encontrado com id: " + id);
        }
        return pedido;
    }

    public Pedido criar(Pedido pedido) {
        validarPedidoComItens(pedido);
        validarItensDoPedido(pedido);
        pedido.setStatus(PedidoStatus.CRIADO);
        if (pedido.getDataCriacao() == null) {
            pedido.setDataCriacao(LocalDateTime.now());
        }
        pedido.recalculateTotal();
        Pedido pedidoSalvo = pedidoRepository.save(pedido);
        salvarItensDoPedido(pedidoSalvo);
        pedidoSalvo.setItens(itemPedidoRepository.findByPedidoId(pedidoSalvo.getId()));
        pedidoSalvo.recalculateTotal();
        return pedidoSalvo;
    }

    public Pedido atualizar(Long id, Pedido pedidoAtualizado) {
        Pedido pedidoExistente = buscarPorId(id);
        if (pedidoAtualizado.getItens() == null || pedidoAtualizado.getItens().isEmpty()) {
            throw new BusinessException("Pedido deve conter ao menos um item para atualização.");
        }
        validarItensDoPedido(pedidoAtualizado);
        pedidoExistente.setCliente(pedidoAtualizado.getCliente());
        pedidoExistente.setEnderecoEntrega(pedidoAtualizado.getEnderecoEntrega());
        pedidoExistente.setStatus(pedidoAtualizado.getStatus() != null ? pedidoAtualizado.getStatus() : pedidoExistente.getStatus());
        pedidoExistente.setItens(pedidoAtualizado.getItens());
        pedidoExistente.recalculateTotal();
        itemPedidoRepository.deleteByPedidoId(pedidoExistente.getId());
        salvarItensDoPedido(pedidoExistente);
        pedidoRepository.update(pedidoExistente);
        pedidoExistente.setItens(itemPedidoRepository.findByPedidoId(pedidoExistente.getId()));
        pedidoExistente.recalculateTotal();
        return pedidoExistente;
    }

    public void remover(Long id) {
        buscarPorId(id);
        itemPedidoRepository.deleteByPedidoId(id);
        pedidoRepository.deleteById(id);
    }

    public Pedido aprovarPagamento(Long pedidoId) {
        Pedido pedido = buscarPorId(pedidoId);
        if (pedido.getStatus() != PedidoStatus.CRIADO) {
            throw new BusinessException("Pagamento só pode ser aprovado para pedidos no status CRIADO.");
        }
        pedido.setStatus(PedidoStatus.PAGO);
        pedidoRepository.update(pedido);
        return pedido;
    }

    public Pedido enviarPedido(Long pedidoId) {
        Pedido pedido = buscarPorId(pedidoId);
        if (pedido.getStatus() != PedidoStatus.PAGO) {
            throw new BusinessException("Pedido só pode ser enviado após pagamento.");
        }
        pedido.setStatus(PedidoStatus.ENVIADO);
        pedidoRepository.update(pedido);
        return pedido;
    }

    public Pedido entregarPedido(Long pedidoId) {
        Pedido pedido = buscarPorId(pedidoId);
        if (pedido.getStatus() != PedidoStatus.ENVIADO) {
            throw new BusinessException("Pedido só pode ser entregue após envio.");
        }
        pedido.setStatus(PedidoStatus.ENTREGUE);
        pedidoRepository.update(pedido);
        return pedido;
    }

    private void validarPedidoComItens(Pedido pedido) {
        if (pedido == null || pedido.getItens() == null || pedido.getItens().isEmpty()) {
            throw new BusinessException("Pedido deve conter pelo menos um item.");
        }
    }

    private void validarItensDoPedido(Pedido pedido) {
        pedido.getItens().forEach(item -> {
            if (item.getProduto() == null || item.getProduto().getId() == null) {
                throw new BusinessException("Cada item de pedido deve referenciar um produto válido.");
            }
            Produto produto = produtoRepository.findById(item.getProduto().getId());
            if (produto == null) {
                throw new BusinessException("Produto não encontrado para item: " + item.getProduto().getId());
            }
            if (item.getQuantidade() == null || item.getQuantidade() <= 0) {
                throw new BusinessException("Quantidade do item deve ser maior que zero.");
            }
            item.setProduto(produto);
            item.setPrecoUnitario(produto.getPreco());
            item.recalculateSubtotal();
        });
    }

    private void salvarItensDoPedido(Pedido pedido) {
        pedido.getItens().forEach(item -> {
            item.setPedido(pedido);
            item.setPrecoUnitario(item.getProduto().getPreco());
            item.recalculateSubtotal();
            itemPedidoRepository.save(item);
        });
    }
}
