package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import dto.ServicoDTO;

public class ServicoDAO implements DAO<ServicoDTO, Integer> {

    private Connection conn;

    public ServicoDAO(Connection conn) {
        this.conn = conn;
    }

    @Override
    public int cadastrar(ServicoDTO s) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement(
                "INSERT INTO servico (nome, descricao, valor_mao_obra, tempo_estimado_minutos, ativo) VALUES (?, ?, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS
            );
            st.setString(1, s.getNome());
            st.setString(2, s.getDescricao());
            st.setDouble(3, s.getValorMaoObra());
            st.setInt(4, s.getTempoEstimadoMinutos());
            st.setBoolean(5, s.isAtivo());
            int linhas = st.executeUpdate();
            rs = st.getGeneratedKeys();
            if (rs.next()) s.setCodigo(rs.getInt(1));
            return linhas;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    @Override
    public List<ServicoDTO> buscarTodos() throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement("SELECT * FROM servico ORDER BY nome");
            rs = st.executeQuery();
            List<ServicoDTO> lista = new ArrayList<>();
            while (rs.next()) lista.add(instanciar(rs));
            return lista;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    public List<ServicoDTO> buscarAtivos() throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement("SELECT * FROM servico WHERE ativo = TRUE ORDER BY nome");
            rs = st.executeQuery();
            List<ServicoDTO> lista = new ArrayList<>();
            while (rs.next()) lista.add(instanciar(rs));
            return lista;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    @Override
    public ServicoDTO buscarPorCodigo(Integer codigo) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement("SELECT * FROM servico WHERE codigo = ?");
            st.setInt(1, codigo);
            rs = st.executeQuery();
            return rs.next() ? instanciar(rs) : null;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    @Override
    public int atualizar(ServicoDTO s) throws SQLException {
        PreparedStatement st = null;
        try {
            st = conn.prepareStatement(
                "UPDATE servico SET nome = ?, descricao = ?, valor_mao_obra = ?, tempo_estimado_minutos = ?, ativo = ? WHERE codigo = ?"
            );
            st.setString(1, s.getNome());
            st.setString(2, s.getDescricao());
            st.setDouble(3, s.getValorMaoObra());
            st.setInt(4, s.getTempoEstimadoMinutos());
            st.setBoolean(5, s.isAtivo());
            st.setInt(6, s.getCodigo());
            return st.executeUpdate();
        } finally {
            BancoDados.finalizarStatement(st);
        }
    }

    public int alterarAtivo(int codigo, boolean ativo) throws SQLException {
        PreparedStatement st = null;
        try {
            st = conn.prepareStatement("UPDATE servico SET ativo = ? WHERE codigo = ?");
            st.setBoolean(1, ativo);
            st.setInt(2, codigo);
            return st.executeUpdate();
        } finally {
            BancoDados.finalizarStatement(st);
        }
    }

    @Override
    public int excluir(Integer codigo) throws SQLException {
        PreparedStatement st = null;
        try {
            st = conn.prepareStatement("DELETE FROM servico WHERE codigo = ?");
            st.setInt(1, codigo);
            return st.executeUpdate();
        } finally {
            BancoDados.finalizarStatement(st);
        }
    }

    public boolean possuiOrdensServico(int codigoServico) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement("SELECT COUNT(*) FROM os_servico WHERE servico_codigo = ?");
            st.setInt(1, codigoServico);
            rs = st.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    private ServicoDTO instanciar(ResultSet rs) throws SQLException {
        ServicoDTO s = new ServicoDTO();
        s.setCodigo(rs.getInt("codigo"));
        s.setNome(rs.getString("nome"));
        s.setDescricao(rs.getString("descricao"));
        s.setValorMaoObra(rs.getDouble("valor_mao_obra"));
        s.setTempoEstimadoMinutos(rs.getInt("tempo_estimado_minutos"));
        s.setAtivo(rs.getBoolean("ativo"));
        return s;
    }
}