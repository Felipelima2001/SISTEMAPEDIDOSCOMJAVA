package com.sistemapedidos.service;

import com.sistemapedidos.exception.BusinessException;
import com.sistemapedidos.model.Produto;
import com.sistemapedidos.repository.ProdutoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProdutoService {

    private final ProdutoRepository produtoRepository;

    public ProdutoService(ProdutoRepository produtoRepository) {
        this.produtoRepository = produtoRepository;
    }

    public List<Produto> listarTodos() {
        return produtoRepository.findAll();
    }

    public Produto buscarPorId(Long id) {
        Produto produto = produtoRepository.findById(id);
        if (produto == null) {
            throw new BusinessException("Produto não encontrado com id: " + id);
        }
        return produto;
    }

    public Produto criar(Produto produto) {
        validarProduto(produto);
        return produtoRepository.save(produto);
    }

    public Produto atualizar(Long id, Produto produtoAtualizado) {
        Produto existente = buscarPorId(id);
        existente.setNome(produtoAtualizado.getNome());
        existente.setDescricao(produtoAtualizado.getDescricao());
        existente.setPreco(produtoAtualizado.getPreco());
        validarProduto(existente);
        produtoRepository.update(existente);
        return existente;
    }

    public void remover(Long id) {
        buscarPorId(id);
        produtoRepository.deleteById(id);
    }

    private void validarProduto(Produto produto) {
        if (produto == null) {
            throw new BusinessException("Produto não pode ser nulo.");
        }
        if (produto.getNome() == null || produto.getNome().isBlank()) {
            throw new BusinessException("Nome do produto é obrigatório.");
        }
        if (produto.getPreco() == null || produto.getPreco().doubleValue() < 0) {
            throw new BusinessException("Preço do produto deve ser maior ou igual a zero.");
        }
    }
}
