package service;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import dao.BancoDados;
import dao.MecanicoDAO;
import dao.OrdemServicoDAO;
import dao.PecaDAO;
import dao.ServicoDAO;
import dao.VeiculoDAO;
import dto.MecanicoDTO;
import dto.OrdemServicoDTO;
import dto.PecaDTO;
import dto.ServicoDTO;
import enums.SituacaoMecanico;
import enums.SituacaoOS;

public class OrdemServicoService {

    // HU 15: Abrir nova Ordem de Servico
    public void abrirOrdemServico(OrdemServicoDTO os) throws SQLException, IOException {
        Connection conn = null;
        try {
            validarAbertura(os);
            conn = BancoDados.conectar();
            conn.setAutoCommit(false);

            VeiculoDAO veiculoDAO = new VeiculoDAO(conn);
            if (veiculoDAO.buscarPorCodigo(os.getVeiculo().getCodigo()) == null) {
                throw new IllegalArgumentException("Veículo selecionado não existe.");
            }

            OrdemServicoDAO dao = new OrdemServicoDAO(conn);
            dao.cadastrar(os);
            dao.registrarHistorico(os.getCodigo(), null, SituacaoOS.ABERTA, "Abertura da Ordem de Serviço");

            conn.commit();
            LogService.registrar("ABERTURA_OS", "ORDEM_SERVICO", String.valueOf(os.getCodigo()),
                "SUCESSO", "OS aberta para veículo código " + os.getVeiculo().getCodigo());
        } catch (Exception e) {
            rollbackSilencioso(conn);
            LogService.registrarErro("ABERTURA_OS", "ORDEM_SERVICO", "N/A", e);
            throw e;
        } finally {
            restaurarAutoCommitEDesconectar(conn);
        }
    }

    public List<OrdemServicoDTO> buscarTodas() throws SQLException, IOException {
        try {
            Connection conn = BancoDados.conectar();
            return new OrdemServicoDAO(conn).buscarTodos();
        } finally {
            BancoDados.desconectar();
        }
    }

    public OrdemServicoDTO buscarPorCodigo(int codigo) throws SQLException, IOException {
        try {
            Connection conn = BancoDados.conectar();
            return new OrdemServicoDAO(conn).buscarPorCodigo(codigo);
        } finally {
            BancoDados.desconectar();
        }
    }

    public List<OrdemServicoDTO> buscarPorSituacao(SituacaoOS situacao) throws SQLException, IOException {
        try {
            Connection conn = BancoDados.conectar();
            return new OrdemServicoDAO(conn).buscarPorSituacao(situacao);
        } finally {
            BancoDados.desconectar();
        }
    }

    // HU 16: Adicionar servico ativo a uma OS aberta/em andamento
    public double adicionarServico(int osCodigo, int servicoCodigo) throws SQLException, IOException {
        Connection conn = null;
        try {
            conn = BancoDados.conectar();
            conn.setAutoCommit(false);

            OrdemServicoDAO osDao = new OrdemServicoDAO(conn);
            ServicoDAO servicoDao = new ServicoDAO(conn);

            OrdemServicoDTO os = validarOSEditavel(osDao, osCodigo);
            ServicoDTO servico = servicoDao.buscarPorCodigo(servicoCodigo);

            if (servico == null) {
                throw new IllegalArgumentException("Serviço não encontrado.");
            }
            if (!servico.isAtivo()) {
                throw new IllegalArgumentException("Somente serviços ATIVOS podem ser adicionados à OS.");
            }

            osDao.adicionarServico(os.getCodigo(), servico.getCodigo(), servico.getValorMaoObra());
            double novoTotal = osDao.recalcularValorTotal(os.getCodigo());

            conn.commit();
            LogService.registrar("ATUALIZACAO", "ORDEM_SERVICO", String.valueOf(osCodigo),
                "SUCESSO", "Serviço #" + servicoCodigo + " adicionado. Novo total: R$ " + String.format("%.2f", novoTotal));
            return novoTotal;
        } catch (Exception e) {
            rollbackSilencioso(conn);
            LogService.registrarErro("ADICIONAR_SERVICO", "ORDEM_SERVICO", String.valueOf(osCodigo), e);
            throw e;
        } finally {
            restaurarAutoCommitEDesconectar(conn);
        }
    }

