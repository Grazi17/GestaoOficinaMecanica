package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import dto.ClienteDTO;
import dto.VeiculoDTO;

public class VeiculoDAO implements DAO<VeiculoDTO, Integer> {

    private static final String SELECT_BASE =
        "SELECT v.*, c.nome_completo, c.cpf, c.telefone " +
        "FROM veiculo v INNER JOIN cliente c ON v.cliente_codigo = c.codigo ";

    private Connection conn;

    public VeiculoDAO(Connection conn) {
        this.conn = conn;
    }

    @Override
    public int cadastrar(VeiculoDTO v) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement(
                "INSERT INTO veiculo (cliente_codigo, placa, marca, modelo, ano_fabricacao, cor, quilometragem_atual) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS
            );
            st.setInt(1, v.getCliente().getCodigo());
            st.setString(2, v.getPlaca());
            st.setString(3, v.getMarca());
            st.setString(4, v.getModelo());
            st.setInt(5, v.getAnoFabricacao());
            st.setString(6, v.getCor());
            st.setInt(7, v.getQuilometragemAtual());
            int linhas = st.executeUpdate();
            rs = st.getGeneratedKeys();
            if (rs.next()) v.setCodigo(rs.getInt(1));
            return linhas;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    @Override
    public List<VeiculoDTO> buscarTodos() throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement(SELECT_BASE + "ORDER BY v.modelo");
            rs = st.executeQuery();
            List<VeiculoDTO> lista = new ArrayList<>();
            while (rs.next()) lista.add(instanciar(rs));
            return lista;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    @Override
    public VeiculoDTO buscarPorCodigo(Integer codigo) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement(SELECT_BASE + "WHERE v.codigo = ?");
            st.setInt(1, codigo);
            rs = st.executeQuery();
            return rs.next() ? instanciar(rs) : null;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    public VeiculoDTO buscarPorPlaca(String placa) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement(SELECT_BASE + "WHERE UPPER(v.placa) = UPPER(?)");
            st.setString(1, placa);
            rs = st.executeQuery();
            return rs.next() ? instanciar(rs) : null;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    public List<VeiculoDTO> buscarPorCpfProprietario(String cpf) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement(SELECT_BASE + "WHERE c.cpf = ? ORDER BY v.modelo");
            st.setString(1, cpf);
            rs = st.executeQuery();
            List<VeiculoDTO> lista = new ArrayList<>();
            while (rs.next()) lista.add(instanciar(rs));
            return lista;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    public List<VeiculoDTO> buscarPorCliente(int codigoCliente) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement(SELECT_BASE + "WHERE v.cliente_codigo = ? ORDER BY v.modelo");
            st.setInt(1, codigoCliente);
            rs = st.executeQuery();
            List<VeiculoDTO> lista = new ArrayList<>();
            while (rs.next()) lista.add(instanciar(rs));
            return lista;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    @Override
    public int atualizar(VeiculoDTO v) throws SQLException {
        PreparedStatement st = null;
        try {
            st = conn.prepareStatement(
                "UPDATE veiculo SET placa = ?, marca = ?, modelo = ?, ano_fabricacao = ?, cor = ?, quilometragem_atual = ? " +
                "WHERE codigo = ?"
            );
            st.setString(1, v.getPlaca());
            st.setString(2, v.getMarca());
            st.setString(3, v.getModelo());
            st.setInt(4, v.getAnoFabricacao());
            st.setString(5, v.getCor());
            st.setInt(6, v.getQuilometragemAtual());
            st.setInt(7, v.getCodigo());
            return st.executeUpdate();
        } finally {
            BancoDados.finalizarStatement(st);
        }
    }

    @Override
    public int excluir(Integer codigo) throws SQLException {
        PreparedStatement st = null;
        try {
            st = conn.prepareStatement("DELETE FROM veiculo WHERE codigo = ?");
            st.setInt(1, codigo);
            return st.executeUpdate();
        } finally {
            BancoDados.finalizarStatement(st);
        }
    }

    public boolean possuiOrdensServico(int codigoVeiculo) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement("SELECT COUNT(*) FROM ordem_servico WHERE veiculo_codigo = ?");
            st.setInt(1, codigoVeiculo);
            rs = st.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    private VeiculoDTO instanciar(ResultSet rs) throws SQLException {
        ClienteDTO c = new ClienteDTO();
        c.setCodigo(rs.getInt("cliente_codigo"));
        c.setNomeCompleto(rs.getString("nome_completo"));
        c.setCpf(rs.getString("cpf"));
        c.setTelefone(rs.getString("telefone"));

        VeiculoDTO v = new VeiculoDTO();
        v.setCodigo(rs.getInt("codigo"));
        v.setCliente(c);
        v.setPlaca(rs.getString("placa"));
        v.setMarca(rs.getString("marca"));
        v.setModelo(rs.getString("modelo"));
        v.setAnoFabricacao(rs.getInt("ano_fabricacao"));
        v.setCor(rs.getString("cor"));
        v.setQuilometragemAtual(rs.getInt("quilometragem_atual"));
        return v;
    }
}