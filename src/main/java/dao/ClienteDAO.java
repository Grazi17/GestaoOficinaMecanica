package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import dto.ClienteDTO;

public class ClienteDAO implements DAO<ClienteDTO, Integer> {

    private Connection conn;

    public ClienteDAO(Connection conn) {
        this.conn = conn;
    }

    @Override
    public int cadastrar(ClienteDTO cliente) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement(
                "INSERT INTO cliente (nome_completo, cpf, telefone, email, data_nascimento) VALUES (?, ?, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS
            );
            st.setString(1, cliente.getNomeCompleto());
            st.setString(2, cliente.getCpf());
            st.setString(3, cliente.getTelefone());
            st.setString(4, cliente.getEmail());
            st.setDate(5, Date.valueOf(cliente.getDataNascimento()));
            int linhas = st.executeUpdate();
            rs = st.getGeneratedKeys();
            if (rs.next()) cliente.setCodigo(rs.getInt(1));
            return linhas;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    @Override
    public List<ClienteDTO> buscarTodos() throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement("SELECT * FROM cliente ORDER BY nome_completo");
            rs = st.executeQuery();
            List<ClienteDTO> lista = new ArrayList<>();
            while (rs.next()) lista.add(instanciar(rs));
            return lista;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    @Override
    public ClienteDTO buscarPorCodigo(Integer codigo) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement("SELECT * FROM cliente WHERE codigo = ?");
            st.setInt(1, codigo);
            rs = st.executeQuery();
            return rs.next() ? instanciar(rs) : null;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    public ClienteDTO buscarPorCpf(String cpf) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement("SELECT * FROM cliente WHERE cpf = ?");
            st.setString(1, cpf);
            rs = st.executeQuery();
            return rs.next() ? instanciar(rs) : null;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    @Override
    public int atualizar(ClienteDTO cliente) throws SQLException {
        PreparedStatement st = null;
        try {
            st = conn.prepareStatement(
                "UPDATE cliente SET nome_completo = ?, cpf = ?, telefone = ?, email = ?, data_nascimento = ? WHERE codigo = ?"
            );
            st.setString(1, cliente.getNomeCompleto());
            st.setString(2, cliente.getCpf());
            st.setString(3, cliente.getTelefone());
            st.setString(4, cliente.getEmail());
            st.setDate(5, Date.valueOf(cliente.getDataNascimento()));
            st.setInt(6, cliente.getCodigo());
            return st.executeUpdate();
        } finally {
            BancoDados.finalizarStatement(st);
        }
    }

    @Override
    public int excluir(Integer codigo) throws SQLException {
        PreparedStatement st = null;
        try {
            st = conn.prepareStatement("DELETE FROM cliente WHERE codigo = ?");
            st.setInt(1, codigo);
            return st.executeUpdate();
        } finally {
            BancoDados.finalizarStatement(st);
        }
    }

    public boolean possuiVinculos(int codigoCliente) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            st = conn.prepareStatement("SELECT COUNT(*) FROM veiculo WHERE cliente_codigo = ?");
            st.setInt(1, codigoCliente);
            rs = st.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    private ClienteDTO instanciar(ResultSet rs) throws SQLException {
        ClienteDTO c = new ClienteDTO();
        c.setCodigo(rs.getInt("codigo"));
        c.setNomeCompleto(rs.getString("nome_completo"));
        c.setCpf(rs.getString("cpf"));
        c.setTelefone(rs.getString("telefone"));
        c.setEmail(rs.getString("email"));
        c.setDataNascimento(rs.getDate("data_nascimento").toLocalDate());
        return c;
    }
}