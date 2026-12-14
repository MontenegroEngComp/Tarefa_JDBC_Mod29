package br.com.cmontenegro;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import br.com.cmontenegro.dao.ClienteDAO;
import br.com.cmontenegro.dao.IClienteDAO;
import br.com.cmontenegro.domain.Cliente;
import java.sql.SQLException;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

public class ClienteTest {

    private final IClienteDAO dao = new ClienteDAO();

    // Apaga todos os registros, para cada teste começar com a tabela vazia.
    // Só pode ser usado em um banco de testes.
    @Before
    public void limparTabela() throws Exception {
        for (Cliente cliente : dao.buscarTodos()) {
            dao.excluir(cliente);
        }
    }

    @Test
    public void cadastrarTest() throws Exception {
        Cliente cliente = novoCliente("01", "Ana Souza");
        assertEquals(Integer.valueOf(1), dao.cadastrar(cliente));

        Cliente clienteBD = dao.buscar("01");
        assertNotNull(clienteBD);
        assertNotNull(clienteBD.getId());
        assertEquals("01", clienteBD.getCodigo());
        assertEquals("Ana Souza", clienteBD.getNome());
    }

    @Test
    public void buscarInexistenteTest() throws Exception {
        assertNull(dao.buscar("XYZ"));
    }

    @Test
    public void buscarTodosTest() throws Exception {
        dao.cadastrar(novoCliente("01", "Ana Souza"));
        dao.cadastrar(novoCliente("02", "Bruno Lima"));

        List<Cliente> lista = dao.buscarTodos();
        assertEquals(2, lista.size());
        assertEquals("01", lista.get(0).getCodigo());
        assertEquals("02", lista.get(1).getCodigo());
    }

    @Test
    public void atualizarTest() throws Exception {
        dao.cadastrar(novoCliente("10", "Ana Souza"));
        dao.cadastrar(novoCliente("11", "Bruno Lima"));

        // Altera o objeto que veio do banco, porque só ele tem o id.
        Cliente clienteBD = dao.buscar("10");
        clienteBD.setCodigo("20");
        clienteBD.setNome("Ana Maria Souza");
        assertEquals(Integer.valueOf(1), dao.atualizar(clienteBD));

        assertNull(dao.buscar("10"));
        Cliente atualizado = dao.buscar("20");
        assertNotNull(atualizado);
        assertEquals(clienteBD.getId(), atualizado.getId());
        assertEquals("Ana Maria Souza", atualizado.getNome());
        assertEquals("Bruno Lima", dao.buscar("11").getNome());
    }

    @Test
    public void excluirTest() throws Exception {
        dao.cadastrar(novoCliente("01", "Ana Souza"));
        dao.cadastrar(novoCliente("02", "Bruno Lima"));

        assertEquals(Integer.valueOf(1), dao.excluir(dao.buscar("01")));

        assertNull(dao.buscar("01"));
        assertNotNull(dao.buscar("02"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void esperadoErroAoAtualizarSemIdTest() throws Exception {
        dao.atualizar(novoCliente("01", "Ana Souza"));
    }

    @Test(expected = SQLException.class)
    public void esperadoErroComCodigoRepetidoTest() throws Exception {
        dao.cadastrar(novoCliente("01", "Ana Souza"));
        dao.cadastrar(novoCliente("01", "Bruno Lima"));
    }

    // O PreparedStatement trata o apóstrofo como parte do texto, e não como parte do SQL.
    @Test
    public void cadastrarNomeComAcentoEApostrofoTest() throws Exception {
        dao.cadastrar(novoCliente("01", "Antônia D'Ávila"));

        assertEquals("Antônia D'Ávila", dao.buscar("01").getNome());
    }

    private Cliente novoCliente(String codigo, String nome) {
        Cliente cliente = new Cliente();
        cliente.setCodigo(codigo);
        cliente.setNome(nome);
        return cliente;
    }
}
