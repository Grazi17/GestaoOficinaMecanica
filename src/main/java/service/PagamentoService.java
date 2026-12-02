package service;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import dao.BancoDados;
import dao.OrdemServicoDAO;
import dao.PagamentoDAO;
import dto.OrdemServicoDTO;
import dto.PagamentoDTO;
import enums.SituacaoOS;

public class PagamentoService {

    public void registrarPagamento(PagamentoDTO pagamento) throws SQLException, IOException {
        try {
            if (pagamento.getOrdemServico() == null || pagamento.getOrdemServico().getCodigo() <= 0) {
                throw new IllegalArgumentException("Selecione uma Ordem de Serviço concluída.");
            }
            if (pagamento.getValorPago() <= 0) {
                throw new IllegalArgumentException("O valor do pagamento deve ser maior que zero.");
            }
            if (pagamento.getDataPagamento() == null) {
                throw new IllegalArgumentException("Informe a data do pagamento.");
            }
            if (pagamento.getFormaPagamento() == null) {
                throw new IllegalArgumentException("Selecione a forma de pagamento.");
            }

            Connection conn = BancoDados.conectar();
            OrdemServicoDAO osDao = new OrdemServicoDAO(conn);
            PagamentoDAO pagDao = new PagamentoDAO(conn);

            int osCodigo = pagamento.getOrdemServico().getCodigo();
            OrdemServicoDTO os = osDao.buscarPorCodigo(osCodigo);

            if (os == null) {
                throw new IllegalArgumentException("Ordem de Serviço não encontrada.");
            }
            if (os.getSituacao() != SituacaoOS.CONCLUIDA) {
                throw new IllegalArgumentException("Pagamentos só podem ser registrados para OS CONCLUÍDAS.");
            }
            if (os.getValorTotal() <= 0) {
                throw new IllegalArgumentException("Esta OS não possui valor total devido.");
            }

            double totalJaPago = pagDao.buscarTotalPagoPorOS(osCodigo);
            double saldoPendente = os.getValorTotal() - totalJaPago;

            if (pagamento.getValorPago() > saldoPendente + 0.009) {
                throw new IllegalArgumentException(
                    String.format("Valor excede o saldo pendente (R$ %.2f).", Math.max(0.0, saldoPendente))
                );
            }

            pagDao.cadastrar(pagamento);
            LogService.registrar("PAGAMENTO", "PAGAMENTO", String.valueOf(pagamento.getCodigo()),
                "SUCESSO", String.format("OS #%d | Valor: R$ %.2f | Forma: %s",
                    osCodigo, pagamento.getValorPago(), pagamento.getFormaPagamento().name()));
        } catch (Exception e) {
            String id = (pagamento.getOrdemServico() != null)
                ? "OS#" + pagamento.getOrdemServico().getCodigo() : "N/A";
            LogService.registrarErro("PAGAMENTO", "PAGAMENTO", id, e);
            throw e;
        } finally {
            BancoDados.desconectar();
        }
    }

    public List<PagamentoDTO> buscarPorOS(int osCodigo) throws SQLException, IOException {
        try {
            Connection conn = BancoDados.conectar();
            return new PagamentoDAO(conn).buscarPorOS(osCodigo);
        } finally {
            BancoDados.desconectar();
        }
    }

    public double buscarTotalPagoPorOS(int osCodigo) throws SQLException, IOException {
        try {
            Connection conn = BancoDados.conectar();
            return new PagamentoDAO(conn).buscarTotalPagoPorOS(osCodigo);
        } finally {
            BancoDados.desconectar();
        }
    }

    public double calcularSaldoPendente(int osCodigo) throws SQLException, IOException {
        try {
            Connection conn = BancoDados.conectar();
            OrdemServicoDTO os = new OrdemServicoDAO(conn).buscarPorCodigo(osCodigo);
            if (os == null) {
                return 0.0;
            }
            double totalPago = new PagamentoDAO(conn).buscarTotalPagoPorOS(osCodigo);
            return Math.max(0.0, os.getValorTotal() - totalPago);
        } finally {
            BancoDados.desconectar();
        }
    }
}