package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RelatorioDAO {

    private Connection conn;

    public RelatorioDAO(Connection conn) {
        this.conn = conn;
    }

    // HU 20: Faturamento por periodo (pagamentos recebidos)
    public List<Object[]> buscarFaturamentoPorPeriodo(LocalDate inicio, LocalDate fim) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement(
                "SELECT p.codigo, p.data_pagamento, p.os_codigo, c.nome_completo, v.placa, p.forma_pagamento, p.valor_pago " +
                "FROM pagamento p " +
                "INNER JOIN ordem_servico os ON p.os_codigo = os.codigo " +
                "INNER JOIN veiculo v ON os.veiculo_codigo = v.codigo " +
                "INNER JOIN cliente c ON v.cliente_codigo = c.codigo " +
                "WHERE p.data_pagamento BETWEEN ? AND ? " +
                "ORDER BY p.data_pagamento DESC, p.codigo DESC"
            );
            st.setDate(1, Date.valueOf(inicio));
            st.setDate(2, Date.valueOf(fim));
            rs = st.executeQuery();

            List<Object[]> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(new Object[] {
                    rs.getInt("codigo"),
                    rs.getDate("data_pagamento").toLocalDate(),
                    rs.getInt("os_codigo"),
                    rs.getString("nome_completo"),
                    rs.getString("placa"),
                    rs.getString("forma_pagamento"),
                    rs.getDouble("valor_pago")
                });
            }
            return lista;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    // HU 20: Servicos mais realizados
    public List<Object[]> buscarServicosMaisRealizados() throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement(
                "SELECT s.codigo, s.nome, COUNT(oss.os_codigo) AS qtd_realizada, SUM(oss.valor_unitario) AS total_gerado " +
                "FROM os_servico oss " +
                "INNER JOIN servico s ON oss.servico_codigo = s.codigo " +
                "INNER JOIN ordem_servico os ON oss.os_codigo = os.codigo " +
                "WHERE os.situacao <> 'CANCELADA' " +
                "GROUP BY s.codigo, s.nome " +
                "ORDER BY qtd_realizada DESC, total_gerado DESC"
            );
            rs = st.executeQuery();

            List<Object[]> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(new Object[] {
                    rs.getInt("codigo"),
                    rs.getString("nome"),
                    rs.getInt("qtd_realizada"),
                    rs.getDouble("total_gerado")
                });
            }
            return lista;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    // HU 20: Pecas mais utilizadas
    public List<Object[]> buscarPecasMaisUtilizadas() throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement(
                "SELECT p.codigo, p.nome, p.fabricante, SUM(op.quantidade) AS qtd_total, SUM(op.quantidade * op.preco_unitario) AS valor_total " +
                "FROM os_peca op " +
                "INNER JOIN peca p ON op.peca_codigo = p.codigo " +
                "INNER JOIN ordem_servico os ON op.os_codigo = os.codigo " +
                "WHERE os.situacao <> 'CANCELADA' " +
                "GROUP BY p.codigo, p.nome, p.fabricante " +
                "ORDER BY qtd_total DESC, valor_total DESC"
            );
            rs = st.executeQuery();

            List<Object[]> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(new Object[] {
                    rs.getInt("codigo"),
                    rs.getString("nome"),
                    rs.getString("fabricante"),
                    rs.getInt("qtd_total"),
                    rs.getDouble("valor_total")
                });
            }
            return lista;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }
}