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
        String sql = "INSERT INTO TB_PRODUTO_2 (ID, CODIGO, NOME, VALOR) VALUES (nextval('SQ_PRODUTO_2'),?,?,?)";
        try (Connection connection = ConnectionFactory.getConnection();
                PreparedStatement stm = connection.prepareStatement(sql)) {
            stm.setString(1, produto.getCodigo());
            stm.setString(2, produto.getNome());
            stm.setBigDecimal(3, produto.getValor());
            return stm.executeUpdate();
        }
    }

    @Override
    public Integer atualizar(Produto produto) throws Exception {
        if (produto.getId() == null) {
            throw new IllegalArgumentException("Para atualizar, use o produto que veio do banco, com o id");
        }
        String sql = "UPDATE TB_PRODUTO_2 SET CODIGO = ?, NOME = ?, VALOR = ? WHERE ID = ?";
        try (Connection connection = ConnectionFactory.getConnection();
                PreparedStatement stm = connection.prepareStatement(sql)) {
            stm.setString(1, produto.getCodigo());
            stm.setString(2, produto.getNome());
            stm.setBigDecimal(3, produto.getValor());
            stm.setLong(4, produto.getId());
            return stm.executeUpdate();
        }
    }

    @Override
    public Produto buscar(String codigo) throws Exception {
        String sql = "SELECT * FROM TB_PRODUTO_2 WHERE CODIGO = ?";
        try (Connection connection = ConnectionFactory.getConnection();
                PreparedStatement stm = connection.prepareStatement(sql)) {
            stm.setString(1, codigo);
            try (ResultSet rs = stm.executeQuery()) {
                return rs.next() ? montarProduto(rs) : null;
            }
        }
    }

    @Override
    public List<Produto> buscarTodos() throws Exception {
        String sql = "SELECT * FROM TB_PRODUTO_2 ORDER BY ID";
        List<Produto> lista = new ArrayList<>();
        try (Connection connection = ConnectionFactory.getConnection();
                PreparedStatement stm = connection.prepareStatement(sql);
                ResultSet rs = stm.executeQuery()) {
            while (rs.next()) {
                lista.add(montarProduto(rs));
            }
            return lista;
        }
    }

    @Override
    public Integer excluir(Produto produto) throws Exception {
        String sql = "DELETE FROM TB_PRODUTO_2 WHERE CODIGO = ?";
        try (Connection connection = ConnectionFactory.getConnection();
                PreparedStatement stm = connection.prepareStatement(sql)) {
            stm.setString(1, produto.getCodigo());
            return stm.executeUpdate();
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
}
