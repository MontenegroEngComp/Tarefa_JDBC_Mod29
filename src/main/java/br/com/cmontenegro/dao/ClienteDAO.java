package br.com.cmontenegro.dao;

import br.com.cmontenegro.dao.jdbc.ConnectionFactory;
import br.com.cmontenegro.domain.Cliente;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO implements IClienteDAO {

    @Override
    public Integer cadastrar(Cliente cliente) throws Exception {
        String sql = "INSERT INTO TB_CLIENTE_2 (ID, CODIGO, NOME) VALUES (nextval('SQ_CLIENTE_2'),?,?)";
        try (Connection connection = ConnectionFactory.getConnection();
                PreparedStatement stm = connection.prepareStatement(sql)) {
            stm.setString(1, cliente.getCodigo());
            stm.setString(2, cliente.getNome());
            return stm.executeUpdate();
        }
    }

    @Override
    public Integer atualizar(Cliente cliente) throws Exception {
        if (cliente.getId() == null) {
            throw new IllegalArgumentException("Para atualizar, use o cliente que veio do banco, com o id");
        }
        String sql = "UPDATE TB_CLIENTE_2 SET NOME = ?, CODIGO = ? WHERE ID = ?";
        try (Connection connection = ConnectionFactory.getConnection();
                PreparedStatement stm = connection.prepareStatement(sql)) {
            stm.setString(1, cliente.getNome());
            stm.setString(2, cliente.getCodigo());
            stm.setLong(3, cliente.getId());
            return stm.executeUpdate();
        }
    }

    @Override
    public Cliente buscar(String codigo) throws Exception {
        String sql = "SELECT * FROM TB_CLIENTE_2 WHERE CODIGO = ?";
        try (Connection connection = ConnectionFactory.getConnection();
                PreparedStatement stm = connection.prepareStatement(sql)) {
            stm.setString(1, codigo);
            try (ResultSet rs = stm.executeQuery()) {
                return rs.next() ? montarCliente(rs) : null;
            }
        }
    }

    @Override
    public List<Cliente> buscarTodos() throws Exception {
        String sql = "SELECT * FROM TB_CLIENTE_2 ORDER BY ID";
        List<Cliente> lista = new ArrayList<>();
        try (Connection connection = ConnectionFactory.getConnection();
                PreparedStatement stm = connection.prepareStatement(sql);
                ResultSet rs = stm.executeQuery()) {
            while (rs.next()) {
                lista.add(montarCliente(rs));
            }
            return lista;
        }
    }

    @Override
    public Integer excluir(Cliente cliente) throws Exception {
        String sql = "DELETE FROM TB_CLIENTE_2 WHERE CODIGO = ?";
        try (Connection connection = ConnectionFactory.getConnection();
                PreparedStatement stm = connection.prepareStatement(sql)) {
            stm.setString(1, cliente.getCodigo());
            return stm.executeUpdate();
        }
    }

    private Cliente montarCliente(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente();
        cliente.setId(rs.getLong("ID"));
        cliente.setCodigo(rs.getString("CODIGO"));
        cliente.setNome(rs.getString("NOME"));
        return cliente;
    }
}
