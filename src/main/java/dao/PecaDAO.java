package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import dto.PecaDTO;

public class PecaDAO implements DAO<PecaDTO, Integer> {

    private Connection conn;

    public PecaDAO(Connection conn) {
        this.conn = conn;
    }

    @Override
    public int cadastrar(PecaDTO p) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement(
                "INSERT INTO peca (nome, descricao, fabricante, preco_unitario, quantidade_disponivel) VALUES (?, ?, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS
            );
            st.setString(1, p.getNome());
            st.setString(2, p.getDescricao());
            st.setString(3, p.getFabricante());
            st.setDouble(4, p.getPrecoUnitario());
            st.setInt(5, p.getQuantidadeDisponivel());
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
    public List<PecaDTO> buscarTodos() throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement("SELECT * FROM peca ORDER BY nome");
            rs = st.executeQuery();
            List<PecaDTO> lista = new ArrayList<>();
            while (rs.next()) lista.add(instanciar(rs));
            return lista;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    @Override
    public PecaDTO buscarPorCodigo(Integer codigo) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement("SELECT * FROM peca WHERE codigo = ?");
            st.setInt(1, codigo);
            rs = st.executeQuery();
            return rs.next() ? instanciar(rs) : null;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    @Override
    public int atualizar(PecaDTO p) throws SQLException {
        PreparedStatement st = null;
        try {
            st = conn.prepareStatement(
                "UPDATE peca SET nome = ?, descricao = ?, fabricante = ?, preco_unitario = ?, quantidade_disponivel = ? WHERE codigo = ?"
            );
            st.setString(1, p.getNome());
            st.setString(2, p.getDescricao());
            st.setString(3, p.getFabricante());
            st.setDouble(4, p.getPrecoUnitario());
            st.setInt(5, p.getQuantidadeDisponivel());
            st.setInt(6, p.getCodigo());
            return st.executeUpdate();
        } finally {
            BancoDados.finalizarStatement(st);
        }
    }

    public int baixarEstoque(int codigoPeca, int quantidade) throws SQLException {
        PreparedStatement st = null;
        try {
            st = conn.prepareStatement(
                "UPDATE peca SET quantidade_disponivel = quantidade_disponivel - ? WHERE codigo = ?"
            );
            st.setInt(1, quantidade);
            st.setInt(2, codigoPeca);
            return st.executeUpdate();
        } finally {
            BancoDados.finalizarStatement(st);
        }
    }

    @Override
    public int excluir(Integer codigo) throws SQLException {
        PreparedStatement st = null;
        try {
            st = conn.prepareStatement("DELETE FROM peca WHERE codigo = ?");
            st.setInt(1, codigo);
            return st.executeUpdate();
        } finally {
            BancoDados.finalizarStatement(st);
        }
    }

    public boolean possuiOrdensServico(int codigoPeca) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement("SELECT COUNT(*) FROM os_peca WHERE peca_codigo = ?");
            st.setInt(1, codigoPeca);
            rs = st.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    private PecaDTO instanciar(ResultSet rs) throws SQLException {
        PecaDTO p = new PecaDTO();
        p.setCodigo(rs.getInt("codigo"));
        p.setNome(rs.getString("nome"));
        p.setDescricao(rs.getString("descricao"));
        p.setFabricante(rs.getString("fabricante"));
        p.setPrecoUnitario(rs.getDouble("preco_unitario"));
        p.setQuantidadeDisponivel(rs.getInt("quantidade_disponivel"));
        return p;
    }
}