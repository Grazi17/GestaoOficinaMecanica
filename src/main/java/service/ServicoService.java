package service;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import dao.BancoDados;
import dao.ServicoDAO;
import dto.ServicoDTO;

public class ServicoService {

    public void cadastrar(ServicoDTO servico) throws SQLException, IOException {
        try {
            validarCampos(servico);
            Connection conn = BancoDados.conectar();
            ServicoDAO dao = new ServicoDAO(conn);

            dao.cadastrar(servico);
            LogService.registrar("CADASTRO", "SERVICO", String.valueOf(servico.getCodigo()),
                "SUCESSO", "Serviço cadastrado: " + servico.getNome());
        } catch (Exception e) {
            LogService.registrarErro("CADASTRO", "SERVICO", "N/A", e);
            throw e;
        } finally {
            BancoDados.desconectar();
        }
    }

    public List<ServicoDTO> buscarTodos() throws SQLException, IOException {
        try {
            Connection conn = BancoDados.conectar();
            return new ServicoDAO(conn).buscarTodos();
        } finally {
            BancoDados.desconectar();
        }
    }

    public List<ServicoDTO> buscarAtivos() throws SQLException, IOException {
        try {
            Connection conn = BancoDados.conectar();
            return new ServicoDAO(conn).buscarAtivos();
        } finally {
            BancoDados.desconectar();
        }
    }

    public ServicoDTO buscarPorCodigo(int codigo) throws SQLException, IOException {
        try {
            Connection conn = BancoDados.conectar();
            return new ServicoDAO(conn).buscarPorCodigo(codigo);
        } finally {
            BancoDados.desconectar();
        }
    }

    public void atualizar(ServicoDTO servico) throws SQLException, IOException {
        try {
            if (servico.getCodigo() <= 0) {
                throw new IllegalArgumentException("Selecione um serviço válido para atualizar.");
            }
            validarCampos(servico);

            Connection conn = BancoDados.conectar();
            ServicoDAO dao = new ServicoDAO(conn);

            if (dao.buscarPorCodigo(servico.getCodigo()) == null) {
                throw new IllegalArgumentException("Serviço não encontrado.");
            }

            dao.atualizar(servico);
            LogService.registrar("ATUALIZACAO", "SERVICO", String.valueOf(servico.getCodigo()),
                "SUCESSO", "Serviço atualizado: " + servico.getNome());
        } catch (Exception e) {
            LogService.registrarErro("ATUALIZACAO", "SERVICO", String.valueOf(servico.getCodigo()), e);
            throw e;
        } finally {
            BancoDados.desconectar();
        }
    }

    public void alterarAtivo(int codigo, boolean ativo) throws SQLException, IOException {
        try {
            Connection conn = BancoDados.conectar();
            ServicoDAO dao = new ServicoDAO(conn);

            if (dao.buscarPorCodigo(codigo) == null) {
                throw new IllegalArgumentException("Serviço não encontrado.");
            }

            dao.alterarAtivo(codigo, ativo);
            LogService.registrar("ATUALIZACAO", "SERVICO", String.valueOf(codigo),
                "SUCESSO", "Serviço alterado para: " + (ativo ? "ATIVO" : "INATIVO"));
        } catch (Exception e) {
            LogService.registrarErro("ATUALIZACAO", "SERVICO", String.valueOf(codigo), e);
            throw e;
        } finally {
            BancoDados.desconectar();
        }
    }

    public void excluir(int codigo) throws SQLException, IOException {
        try {
            Connection conn = BancoDados.conectar();
            ServicoDAO dao = new ServicoDAO(conn);

            if (dao.buscarPorCodigo(codigo) == null) {
                throw new IllegalArgumentException("Serviço não encontrado.");
            }

            if (dao.possuiOrdensServico(codigo)) {
                throw new IllegalArgumentException(
                    "Serviço vinculado a ordens de serviço não pode ser excluído fisicamente. Desative-o."
                );
            }

            dao.excluir(codigo);
            LogService.registrar("EXCLUSAO", "SERVICO", String.valueOf(codigo),
                "SUCESSO", "Serviço excluído.");
        } catch (Exception e) {
            LogService.registrarErro("EXCLUSAO", "SERVICO", String.valueOf(codigo), e);
            throw e;
        } finally {
            BancoDados.desconectar();
        }
    }

    private void validarCampos(ServicoDTO s) {
        if (s.getNome() == null || s.getNome().trim().isEmpty()) {
            throw new IllegalArgumentException("O campo Nome do serviço é obrigatório.");
        }
        if (s.getValorMaoObra() <= 0) {
            throw new IllegalArgumentException("O valor da mão de obra deve ser maior que zero.");
        }
        if (s.getTempoEstimadoMinutos() <= 0) {
            throw new IllegalArgumentException("O tempo estimado de execução deve ser maior que zero.");
        }
    }
}