package com.sistemapedidos.controller;

import com.sistemapedidos.model.Pedido;
import com.sistemapedidos.service.PedidoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pagamento")
public class PagamentoController {

    private final PedidoService pedidoService;

    public PagamentoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @PostMapping("/aprovar/{pedidoId}")
    public ResponseEntity<Pedido> aprovarPagamento(@PathVariable Long pedidoId) {
        Pedido pedido = pedidoService.aprovarPagamento(pedidoId);
        return ResponseEntity.ok(pedido);
    }
}
