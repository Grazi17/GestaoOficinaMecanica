package service;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import dao.BancoDados;
import dao.MecanicoDAO;
import dto.MecanicoDTO;
import enums.SituacaoMecanico;

public class MecanicoService {

    public void cadastrar(MecanicoDTO mecanico) throws SQLException, IOException {
        try {
            validarCampos(mecanico);
            if (mecanico.getSituacao() == null) {
                mecanico.setSituacao(SituacaoMecanico.ATIVO);
            }

            Connection conn = BancoDados.conectar();
            MecanicoDAO dao = new MecanicoDAO(conn);

            if (dao.buscarPorCpf(mecanico.getCpf()) != null) {
                throw new IllegalArgumentException("Já existe um mecânico cadastrado com este CPF.");
            }

            dao.cadastrar(mecanico);
            LogService.registrar("CADASTRO", "MECANICO", String.valueOf(mecanico.getCodigo()),
                "SUCESSO", "Mecânico cadastrado: " + mecanico.getNomeCompleto());
        } catch (Exception e) {
            LogService.registrarErro("CADASTRO", "MECANICO", "N/A", e);
            throw e;
        } finally {
            BancoDados.desconectar();
        }
    }

    public List<MecanicoDTO> buscarTodos() throws SQLException, IOException {
        try {
            Connection conn = BancoDados.conectar();
            return new MecanicoDAO(conn).buscarTodos();
        } finally {
            BancoDados.desconectar();
        }
    }

    public List<MecanicoDTO> buscarAtivos() throws SQLException, IOException {
        try {
            Connection conn = BancoDados.conectar();
            return new MecanicoDAO(conn).buscarAtivos();
        } finally {
            BancoDados.desconectar();
        }
    }

    public MecanicoDTO buscarPorCodigo(int codigo) throws SQLException, IOException {
        try {
            Connection conn = BancoDados.conectar();
            return new MecanicoDAO(conn).buscarPorCodigo(codigo);
        } finally {
            BancoDados.desconectar();
        }
    }

    public MecanicoDTO buscarPorCpf(String cpf) throws SQLException, IOException {
        if (cpf == null || cpf.trim().isEmpty()) {
            throw new IllegalArgumentException("Informe o CPF para busca.");
        }
        try {
            Connection conn = BancoDados.conectar();
            return new MecanicoDAO(conn).buscarPorCpf(cpf.trim());
        } finally {
            BancoDados.desconectar();
        }
    }

    public List<MecanicoDTO> buscarPorNome(String nome) throws SQLException, IOException {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Informe um nome para busca.");
        }
        try {
            Connection conn = BancoDados.conectar();
            return new MecanicoDAO(conn).buscarPorNome(nome.trim());
        } finally {
            BancoDados.desconectar();
        }
    }

    public List<MecanicoDTO> buscarPorEspecialidade(String especialidade) throws SQLException, IOException {
        if (especialidade == null || especialidade.trim().isEmpty()) {
            throw new IllegalArgumentException("Informe a especialidade para filtro.");
        }
        try {
            Connection conn = BancoDados.conectar();
            return new MecanicoDAO(conn).buscarPorEspecialidade(especialidade.trim());
        } finally {
            BancoDados.desconectar();
        }
    }

    public void atualizar(MecanicoDTO mecanico) throws SQLException, IOException {
        try {
            if (mecanico.getCodigo() <= 0) {
                throw new IllegalArgumentException("Selecione ou busque um mecânico válido para atualizar.");
            }
            validarCampos(mecanico);

            Connection conn = BancoDados.conectar();
            MecanicoDAO dao = new MecanicoDAO(conn);

            if (dao.buscarPorCodigo(mecanico.getCodigo()) == null) {
                throw new IllegalArgumentException("Mecânico não encontrado.");
            }

            MecanicoDTO existente = dao.buscarPorCpf(mecanico.getCpf());
            if (existente != null && existente.getCodigo() != mecanico.getCodigo()) {
                throw new IllegalArgumentException("Este CPF já está cadastrado para outro mecânico.");
            }

            dao.atualizar(mecanico);
            LogService.registrar("ATUALIZACAO", "MECANICO", String.valueOf(mecanico.getCodigo()),
                "SUCESSO", "Mecânico atualizado: " + mecanico.getNomeCompleto() + " (" + mecanico.getSituacao() + ")");
        } catch (Exception e) {
            LogService.registrarErro("ATUALIZACAO", "MECANICO", String.valueOf(mecanico.getCodigo()), e);
            throw e;
        } finally {
            BancoDados.desconectar();
        }
    }

    public void alterarSituacao(int codigo, SituacaoMecanico situacao) throws SQLException, IOException {
        try {
            if (codigo <= 0 || situacao == null) {
                throw new IllegalArgumentException("Código e situação são obrigatórios.");
            }
            Connection conn = BancoDados.conectar();
            MecanicoDAO dao = new MecanicoDAO(conn);

            if (dao.buscarPorCodigo(codigo) == null) {
                throw new IllegalArgumentException("Mecânico não encontrado.");
            }

            dao.alterarSituacao(codigo, situacao);
            LogService.registrar("ATUALIZACAO", "MECANICO", String.valueOf(codigo),
                "SUCESSO", "Situação alterada para: " + situacao.name());
        } catch (Exception e) {
            LogService.registrarErro("ATUALIZACAO", "MECANICO", String.valueOf(codigo), e);
            throw e;
        } finally {
            BancoDados.desconectar();
        }
    }

    public void excluir(int codigo) throws SQLException, IOException {
        try {
            Connection conn = BancoDados.conectar();
            MecanicoDAO dao = new MecanicoDAO(conn);

            if (dao.buscarPorCodigo(codigo) == null) {
                throw new IllegalArgumentException("Mecânico não encontrado.");
            }

            if (dao.possuiOrdensServico(codigo)) {
                throw new IllegalArgumentException(
                    "Mecânico vinculado a ordens de serviço não pode ser excluído fisicamente. Altere a situação para INATIVO."
                );
            }

            dao.excluir(codigo);
            LogService.registrar("EXCLUSAO", "MECANICO", String.valueOf(codigo),
                "SUCESSO", "Mecânico excluído do sistema.");
        } catch (Exception e) {
            LogService.registrarErro("EXCLUSAO", "MECANICO", String.valueOf(codigo), e);
            throw e;
        } finally {
            BancoDados.desconectar();
        }
    }

    private void validarCampos(MecanicoDTO m) {
        if (m.getNomeCompleto() == null || m.getNomeCompleto().trim().isEmpty()) {
            throw new IllegalArgumentException("O campo Nome Completo é obrigatório.");
        }
        if (m.getCpf() == null || m.getCpf().trim().isEmpty()) {
            throw new IllegalArgumentException("O campo CPF é obrigatório.");
        }
        if (m.getTelefone() == null || m.getTelefone().trim().isEmpty()) {
            throw new IllegalArgumentException("O campo Telefone é obrigatório.");
        }
        if (m.getEspecialidade() == null || m.getEspecialidade().trim().isEmpty()) {
            throw new IllegalArgumentException("O campo Especialidade é obrigatório.");
        }
        if (m.getDataContratacao() == null) {
            throw new IllegalArgumentException("O campo Data de Contratação é obrigatório.");
        }
    }
}