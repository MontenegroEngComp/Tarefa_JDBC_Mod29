package br.com.cmontenegro.dao;

import br.com.cmontenegro.domain.Cliente;

public interface IClienteDAO {

    Integer cadastrar(Cliente cliente) throws Exception;

    Cliente buscar(String codigo) throws Exception;

    Integer excluir(Cliente cliente) throws Exception;
}
