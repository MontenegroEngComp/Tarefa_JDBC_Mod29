package br.com.cmontenegro;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import br.com.cmontenegro.dao.IProdutoDAO;
import br.com.cmontenegro.dao.ProdutoDAO;
import br.com.cmontenegro.domain.Produto;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

public class ProdutoTest {

    private final IProdutoDAO dao = new ProdutoDAO();

    // Apaga todos os registros, para cada teste começar com a tabela vazia.
    // Só pode ser usado em um banco de testes.
    @Before
    public void limparTabela() throws Exception {
        for (Produto produto : dao.buscarTodos()) {
            dao.excluir(produto);
        }
    }

    @Test
    public void cadastrarTest() throws Exception {
        Produto produto = novoProduto("P01", "Teclado", "120.00");
        assertEquals(Integer.valueOf(1), dao.cadastrar(produto));

        Produto produtoBD = dao.buscar("P01");
        assertNotNull(produtoBD);
        assertNotNull(produtoBD.getId());
        assertEquals("P01", produtoBD.getCodigo());
        assertEquals("Teclado", produtoBD.getNome());
        assertEquals(new BigDecimal("120.00"), produtoBD.getValor());
    }

    @Test
    public void buscarInexistenteTest() throws Exception {
        assertNull(dao.buscar("XYZ"));
    }

    @Test
    public void buscarTodosTest() throws Exception {
        dao.cadastrar(novoProduto("P01", "Teclado", "120.00"));
        dao.cadastrar(novoProduto("P02", "Mouse", "59.90"));

        List<Produto> lista = dao.buscarTodos();
        assertEquals(2, lista.size());
        assertEquals("P01", lista.get(0).getCodigo());
        assertEquals("P02", lista.get(1).getCodigo());
    }

    @Test
    public void atualizarTest() throws Exception {
        dao.cadastrar(novoProduto("P01", "Teclado", "120.00"));
        dao.cadastrar(novoProduto("P02", "Mouse", "59.90"));

        // Altera o objeto que veio do banco, porque só ele tem o id.
        Produto produtoBD = dao.buscar("P01");
        produtoBD.setCodigo("P10");
        produtoBD.setNome("Teclado sem fio");
        produtoBD.setValor(new BigDecimal("150.00"));
        assertEquals(Integer.valueOf(1), dao.atualizar(produtoBD));

        assertNull(dao.buscar("P01"));
        Produto atualizado = dao.buscar("P10");
        assertNotNull(atualizado);
        assertEquals(produtoBD.getId(), atualizado.getId());
        assertEquals("Teclado sem fio", atualizado.getNome());
        assertEquals(new BigDecimal("150.00"), atualizado.getValor());
        assertEquals("Mouse", dao.buscar("P02").getNome());
    }

    @Test
    public void excluirTest() throws Exception {
        dao.cadastrar(novoProduto("P01", "Teclado", "120.00"));
        dao.cadastrar(novoProduto("P02", "Mouse", "59.90"));

        assertEquals(Integer.valueOf(1), dao.excluir(dao.buscar("P01")));

        assertNull(dao.buscar("P01"));
        assertNotNull(dao.buscar("P02"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void esperadoErroAoAtualizarSemIdTest() throws Exception {
        dao.atualizar(novoProduto("P01", "Teclado", "120.00"));
    }

    @Test(expected = SQLException.class)
    public void esperadoErroComCodigoRepetidoTest() throws Exception {
        dao.cadastrar(novoProduto("P01", "Teclado", "120.00"));
        dao.cadastrar(novoProduto("P01", "Mouse", "59.90"));
    }

    @Test(expected = SQLException.class)
    public void esperadoErroComValorZeroTest() throws Exception {
        dao.cadastrar(novoProduto("P01", "Teclado", "0.00"));
    }

    private Produto novoProduto(String codigo, String nome, String valor) {
        Produto produto = new Produto();
        produto.setCodigo(codigo);
        produto.setNome(nome);
        produto.setValor(new BigDecimal(valor));
        return produto;
    }
}
