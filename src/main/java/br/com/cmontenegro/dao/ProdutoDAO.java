package br.com.cmontenegro.dao;

import br.com.cmontenegro.dao.jdbc.ConnectionFactory;
import br.com.cmontenegro.domain.Produto;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProdutoDAO implements IProdutoDAO {

    @Override
    public Integer cadastrar(Produto produto) throws Exception {
        Connection connection = null;
        PreparedStatement stm = null;
        try {
            connection = ConnectionFactory.getConnection();
            String sql = "INSERT INTO TB_PRODUTO_2 (ID, CODIGO, NOME, VALOR) VALUES (nextval('SQ_PRODUTO_2'),?,?,?)";
            stm = connection.prepareStatement(sql);
            stm.setString(1, produto.getCodigo());
            stm.setString(2, produto.getNome());
            stm.setBigDecimal(3, produto.getValor());
            return stm.executeUpdate();
        } finally {
            fechar(connection, stm, null);
        }
    }

    @Override
    public Integer atualizar(Produto produto) throws Exception {
        Connection connection = null;
        PreparedStatement stm = null;
        try {
            connection = ConnectionFactory.getConnection();
            String sql = "UPDATE TB_PRODUTO_2 SET CODIGO = ?, NOME = ?, VALOR = ? WHERE ID = ?";
            stm = connection.prepareStatement(sql);
            stm.setString(1, produto.getCodigo());
            stm.setString(2, produto.getNome());
            stm.setBigDecimal(3, produto.getValor());
            stm.setLong(4, produto.getId());
            return stm.executeUpdate();
        } finally {
            fechar(connection, stm, null);
        }
    }

    @Override
    public Produto buscar(String codigo) throws Exception {
        Connection connection = null;
        PreparedStatement stm = null;
        ResultSet rs = null;
        try {
            connection = ConnectionFactory.getConnection();
            String sql = "SELECT * FROM TB_PRODUTO_2 WHERE CODIGO = ?";
            stm = connection.prepareStatement(sql);
            stm.setString(1, codigo);
            rs = stm.executeQuery();
            return rs.next() ? montarProduto(rs) : null;
        } finally {
            fechar(connection, stm, rs);
        }
    }

    @Override
    public List<Produto> buscarTodos() throws Exception {
        Connection connection = null;
        PreparedStatement stm = null;
        ResultSet rs = null;
        List<Produto> lista = new ArrayList<>();
        try {
            connection = ConnectionFactory.getConnection();
            String sql = "SELECT * FROM TB_PRODUTO_2 ORDER BY ID";
            stm = connection.prepareStatement(sql);
            rs = stm.executeQuery();
            while (rs.next()) {
                lista.add(montarProduto(rs));
            }
            return lista;
        } finally {
            fechar(connection, stm, rs);
        }
    }

    @Override
    public Integer excluir(Produto produto) throws Exception {
        Connection connection = null;
        PreparedStatement stm = null;
        try {
            connection = ConnectionFactory.getConnection();
            String sql = "DELETE FROM TB_PRODUTO_2 WHERE CODIGO = ?";
            stm = connection.prepareStatement(sql);
            stm.setString(1, produto.getCodigo());
            return stm.executeUpdate();
        } finally {
            fechar(connection, stm, null);
        }
    }

    private Produto montarProduto(ResultSet rs) throws SQLException {
        Produto produto = new Produto();
        produto.setId(rs.getLong("ID"));
        produto.setCodigo(rs.getString("CODIGO"));
        produto.setNome(rs.getString("NOME"));
        produto.setValor(rs.getBigDecimal("VALOR"));
        return produto;
    }

    // Fecha na ordem inversa da abertura, mesmo quando a operação falhou.
    private void fechar(Connection connection, PreparedStatement stm, ResultSet rs) throws SQLException {
        if (rs != null && !rs.isClosed()) {
            rs.close();
        }
        if (stm != null && !stm.isClosed()) {
            stm.close();
        }
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }
}