    // HU 16: Adicionar peca verificando disponibilidade em estoque e recalculando total
    public double adicionarPeca(int osCodigo, int pecaCodigo, int quantidade) throws SQLException, IOException {
        Connection conn = null;
        try {
            if (quantidade <= 0) {
                throw new IllegalArgumentException("A quantidade de peças deve ser maior que zero.");
            }

            conn = BancoDados.conectar();
            conn.setAutoCommit(false);

            OrdemServicoDAO osDao = new OrdemServicoDAO(conn);
            PecaDAO pecaDao = new PecaDAO(conn);

            OrdemServicoDTO os = validarOSEditavel(osDao, osCodigo);
            PecaDTO peca = pecaDao.buscarPorCodigo(pecaCodigo);

            if (peca == null) {
                throw new IllegalArgumentException("Peça não encontrada.");
            }
            if (peca.getQuantidadeDisponivel() < quantidade) {
                throw new IllegalArgumentException(
                    "Estoque insuficiente para a peça '" + peca.getNome() +
                    "'. Disponível: " + peca.getQuantidadeDisponivel()
                );
            }

            osDao.adicionarPeca(os.getCodigo(), peca.getCodigo(), quantidade, peca.getPrecoUnitario());
            pecaDao.baixarEstoque(peca.getCodigo(), quantidade);
            double novoTotal = osDao.recalcularValorTotal(os.getCodigo());

            conn.commit();
            LogService.registrar("ATUALIZACAO", "ORDEM_SERVICO", String.valueOf(osCodigo),
                "SUCESSO", "Peça #" + pecaCodigo + " (qtd: " + quantidade + ") adicionada. Total: R$ " + String.format("%.2f", novoTotal));
            return novoTotal;
        } catch (Exception e) {
            rollbackSilencioso(conn);
            LogService.registrarErro("ADICIONAR_PECA", "ORDEM_SERVICO", String.valueOf(osCodigo), e);
            throw e;
        } finally {
            restaurarAutoCommitEDesconectar(conn);
        }
    }

    // HU 16: Atribuir mecanico ativo a OS
    public void adicionarMecanico(int osCodigo, int mecanicoCodigo) throws SQLException, IOException {
        try {
            Connection conn = BancoDados.conectar();
            OrdemServicoDAO osDao = new OrdemServicoDAO(conn);
            MecanicoDAO mecDao = new MecanicoDAO(conn);

            validarOSEditavel(osDao, osCodigo);
            MecanicoDTO mec = mecDao.buscarPorCodigo(mecanicoCodigo);

            if (mec == null) {
                throw new IllegalArgumentException("Mecânico não encontrado.");
            }
            if (mec.getSituacao() != SituacaoMecanico.ATIVO) {
                throw new IllegalArgumentException("Somente mecânicos ATIVOS podem ser atribuídos à OS.");
            }

            osDao.adicionarMecanico(osCodigo, mecanicoCodigo);
            LogService.registrar("ATUALIZACAO", "ORDEM_SERVICO", String.valueOf(osCodigo),
                "SUCESSO", "Mecânico #" + mecanicoCodigo + " atribuído à OS.");
        } catch (Exception e) {
            LogService.registrarErro("ADICIONAR_MECANICO", "ORDEM_SERVICO", String.valueOf(osCodigo), e);
            throw e;
        } finally {
            BancoDados.desconectar();
        }
    }

    public List<ServicoDTO> buscarServicosDaOS(int osCodigo) throws SQLException, IOException {
        try {
            Connection conn = BancoDados.conectar();
            return new OrdemServicoDAO(conn).buscarServicosDaOS(osCodigo);
        } finally {
            BancoDados.desconectar();
        }
    }

    public List<PecaDTO> buscarPecasDaOS(int osCodigo) throws SQLException, IOException {
        try {
            Connection conn = BancoDados.conectar();
            return new OrdemServicoDAO(conn).buscarPecasDaOS(osCodigo);
        } finally {
            BancoDados.desconectar();
        }
    }

    public List<MecanicoDTO> buscarMecanicosDaOS(int osCodigo) throws SQLException, IOException {
        try {
            Connection conn = BancoDados.conectar();
            return new OrdemServicoDAO(conn).buscarMecanicosDaOS(osCodigo);
        } finally {
            BancoDados.desconectar();
        }
    }

    public List<String> buscarHistorico(int osCodigo) throws SQLException, IOException {
        try {
            Connection conn = BancoDados.conectar();
            return new OrdemServicoDAO(conn).buscarHistorico(osCodigo);
        } finally {
            BancoDados.desconectar();
        }
    }

    // HU 17: Atualizar situacao da OS respeitando fluxo valido
    public void atualizarSituacao(int osCodigo, SituacaoOS novaSituacao, String observacao) throws SQLException, IOException {
        Connection conn = null;
        try {
            if (novaSituacao == null) {
                throw new IllegalArgumentException("Selecione a nova situação da OS.");
            }
            if (novaSituacao == SituacaoOS.CANCELADA) {
                throw new IllegalArgumentException("Para cancelar uma OS, utilize a opção específica de Cancelamento.");
            }

            conn = BancoDados.conectar();
            conn.setAutoCommit(false);

            OrdemServicoDAO dao = new OrdemServicoDAO(conn);
            OrdemServicoDTO os = dao.buscarPorCodigo(osCodigo);

            if (os == null) {
                throw new IllegalArgumentException("Ordem de Serviço não encontrada.");
            }
            if (os.getSituacao() == SituacaoOS.CONCLUIDA) {
                throw new IllegalArgumentException("Ordens de serviço CONCLUÍDAS não podem voltar para situações anteriores.");
            }
            if (!os.getSituacao().podeTransicionarPara(novaSituacao)) {
                throw new IllegalArgumentException(
                    "Transição inválida de " + os.getSituacao().getDescricao() +
                    " para " + novaSituacao.getDescricao() + "."
                );
            }

            dao.atualizarSituacao(osCodigo, novaSituacao, observacao);
            dao.registrarHistorico(osCodigo, os.getSituacao(), novaSituacao, observacao);

            conn.commit();
            LogService.registrar("ALTERACAO_SITUACAO", "ORDEM_SERVICO", String.valueOf(osCodigo),
                "SUCESSO", os.getSituacao().name() + " -> " + novaSituacao.name() + " | Obs: " + observacao);
        } catch (Exception e) {
            rollbackSilencioso(conn);
            LogService.registrarErro("ALTERACAO_SITUACAO", "ORDEM_SERVICO", String.valueOf(osCodigo), e);
            throw e;
        } finally {
            restaurarAutoCommitEDesconectar(conn);
        }
    }

