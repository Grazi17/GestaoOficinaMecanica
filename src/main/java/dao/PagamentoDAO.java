package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import dto.OrdemServicoDTO;
import dto.PagamentoDTO;
import enums.FormaPagamento;

public class PagamentoDAO implements DAO<PagamentoDTO, Integer> {

    private Connection conn;

    public PagamentoDAO(Connection conn) {
        this.conn = conn;
    }

    @Override
    public int cadastrar(PagamentoDTO p) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement(
                "INSERT INTO pagamento (os_codigo, valor_pago, data_pagamento, forma_pagamento) VALUES (?, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS
            );
            st.setInt(1, p.getOrdemServico().getCodigo());
            st.setDouble(2, p.getValorPago());
            st.setDate(3, Date.valueOf(p.getDataPagamento()));
            st.setString(4, p.getFormaPagamento().name());
            int linhas = st.executeUpdate();
            rs = st.getGeneratedKeys();
            if (rs.next()) p.setCodigo(rs.getInt(1));
            return linhas;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    @Override
    public List<PagamentoDTO> buscarTodos() throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement("SELECT * FROM pagamento ORDER BY data_pagamento DESC, codigo DESC");
            rs = st.executeQuery();
            List<PagamentoDTO> lista = new ArrayList<>();
            while (rs.next()) lista.add(instanciar(rs));
            return lista;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    @Override
    public PagamentoDTO buscarPorCodigo(Integer codigo) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement("SELECT * FROM pagamento WHERE codigo = ?");
            st.setInt(1, codigo);
            rs = st.executeQuery();
            return rs.next() ? instanciar(rs) : null;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    public List<PagamentoDTO> buscarPorOS(int osCodigo) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement("SELECT * FROM pagamento WHERE os_codigo = ? ORDER BY data_pagamento, codigo");
            st.setInt(1, osCodigo);
            rs = st.executeQuery();
            List<PagamentoDTO> lista = new ArrayList<>();
            while (rs.next()) lista.add(instanciar(rs));
            return lista;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    public double buscarTotalPagoPorOS(int osCodigo) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement("SELECT COALESCE(SUM(valor_pago), 0) FROM pagamento WHERE os_codigo = ?");
            st.setInt(1, osCodigo);
            rs = st.executeQuery();
            return rs.next() ? rs.getDouble(1) : 0.0;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    @Override
    public int atualizar(PagamentoDTO p) throws SQLException {
        PreparedStatement st = null;
        try {
            st = conn.prepareStatement(
                "UPDATE pagamento SET valor_pago = ?, data_pagamento = ?, forma_pagamento = ? WHERE codigo = ?"
            );
            st.setDouble(1, p.getValorPago());
            st.setDate(2, Date.valueOf(p.getDataPagamento()));
            st.setString(3, p.getFormaPagamento().name());
            st.setInt(4, p.getCodigo());
            return st.executeUpdate();
        } finally {
            BancoDados.finalizarStatement(st);
        }
    }

    @Override
    public int excluir(Integer codigo) throws SQLException {
        PreparedStatement st = null;
        try {
            st = conn.prepareStatement("DELETE FROM pagamento WHERE codigo = ?");
            st.setInt(1, codigo);
            return st.executeUpdate();
        } finally {
            BancoDados.finalizarStatement(st);
        }
    }

    private PagamentoDTO instanciar(ResultSet rs) throws SQLException {
        OrdemServicoDTO os = new OrdemServicoDTO();
        os.setCodigo(rs.getInt("os_codigo"));

        PagamentoDTO p = new PagamentoDTO();
        p.setCodigo(rs.getInt("codigo"));
        p.setOrdemServico(os);
        p.setValorPago(rs.getDouble("valor_pago"));
        p.setDataPagamento(rs.getDate("data_pagamento").toLocalDate());
        p.setFormaPagamento(FormaPagamento.valueOf(rs.getString("forma_pagamento")));
        return p;
    }
}