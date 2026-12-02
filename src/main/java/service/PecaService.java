package service;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import dao.BancoDados;
import dao.OrdemServicoDAO;
import dao.PecaDAO;
import dto.PecaDTO;

public class PecaService {

    public void cadastrar(PecaDTO peca) throws SQLException, IOException {
        try {
            validarCampos(peca);
            Connection conn = BancoDados.conectar();
            PecaDAO dao = new PecaDAO(conn);

            dao.cadastrar(peca);
            LogService.registrar("CADASTRO", "PECA", String.valueOf(peca.getCodigo()),
                "SUCESSO", "Peça cadastrada: " + peca.getNome());
        } catch (Exception e) {
            LogService.registrarErro("CADASTRO", "PECA", "N/A", e);
            throw e;
        } finally {
            BancoDados.desconectar();
        }
    }

    public List<PecaDTO> buscarTodos() throws SQLException, IOException {
        try {
            Connection conn = BancoDados.conectar();
            return new PecaDAO(conn).buscarTodos();
        } finally {
            BancoDados.desconectar();
        }
    }

    public PecaDTO buscarPorCodigo(int codigo) throws SQLException, IOException {
        try {
            Connection conn = BancoDados.conectar();
            return new PecaDAO(conn).buscarPorCodigo(codigo);
        } finally {
            BancoDados.desconectar();
        }
    }

    public void atualizar(PecaDTO peca) throws SQLException, IOException {
        try {
            if (peca.getCodigo() <= 0) {
                throw new IllegalArgumentException("Selecione uma peça válida para atualizar.");
            }
            validarCampos(peca);

            Connection conn = BancoDados.conectar();
            PecaDAO dao = new PecaDAO(conn);
            OrdemServicoDAO osDao = new OrdemServicoDAO(conn);

            if (dao.buscarPorCodigo(peca.getCodigo()) == null) {
                throw new IllegalArgumentException("Peça não encontrada.");
            }

            // Regra HU 14: impedir reducao abaixo da quantidade comprometida em OS nao finalizadas
            int comprometida = osDao.buscarQuantidadeComprometidaPeca(peca.getCodigo());
            if (peca.getQuantidadeDisponivel() < comprometida) {
                throw new IllegalArgumentException(
                    "Não é possível reduzir a quantidade para " + peca.getQuantidadeDisponivel() +
                    ". Existem " + comprometida + " unidade(s) comprometida(s) em ordens de serviço em andamento."
                );
            }

            dao.atualizar(peca);
            LogService.registrar("ATUALIZACAO", "PECA", String.valueOf(peca.getCodigo()),
                "SUCESSO", "Peça atualizada: " + peca.getNome());
        } catch (Exception e) {
            LogService.registrarErro("ATUALIZACAO", "PECA", String.valueOf(peca.getCodigo()), e);
            throw e;
        } finally {
            BancoDados.desconectar();
        }
    }

    public void excluir(int codigo) throws SQLException, IOException {
        try {
            Connection conn = BancoDados.conectar();
            PecaDAO dao = new PecaDAO(conn);

            if (dao.buscarPorCodigo(codigo) == null) {
                throw new IllegalArgumentException("Peça não encontrada.");
            }

            if (dao.possuiOrdensServico(codigo)) {
                throw new IllegalArgumentException(
                    "Não é possível excluir fisicamente: peça vinculada a ordens de serviço."
                );
            }

            dao.excluir(codigo);
            LogService.registrar("EXCLUSAO", "PECA", String.valueOf(codigo),
                "SUCESSO", "Peça excluída do sistema.");
        } catch (Exception e) {
            LogService.registrarErro("EXCLUSAO", "PECA", String.valueOf(codigo), e);
            throw e;
        } finally {
            BancoDados.desconectar();
        }
    }

    private void validarCampos(PecaDTO p) {
        if (p.getNome() == null || p.getNome().trim().isEmpty()) {
            throw new IllegalArgumentException("O campo Nome da peça é obrigatório.");
        }
        if (p.getPrecoUnitario() < 0) {
            throw new IllegalArgumentException("O preço unitário não pode ser negativo.");
        }
        if (p.getQuantidadeDisponivel() < 0) {
            throw new IllegalArgumentException("A quantidade disponível não pode ser negativa.");
        }
    }
}