    // HU 18: Cancelar OS e liberar pecas reservadas
    public void cancelarOrdemServico(int osCodigo, String motivo) throws SQLException, IOException {
        Connection conn = null;
        try {
            if (motivo == null || motivo.trim().isEmpty()) {
                throw new IllegalArgumentException("Informe o motivo do cancelamento.");
            }

            conn = BancoDados.conectar();
            conn.setAutoCommit(false);

            OrdemServicoDAO dao = new OrdemServicoDAO(conn);
            OrdemServicoDTO os = dao.buscarPorCodigo(osCodigo);

            if (os == null) {
                throw new IllegalArgumentException("Ordem de Serviço não encontrada.");
            }
            if (os.getSituacao() == SituacaoOS.CONCLUIDA) {
                throw new IllegalArgumentException("Ordens de serviço CONCLUÍDAS não podem ser canceladas.");
            }
            if (os.getSituacao() == SituacaoOS.CANCELADA) {
                throw new IllegalArgumentException("Esta Ordem de Serviço já está CANCELADA.");
            }

            dao.liberarPecasDaOS(osCodigo);
            dao.cancelar(osCodigo, motivo.trim());
            dao.registrarHistorico(osCodigo, os.getSituacao(), SituacaoOS.CANCELADA, "Motivo: " + motivo.trim());

            conn.commit();
            LogService.registrar("CANCELAMENTO_OS", "ORDEM_SERVICO", String.valueOf(osCodigo),
                "SUCESSO", "OS cancelada e peças devolvidas ao estoque. Motivo: " + motivo.trim());
        } catch (Exception e) {
            rollbackSilencioso(conn);
            LogService.registrarErro("CANCELAMENTO_OS", "ORDEM_SERVICO", String.valueOf(osCodigo), e);
            throw e;
        } finally {
            restaurarAutoCommitEDesconectar(conn);
        }
    }

    // HU 22: Consulta usada pela Thread com conexao isolada
    public List<String> buscarOrdensAtrasadas() throws SQLException, IOException {
        Connection conn = null;
        try {
            conn = BancoDados.conectar();
            return new OrdemServicoDAO(conn).buscarOrdensAtrasadas();
        } catch (Exception e) {
            LogService.registrarErro("MONITORAMENTO", "ORDEM_SERVICO", "EM_EXECUCAO", e);
            throw e;
        } finally {
            BancoDados.desconectar();
        }
    }

    private OrdemServicoDTO validarOSEditavel(OrdemServicoDAO osDao, int osCodigo) throws SQLException {
        OrdemServicoDTO os = osDao.buscarPorCodigo(osCodigo);
        if (os == null) {
            throw new IllegalArgumentException("Ordem de Serviço não encontrada.");
        }
        if (os.getSituacao() == SituacaoOS.CONCLUIDA || os.getSituacao() == SituacaoOS.CANCELADA) {
            throw new IllegalArgumentException(
                "Não é possível adicionar itens a uma OS " + os.getSituacao().getDescricao() + "."
            );
        }
        return os;
    }

    private void validarAbertura(OrdemServicoDTO os) {
        if (os.getVeiculo() == null || os.getVeiculo().getCodigo() <= 0) {
            throw new IllegalArgumentException("Selecione o cliente e um de seus veículos.");
        }
        if (os.getDataEntrada() == null) {
            throw new IllegalArgumentException("A data de entrada é obrigatória.");
        }
        if (os.getQuilometragemVeiculo() < 0) {
            throw new IllegalArgumentException("A quilometragem do veículo não pode ser negativa.");
        }
        if (os.getDescricaoProblemas() == null || os.getDescricaoProblemas().trim().isEmpty()) {
            throw new IllegalArgumentException("A descrição dos problemas relatados é obrigatória.");
        }
    }

    private void rollbackSilencioso(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {}
        }
    }

    private void restaurarAutoCommitEDesconectar(Connection conn) throws SQLException {
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException ignored) {}
        }
        BancoDados.desconectar();
    }
}