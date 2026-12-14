package br.com.cmontenegro;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import br.com.cmontenegro.dao.ClienteDAO;
import br.com.cmontenegro.dao.IClienteDAO;
import br.com.cmontenegro.domain.Cliente;
import org.junit.Test;

public class ClienteTest {

    private final IClienteDAO dao = new ClienteDAO();

    @Test
    public void cadastrarTest() throws Exception {
        Cliente cliente = novoCliente("01", "Ana Souza");
        assertEquals(Integer.valueOf(1), dao.cadastrar(cliente));

        Cliente clienteBD = dao.buscar("01");
        assertNotNull(clienteBD);
        assertNotNull(clienteBD.getId());
        assertEquals("01", clienteBD.getCodigo());
        assertEquals("Ana Souza", clienteBD.getNome());

        assertEquals(Integer.valueOf(1), dao.excluir(clienteBD));
        assertNull(dao.buscar("01"));
    }

    @Test
    public void buscarInexistenteTest() throws Exception {
        assertNull(dao.buscar("XYZ"));
    }

    private Cliente novoCliente(String codigo, String nome) {
        Cliente cliente = new Cliente();
        cliente.setCodigo(codigo);
        cliente.setNome(nome);
        return cliente;
    }
}
