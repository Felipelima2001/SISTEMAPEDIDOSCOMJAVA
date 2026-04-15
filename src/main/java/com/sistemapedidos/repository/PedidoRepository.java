package com.sistemapedidos.repository;

import com.sistemapedidos.exception.RepositoryException;
import com.sistemapedidos.model.Pedido;
import com.sistemapedidos.model.PedidoStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class PedidoRepository {

    private final DataSource dataSource;
    private final ItemPedidoRepository itemPedidoRepository;
    private final Map<Long, Pedido> cache = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    public PedidoRepository(@Autowired(required = false) DataSource dataSource,
                            ItemPedidoRepository itemPedidoRepository) {
        this.dataSource = dataSource;
        this.itemPedidoRepository = itemPedidoRepository;
    }

    private boolean jdbcEnabled() {
        return this.dataSource != null;
    }

    public Pedido save(Pedido pedido) {
        if (jdbcEnabled()) {
            String sql = "INSERT INTO pedido (cliente, endereco_entrega, data_criacao, status, total) VALUES (?, ?, ?, ?, ?)";
            try (Connection connection = dataSource.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                statement.setString(1, pedido.getCliente());
                statement.setString(2, pedido.getEnderecoEntrega());
                statement.setTimestamp(3, Timestamp.valueOf(pedido.getDataCriacao()));
                statement.setString(4, pedido.getStatus().name());
                statement.setBigDecimal(5, pedido.getTotal());
                int affectedRows = statement.executeUpdate();
                if (affectedRows == 0) {
                    throw new RepositoryException("Falha ao inserir pedido, nenhuma linha afetada.");
                }
                try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        pedido.setId(generatedKeys.getLong(1));
                    }
                }
                return pedido;
            } catch (SQLException e) {
                throw new RepositoryException("Erro ao salvar pedido.", e);
            }
        }
        long id = sequence.incrementAndGet();
        pedido.setId(id);
        cache.put(id, pedido);
        return pedido;
    }

    public Pedido findById(Long id) {
        if (jdbcEnabled()) {
            String sql = "SELECT id, cliente, endereco_entrega, data_criacao, status, total FROM pedido WHERE id = ?";
            try (Connection connection = dataSource.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setLong(1, id);
                try (ResultSet resultSet = statement.executeQuery()) {
                    if (resultSet.next()) {
                        Pedido pedido = mapRow(resultSet);
                        pedido.setItens(itemPedidoRepository.findByPedidoId(id));
                        return pedido;
                    }
                    return null;
                }
            } catch (SQLException e) {
                throw new RepositoryException("Erro ao buscar pedido por id.", e);
            }
        }
        Pedido pedido = cache.get(id);
        if (pedido != null) {
            pedido.setItens(itemPedidoRepository.findByPedidoId(id));
        }
        return pedido;
    }

    public List<Pedido> findAll() {
        if (jdbcEnabled()) {
            String sql = "SELECT id, cliente, endereco_entrega, data_criacao, status, total FROM pedido ORDER BY data_criacao DESC";
            List<Pedido> pedidos = new ArrayList<>();
            try (Connection connection = dataSource.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Pedido pedido = mapRow(resultSet);
                    pedido.setItens(itemPedidoRepository.findByPedidoId(pedido.getId()));
                    pedidos.add(pedido);
                }
                return pedidos;
            } catch (SQLException e) {
                throw new RepositoryException("Erro ao listar pedidos.", e);
            }
        }
        List<Pedido> pedidos = new ArrayList<>();
        for (Pedido pedido : cache.values()) {
            Pedido pedidoComItens = pedido;
            pedidoComItens.setItens(itemPedidoRepository.findByPedidoId(pedido.getId()));
            pedidos.add(pedidoComItens);
        }
        return pedidos;
    }

    public void update(Pedido pedido) {
        if (jdbcEnabled()) {
            String sql = "UPDATE pedido SET cliente = ?, endereco_entrega = ?, status = ?, total = ? WHERE id = ?";
            try (Connection connection = dataSource.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, pedido.getCliente());
                statement.setString(2, pedido.getEnderecoEntrega());
                statement.setString(3, pedido.getStatus().name());
                statement.setBigDecimal(4, pedido.getTotal());
                statement.setLong(5, pedido.getId());
                int affectedRows = statement.executeUpdate();
                if (affectedRows == 0) {
                    throw new RepositoryException("Pedido não encontrado para atualização: " + pedido.getId());
                }
            } catch (SQLException e) {
                throw new RepositoryException("Erro ao atualizar pedido.", e);
            }
            return;
        }
        if (!cache.containsKey(pedido.getId())) {
            throw new RepositoryException("Pedido não encontrado para atualização: " + pedido.getId());
        }
        cache.put(pedido.getId(), pedido);
    }

    public void deleteById(Long id) {
        if (jdbcEnabled()) {
            String sql = "DELETE FROM pedido WHERE id = ?";
            try (Connection connection = dataSource.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setLong(1, id);
                statement.executeUpdate();
            } catch (SQLException e) {
                throw new RepositoryException("Erro ao excluir pedido.", e);
            }
            return;
        }
        cache.remove(id);
    }

    private Pedido mapRow(ResultSet resultSet) throws SQLException {
        Pedido pedido = new Pedido();
        pedido.setId(resultSet.getLong("id"));
        pedido.setCliente(resultSet.getString("cliente"));
        pedido.setEnderecoEntrega(resultSet.getString("endereco_entrega"));
        pedido.setDataCriacao(resultSet.getTimestamp("data_criacao").toLocalDateTime());
        pedido.setStatus(PedidoStatus.fromString(resultSet.getString("status")));
        pedido.setTotal(resultSet.getBigDecimal("total"));
        return pedido;
    }
}
