package com.sistemapedidos.repository;

import com.sistemapedidos.exception.RepositoryException;
import com.sistemapedidos.model.ItemPedido;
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
public class ItemPedidoRepository {

    private final DataSource dataSource;
    private final Map<Long, ItemPedido> cache = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    public ItemPedidoRepository(@Autowired(required = false) DataSource dataSource) {
        this.dataSource = dataSource;
    }

    private boolean jdbcEnabled() {
        return this.dataSource != null;
    }

    public ItemPedido save(ItemPedido itemPedido) {
        if (jdbcEnabled()) {
            String sql = "INSERT INTO item_pedido (pedido_id, produto_id, quantidade, preco_unitario, subtotal) VALUES (?, ?, ?, ?, ?)";
            try (Connection connection = dataSource.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                statement.setLong(1, itemPedido.getPedido().getId());
                statement.setLong(2, itemPedido.getProduto().getId());
                statement.setInt(3, itemPedido.getQuantidade());
                statement.setBigDecimal(4, itemPedido.getPrecoUnitario());
                statement.setBigDecimal(5, itemPedido.getSubtotal());
                int affectedRows = statement.executeUpdate();
                if (affectedRows == 0) {
                    throw new RepositoryException("Falha ao inserir item de pedido, nenhuma linha afetada.");
                }
                try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        itemPedido.setId(generatedKeys.getLong(1));
                    }
                }
                return itemPedido;
            } catch (SQLException e) {
                throw new RepositoryException("Erro ao salvar item de pedido.", e);
            }
        }
        long id = sequence.incrementAndGet();
        itemPedido.setId(id);
        cache.put(id, itemPedido);
        return itemPedido;
    }

    public ItemPedido findById(Long id) {
        if (jdbcEnabled()) {
            String sql = "SELECT i.id, i.pedido_id, i.produto_id, i.quantidade, i.preco_unitario, i.subtotal, " +
                    "p.nome, p.descricao, p.preco " +
                    "FROM item_pedido i " +
                    "JOIN produto p ON i.produto_id = p.id " +
                    "WHERE i.id = ?";
            try (Connection connection = dataSource.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setLong(1, id);
                try (ResultSet resultSet = statement.executeQuery()) {
                    return resultSet.next() ? mapRow(resultSet, resultSet.getLong("pedido_id")) : null;
                }
            } catch (SQLException e) {
                throw new RepositoryException("Erro ao buscar item de pedido por id.", e);
            }
        }
        return cache.get(id);
    }

    public List<ItemPedido> findByPedidoId(Long pedidoId) {
        if (jdbcEnabled()) {
            String sql = "SELECT i.id, i.pedido_id, i.produto_id, i.quantidade, i.preco_unitario, i.subtotal, " +
                    "p.nome, p.descricao, p.preco " +
                    "FROM item_pedido i " +
                    "JOIN produto p ON i.produto_id = p.id " +
                    "WHERE i.pedido_id = ? ORDER BY i.id";
            List<ItemPedido> itens = new ArrayList<>();
            try (Connection connection = dataSource.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setLong(1, pedidoId);
                try (ResultSet resultSet = statement.executeQuery()) {
                    while (resultSet.next()) {
                        itens.add(mapRow(resultSet, pedidoId));
                    }
                }
                return itens;
            } catch (SQLException e) {
                throw new RepositoryException("Erro ao buscar itens de pedido.", e);
            }
        }
        List<ItemPedido> itens = new ArrayList<>();
        for (ItemPedido item : cache.values()) {
            if (item.getPedido() != null && item.getPedido().getId() != null && item.getPedido().getId().equals(pedidoId)) {
                itens.add(item);
            }
        }
        return itens;
    }

    public void update(ItemPedido itemPedido) {
        if (jdbcEnabled()) {
            String sql = "UPDATE item_pedido SET pedido_id = ?, produto_id = ?, quantidade = ?, preco_unitario = ?, subtotal = ? WHERE id = ?";
            try (Connection connection = dataSource.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setLong(1, itemPedido.getPedido().getId());
                statement.setLong(2, itemPedido.getProduto().getId());
                statement.setInt(3, itemPedido.getQuantidade());
                statement.setBigDecimal(4, itemPedido.getPrecoUnitario());
                statement.setBigDecimal(5, itemPedido.getSubtotal());
                statement.setLong(6, itemPedido.getId());
                int affectedRows = statement.executeUpdate();
                if (affectedRows == 0) {
                    throw new RepositoryException("Item de pedido não encontrado para atualização: " + itemPedido.getId());
                }
            } catch (SQLException e) {
                throw new RepositoryException("Erro ao atualizar item de pedido.", e);
            }
            return;
        }
        if (!cache.containsKey(itemPedido.getId())) {
            throw new RepositoryException("Item de pedido não encontrado para atualização: " + itemPedido.getId());
        }
        cache.put(itemPedido.getId(), itemPedido);
    }

    public void deleteById(Long id) {
        if (jdbcEnabled()) {
            String sql = "DELETE FROM item_pedido WHERE id = ?";
            try (Connection connection = dataSource.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setLong(1, id);
                statement.executeUpdate();
            } catch (SQLException e) {
                throw new RepositoryException("Erro ao excluir item de pedido.", e);
            }
            return;
        }
        cache.remove(id);
    }

    public void deleteByPedidoId(Long pedidoId) {
        if (jdbcEnabled()) {
            String sql = "DELETE FROM item_pedido WHERE pedido_id = ?";
            try (Connection connection = dataSource.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setLong(1, pedidoId);
                statement.executeUpdate();
            } catch (SQLException e) {
                throw new RepositoryException("Erro ao excluir itens do pedido.", e);
            }
            return;
        }
        cache.values().removeIf(item -> item.getPedido() != null && item.getPedido().getId() != null && item.getPedido().getId().equals(pedidoId));
    }

    private ItemPedido mapRow(ResultSet resultSet, Long pedidoId) throws SQLException {
        Produto produto = new Produto();
        produto.setId(resultSet.getLong("produto_id"));
        produto.setNome(resultSet.getString("nome"));
        produto.setDescricao(resultSet.getString("descricao"));
        produto.setPreco(resultSet.getBigDecimal("preco"));

        ItemPedido itemPedido = new ItemPedido();
        itemPedido.setId(resultSet.getLong("id"));
        itemPedido.setPedido(new com.sistemapedidos.model.Pedido());
        itemPedido.getPedido().setId(pedidoId);
        itemPedido.setProduto(produto);
        itemPedido.setQuantidade(resultSet.getInt("quantidade"));
        itemPedido.setPrecoUnitario(resultSet.getBigDecimal("preco_unitario"));
        itemPedido.setSubtotal(resultSet.getBigDecimal("subtotal"));
        return itemPedido;
    }
}
