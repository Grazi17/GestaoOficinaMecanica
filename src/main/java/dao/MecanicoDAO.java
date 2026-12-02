package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import dto.MecanicoDTO;
import enums.SituacaoMecanico;

public class MecanicoDAO implements DAO<MecanicoDTO, Integer> {

    private Connection conn;

    public MecanicoDAO(Connection conn) {
        this.conn = conn;
    }

    @Override
    public int cadastrar(MecanicoDTO m) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement(
                "INSERT INTO mecanico (nome_completo, cpf, telefone, especialidade, data_contratacao, situacao) " +
                "VALUES (?, ?, ?, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS
            );
            st.setString(1, m.getNomeCompleto());
            st.setString(2, m.getCpf());
            st.setString(3, m.getTelefone());
            st.setString(4, m.getEspecialidade());
            st.setDate(5, Date.valueOf(m.getDataContratacao()));
            st.setString(6, m.getSituacao().name());
            int linhas = st.executeUpdate();
            rs = st.getGeneratedKeys();
            if (rs.next()) m.setCodigo(rs.getInt(1));
            return linhas;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    @Override
    public List<MecanicoDTO> buscarTodos() throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement("SELECT * FROM mecanico ORDER BY nome_completo");
            rs = st.executeQuery();
            List<MecanicoDTO> lista = new ArrayList<>();
            while (rs.next()) lista.add(instanciar(rs));
            return lista;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    @Override
    public MecanicoDTO buscarPorCodigo(Integer codigo) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement("SELECT * FROM mecanico WHERE codigo = ?");
            st.setInt(1, codigo);
            rs = st.executeQuery();
            return rs.next() ? instanciar(rs) : null;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    public MecanicoDTO buscarPorCpf(String cpf) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement("SELECT * FROM mecanico WHERE cpf = ?");
            st.setString(1, cpf);
            rs = st.executeQuery();
            return rs.next() ? instanciar(rs) : null;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    public List<MecanicoDTO> buscarPorNome(String nome) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement("SELECT * FROM mecanico WHERE nome_completo ILIKE ? ORDER BY nome_completo");
            st.setString(1, "%" + nome + "%");
            rs = st.executeQuery();
            List<MecanicoDTO> lista = new ArrayList<>();
            while (rs.next()) lista.add(instanciar(rs));
            return lista;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    public List<MecanicoDTO> buscarPorEspecialidade(String especialidade) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement("SELECT * FROM mecanico WHERE especialidade ILIKE ? ORDER BY nome_completo");
            st.setString(1, "%" + especialidade + "%");
            rs = st.executeQuery();
            List<MecanicoDTO> lista = new ArrayList<>();
            while (rs.next()) lista.add(instanciar(rs));
            return lista;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    public List<MecanicoDTO> buscarAtivos() throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement("SELECT * FROM mecanico WHERE situacao = 'ATIVO' ORDER BY nome_completo");
            rs = st.executeQuery();
            List<MecanicoDTO> lista = new ArrayList<>();
            while (rs.next()) lista.add(instanciar(rs));
            return lista;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    @Override
    public int atualizar(MecanicoDTO m) throws SQLException {
        PreparedStatement st = null;
        try {
            st = conn.prepareStatement(
                "UPDATE mecanico SET nome_completo = ?, cpf = ?, telefone = ?, especialidade = ?, data_contratacao = ?, situacao = ? WHERE codigo = ?"
            );
            st.setString(1, m.getNomeCompleto());
            st.setString(2, m.getCpf());
            st.setString(3, m.getTelefone());
            st.setString(4, m.getEspecialidade());
            st.setDate(5, Date.valueOf(m.getDataContratacao()));
            st.setString(6, m.getSituacao().name());
            st.setInt(7, m.getCodigo());
            return st.executeUpdate();
        } finally {
            BancoDados.finalizarStatement(st);
        }
    }

    public int alterarSituacao(int codigo, SituacaoMecanico situacao) throws SQLException {
        PreparedStatement st = null;
        try {
            st = conn.prepareStatement("UPDATE mecanico SET situacao = ? WHERE codigo = ?");
            st.setString(1, situacao.name());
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
            st = conn.prepareStatement("DELETE FROM mecanico WHERE codigo = ?");
            st.setInt(1, codigo);
            return st.executeUpdate();
        } finally {
            BancoDados.finalizarStatement(st);
        }
    }

    public boolean possuiOrdensServico(int codigoMecanico) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement("SELECT COUNT(*) FROM os_mecanico WHERE mecanico_codigo = ?");
            st.setInt(1, codigoMecanico);
            rs = st.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    private MecanicoDTO instanciar(ResultSet rs) throws SQLException {
        MecanicoDTO m = new MecanicoDTO();
        m.setCodigo(rs.getInt("codigo"));
        m.setNomeCompleto(rs.getString("nome_completo"));
        m.setCpf(rs.getString("cpf"));
        m.setTelefone(rs.getString("telefone"));
        m.setEspecialidade(rs.getString("especialidade"));
        m.setDataContratacao(rs.getDate("data_contratacao").toLocalDate());
        m.setSituacao(SituacaoMecanico.valueOf(rs.getString("situacao")));
        return m;
    }
}