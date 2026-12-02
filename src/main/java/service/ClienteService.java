package service;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import dao.BancoDados;
import dao.ClienteDAO;
import dto.ClienteDTO;

public class ClienteService {

    public void cadastrar(ClienteDTO cliente) throws SQLException, IOException {
        try {
            validarCamposObrigatorios(cliente);

            Connection conn = BancoDados.conectar();
            ClienteDAO dao = new ClienteDAO(conn);

            if (dao.buscarPorCpf(cliente.getCpf()) != null) {
                throw new IllegalArgumentException("Já existe um cliente cadastrado com este CPF.");
            }

            dao.cadastrar(cliente);
            LogService.registrar("CADASTRO", "CLIENTE", String.valueOf(cliente.getCodigo()),
                "SUCESSO", "Cliente cadastrado: " + cliente.getNomeCompleto());
        } catch (Exception e) {
            LogService.registrarErro("CADASTRO", "CLIENTE", "N/A", e);
            throw e;
        } finally {
            BancoDados.desconectar();
        }
    }

    public ClienteDTO buscarPorCodigo(int codigo) throws SQLException, IOException {
        try {
            Connection conn = BancoDados.conectar();
            ClienteDAO dao = new ClienteDAO(conn);
            return dao.buscarPorCodigo(codigo);
        } finally {
            BancoDados.desconectar();
        }
    }

    public ClienteDTO buscarPorCpf(String cpf) throws SQLException, IOException {
        if (cpf == null || cpf.trim().isEmpty()) {
            throw new IllegalArgumentException("Informe um CPF para busca.");
        }
        try {
            Connection conn = BancoDados.conectar();
            ClienteDAO dao = new ClienteDAO(conn);
            return dao.buscarPorCpf(cpf.trim());
        } finally {
            BancoDados.desconectar();
        }
    }

    public List<ClienteDTO> buscarTodos() throws SQLException, IOException {
        try {
            Connection conn = BancoDados.conectar();
            ClienteDAO dao = new ClienteDAO(conn);
            return dao.buscarTodos();
        } finally {
            BancoDados.desconectar();
        }
    }

    public void atualizar(ClienteDTO cliente) throws SQLException, IOException {
        try {
            if (cliente.getCodigo() <= 0) {
                throw new IllegalArgumentException("Informe um código de cliente válido para atualização.");
            }
            validarCamposObrigatorios(cliente);

            Connection conn = BancoDados.conectar();
            ClienteDAO dao = new ClienteDAO(conn);

            if (dao.buscarPorCodigo(cliente.getCodigo()) == null) {
                throw new IllegalArgumentException("Cliente não encontrado para atualização.");
            }

            ClienteDTO existente = dao.buscarPorCpf(cliente.getCpf());
            if (existente != null && existente.getCodigo() != cliente.getCodigo()) {
                throw new IllegalArgumentException("Este CPF já está cadastrado para outro cliente.");
            }

            dao.atualizar(cliente);
            LogService.registrar("ATUALIZACAO", "CLIENTE", String.valueOf(cliente.getCodigo()),
                "SUCESSO", "Cliente atualizado: " + cliente.getNomeCompleto());
        } catch (Exception e) {
            LogService.registrarErro("ATUALIZACAO", "CLIENTE", String.valueOf(cliente.getCodigo()), e);
            throw e;
        } finally {
            BancoDados.desconectar();
        }
    }

    public void excluir(int codigo) throws SQLException, IOException {
        try {
            if (codigo <= 0) {
                throw new IllegalArgumentException("Informe um código válido para exclusão.");
            }

            Connection conn = BancoDados.conectar();
            ClienteDAO dao = new ClienteDAO(conn);

            if (dao.buscarPorCodigo(codigo) == null) {
                throw new IllegalArgumentException("Cliente não encontrado.");
            }

            if (dao.possuiVinculos(codigo)) {
                throw new IllegalArgumentException(
                    "Não é possível excluir: cliente possui veículos ou ordens de serviço vinculados."
                );
            }

            dao.excluir(codigo);
            LogService.registrar("EXCLUSAO", "CLIENTE", String.valueOf(codigo),
                "SUCESSO", "Cliente excluído do sistema.");
        } catch (Exception e) {
            LogService.registrarErro("EXCLUSAO", "CLIENTE", String.valueOf(codigo), e);
            throw e;
        } finally {
            BancoDados.desconectar();
        }
    }

    private void validarCamposObrigatorios(ClienteDTO cliente) {
        if (cliente.getNomeCompleto() == null || cliente.getNomeCompleto().trim().isEmpty()) {
            throw new IllegalArgumentException("O campo Nome Completo é obrigatório.");
        }
        if (cliente.getCpf() == null || cliente.getCpf().trim().isEmpty()) {
            throw new IllegalArgumentException("O campo CPF é obrigatório.");
        }
        if (cliente.getTelefone() == null || cliente.getTelefone().trim().isEmpty()) {
            throw new IllegalArgumentException("O campo Telefone é obrigatório.");
        }
        if (cliente.getEmail() == null || cliente.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("O campo E-mail é obrigatório.");
        }
        if (cliente.getDataNascimento() == null) {
            throw new IllegalArgumentException("O campo Data de Nascimento é obrigatório.");
        }
    }
}