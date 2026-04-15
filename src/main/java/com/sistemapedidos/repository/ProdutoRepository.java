package com.sistemapedidos.repository;

import com.sistemapedidos.exception.RepositoryException;
import com.sistemapedidos.model.Produto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class ProdutoRepository {

    private final DataSource dataSource;
    private final Map<Long, Produto> cache = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    public ProdutoRepository(@Autowired(required = false) DataSource dataSource) {
        this.dataSource = dataSource;
    }

    private boolean jdbcEnabled() {
        return this.dataSource != null;
    }

    public Produto save(Produto produto) {
        if (jdbcEnabled()) {
            String sql = "INSERT INTO produto (nome, descricao, preco) VALUES (?, ?, ?)";
            try (Connection connection = dataSource.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                statement.setString(1, produto.getNome());
                statement.setString(2, produto.getDescricao());
                statement.setBigDecimal(3, produto.getPreco());
                int affectedRows = statement.executeUpdate();
                if (affectedRows == 0) {
                    throw new RepositoryException("Falha ao inserir produto, nenhuma linha afetada.");
                }
                try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        produto.setId(generatedKeys.getLong(1));
                    }
                }
                return produto;
            } catch (SQLException e) {
                throw new RepositoryException("Erro ao salvar produto.", e);
            }
        }

        long id = sequence.incrementAndGet();
        produto.setId(id);
        cache.put(id, produto);
        return produto;
    }

    public Produto findById(Long id) {
        if (jdbcEnabled()) {
            String sql = "SELECT id, nome, descricao, preco FROM produto WHERE id = ?";
            try (Connection connection = dataSource.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setLong(1, id);
                try (ResultSet resultSet = statement.executeQuery()) {
                    return resultSet.next() ? mapRow(resultSet) : null;
                }
            } catch (SQLException e) {
                throw new RepositoryException("Erro ao buscar produto por id.", e);
            }
        }
        return cache.get(id);
    }

    public List<Produto> findAll() {
        if (jdbcEnabled()) {
            String sql = "SELECT id, nome, descricao, preco FROM produto ORDER BY nome";
            List<Produto> produtos = new ArrayList<>();
            try (Connection connection = dataSource.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    produtos.add(mapRow(resultSet));
                }
                return produtos;
            } catch (SQLException e) {
                throw new RepositoryException("Erro ao listar produtos.", e);
            }
        }
        return new ArrayList<>(cache.values());
    }

    public void update(Produto produto) {
        if (jdbcEnabled()) {
            String sql = "UPDATE produto SET nome = ?, descricao = ?, preco = ? WHERE id = ?";
            try (Connection connection = dataSource.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, produto.getNome());
                statement.setString(2, produto.getDescricao());
                statement.setBigDecimal(3, produto.getPreco());
                statement.setLong(4, produto.getId());
                int affectedRows = statement.executeUpdate();
                if (affectedRows == 0) {
                    throw new RepositoryException("Produto não encontrado para atualização: " + produto.getId());
                }
            } catch (SQLException e) {
                throw new RepositoryException("Erro ao atualizar produto.", e);
            }
            return;
        }

        if (!cache.containsKey(produto.getId())) {
            throw new RepositoryException("Produto não encontrado para atualização: " + produto.getId());
        }
        cache.put(produto.getId(), produto);
    }

    public void deleteById(Long id) {
        if (jdbcEnabled()) {
            String sql = "DELETE FROM produto WHERE id = ?";
            try (Connection connection = dataSource.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setLong(1, id);
                statement.executeUpdate();
            } catch (SQLException e) {
                throw new RepositoryException("Erro ao excluir produto.", e);
            }
            return;
        }
        cache.remove(id);
    }

    private Produto mapRow(ResultSet resultSet) throws SQLException {
        Produto produto = new Produto();
        produto.setId(resultSet.getLong("id"));
        produto.setNome(resultSet.getString("nome"));
        produto.setDescricao(resultSet.getString("descricao"));
        produto.setPreco(resultSet.getBigDecimal("preco"));
        return produto;
    }
}
