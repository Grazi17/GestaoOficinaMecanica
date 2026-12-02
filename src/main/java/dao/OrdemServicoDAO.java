package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import dto.ClienteDTO;
import dto.MecanicoDTO;
import dto.OrdemServicoDTO;
import dto.PecaDTO;
import dto.ServicoDTO;
import dto.VeiculoDTO;
import enums.SituacaoMecanico;
import enums.SituacaoOS;

public class OrdemServicoDAO implements DAO<OrdemServicoDTO, Integer> {

    private Connection conn;

    public OrdemServicoDAO(Connection conn) {
        this.conn = conn;
    }

    // HU 15: Abrir nova Ordem de Servico (inicia sempre como ABERTA)
    @Override
    public int cadastrar(OrdemServicoDTO os) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;

        try {
            st = conn.prepareStatement(
                "INSERT INTO ordem_servico " +
                "(veiculo_codigo, data_entrada, quilometragem_veiculo, descricao_problemas, " +
                " diagnostico_inicial, observacoes, situacao, valor_total) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS
            );

            st.setInt(1, os.getVeiculo().getCodigo());
            st.setDate(2, Date.valueOf(os.getDataEntrada()));
            st.setInt(3, os.getQuilometragemVeiculo());
            st.setString(4, os.getDescricaoProblemas());
            st.setString(5, os.getDiagnosticoInicial());
            st.setString(6, os.getObservacoes());
            st.setString(7, SituacaoOS.ABERTA.name());
            st.setDouble(8, 0.0);

            int linhas = st.executeUpdate();

            rs = st.getGeneratedKeys();
            if (rs.next()) {
                os.setCodigo(rs.getInt(1));
                os.setSituacao(SituacaoOS.ABERTA);
            }
            return linhas;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    // Listar todas as Ordens de Servico com dados do veiculo e cliente
    @Override
    public List<OrdemServicoDTO> buscarTodos() throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;

        try {
            st = conn.prepareStatement(
                "SELECT os.*, v.placa, v.marca, v.modelo, v.ano_fabricacao, v.cor, v.quilometragem_atual, " +
                "       c.codigo AS cliente_codigo, c.nome_completo, c.cpf, c.telefone " +
                "FROM ordem_servico os " +
                "INNER JOIN veiculo v ON os.veiculo_codigo = v.codigo " +
                "INNER JOIN cliente c ON v.cliente_codigo = c.codigo " +
                "ORDER BY os.codigo DESC"
            );
            rs = st.executeQuery();

            List<OrdemServicoDTO> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(instanciarOrdemServico(rs));
            }
            return lista;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    // Buscar Ordem de Servico pelo codigo
    @Override
    public OrdemServicoDTO buscarPorCodigo(Integer codigo) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;

        try {
            st = conn.prepareStatement(
                "SELECT os.*, v.placa, v.marca, v.modelo, v.ano_fabricacao, v.cor, v.quilometragem_atual, " +
                "       c.codigo AS cliente_codigo, c.nome_completo, c.cpf, c.telefone " +
                "FROM ordem_servico os " +
                "INNER JOIN veiculo v ON os.veiculo_codigo = v.codigo " +
                "INNER JOIN cliente c ON v.cliente_codigo = c.codigo " +
                "WHERE os.codigo = ?"
            );
            st.setInt(1, codigo);
            rs = st.executeQuery();

            if (rs.next()) {
                return instanciarOrdemServico(rs);
            }
            return null;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    // Atualizar dados descritivos da OS
    @Override
    public int atualizar(OrdemServicoDTO os) throws SQLException {
        PreparedStatement st = null;

        try {
            st = conn.prepareStatement(
                "UPDATE ordem_servico " +
                "SET quilometragem_veiculo = ?, descricao_problemas = ?, diagnostico_inicial = ?, " +
                "    observacoes = ?, data_ultima_alteracao = CURRENT_TIMESTAMP " +
                "WHERE codigo = ?"
            );

            st.setInt(1, os.getQuilometragemVeiculo());
            st.setString(2, os.getDescricaoProblemas());
            st.setString(3, os.getDiagnosticoInicial());
            st.setString(4, os.getObservacoes());
            st.setInt(5, os.getCodigo());

            return st.executeUpdate();
        } finally {
            BancoDados.finalizarStatement(st);
        }
    }

    // Excluir OS pelo codigo (uso restrito pelo contrato DAO)
    @Override
    public int excluir(Integer codigo) throws SQLException {
        PreparedStatement st = null;

        try {
            st = conn.prepareStatement("DELETE FROM ordem_servico WHERE codigo = ?");
            st.setInt(1, codigo);
            return st.executeUpdate();
        } finally {
            BancoDados.finalizarStatement(st);
        }
    }

    // HU 19 e 20: Buscar Ordens de Servico por situacao (ex: listar apenas CONCLUIDA para pagamento)
    public List<OrdemServicoDTO> buscarPorSituacao(SituacaoOS situacao) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;

        try {
            st = conn.prepareStatement(
                "SELECT os.*, v.placa, v.marca, v.modelo, v.ano_fabricacao, v.cor, v.quilometragem_atual, " +
                "       c.codigo AS cliente_codigo, c.nome_completo, c.cpf, c.telefone " +
                "FROM ordem_servico os " +
                "INNER JOIN veiculo v ON os.veiculo_codigo = v.codigo " +
                "INNER JOIN cliente c ON v.cliente_codigo = c.codigo " +
                "WHERE os.situacao = ? " +
                "ORDER BY os.codigo DESC"
            );
            st.setString(1, situacao.name());
            rs = st.executeQuery();

            List<OrdemServicoDTO> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(instanciarOrdemServico(rs));
            }
            return lista;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    // HU 20: Buscar Ordens de Servico por periodo e situacao opcional (para relatorios)
    public List<OrdemServicoDTO> buscarPorPeriodoESituacao(LocalDate dataInicio, LocalDate dataFim,
                                                           SituacaoOS situacao) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;

        StringBuilder sql = new StringBuilder(
            "SELECT os.*, v.placa, v.marca, v.modelo, v.ano_fabricacao, v.cor, v.quilometragem_atual, " +
            "       c.codigo AS cliente_codigo, c.nome_completo, c.cpf, c.telefone " +
            "FROM ordem_servico os " +
            "INNER JOIN veiculo v ON os.veiculo_codigo = v.codigo " +
            "INNER JOIN cliente c ON v.cliente_codigo = c.codigo " +
            "WHERE os.data_entrada BETWEEN ? AND ? "
        );

        if (situacao != null) {
            sql.append("AND os.situacao = ? ");
        }
        sql.append("ORDER BY os.data_entrada DESC, os.codigo DESC");

        try {
            st = conn.prepareStatement(sql.toString());
            st.setDate(1, Date.valueOf(dataInicio));
            st.setDate(2, Date.valueOf(dataFim));
            if (situacao != null) {
                st.setString(3, situacao.name());
            }
            rs = st.executeQuery();

            List<OrdemServicoDTO> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(instanciarOrdemServico(rs));
            }
            return lista;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    // ======================== ITENS DA ORDEM DE SERVICO (HU 16) ========================

    public void adicionarServico(int osCodigo, int servicoCodigo, double valorUnitario) throws SQLException {
        PreparedStatement st = null;

        try {
            st = conn.prepareStatement(
                "INSERT INTO os_servico (os_codigo, servico_codigo, valor_unitario) VALUES (?, ?, ?)"
            );
            st.setInt(1, osCodigo);
            st.setInt(2, servicoCodigo);
            st.setDouble(3, valorUnitario);
            st.executeUpdate();
        } finally {
            BancoDados.finalizarStatement(st);
        }
    }

    public void adicionarPeca(int osCodigo, int pecaCodigo, int quantidade, double precoUnitario) throws SQLException {
        PreparedStatement st = null;

        try {
            // Se a peca ja estiver na OS, apenas soma a quantidade
            st = conn.prepareStatement(
                "INSERT INTO os_peca (os_codigo, peca_codigo, quantidade, preco_unitario) " +
                "VALUES (?, ?, ?, ?) " +
                "ON CONFLICT (os_codigo, peca_codigo) " +
                "DO UPDATE SET quantidade = os_peca.quantidade + EXCLUDED.quantidade"
            );
            st.setInt(1, osCodigo);
            st.setInt(2, pecaCodigo);
            st.setInt(3, quantidade);
            st.setDouble(4, precoUnitario);
            st.executeUpdate();
        } finally {
            BancoDados.finalizarStatement(st);
        }
    }

    public void adicionarMecanico(int osCodigo, int mecanicoCodigo) throws SQLException {
        PreparedStatement st = null;

        try {
            st = conn.prepareStatement(
                "INSERT INTO os_mecanico (os_codigo, mecanico_codigo) VALUES (?, ?) " +
                "ON CONFLICT (os_codigo, mecanico_codigo) DO NOTHING"
            );
            st.setInt(1, osCodigo);
            st.setInt(2, mecanicoCodigo);
            st.executeUpdate();
        } finally {
            BancoDados.finalizarStatement(st);
        }
    }

    // Recalcula e persiste o valor total estimado (servicos + pecas)
    public double recalcularValorTotal(int osCodigo) throws SQLException {
        PreparedStatement stUpdate = null;
        PreparedStatement stSelect = null;
        ResultSet rs = null;

        try {
            stUpdate = conn.prepareStatement(
                "UPDATE ordem_servico " +
                "SET valor_total = " +
                "    COALESCE((SELECT SUM(valor_unitario) FROM os_servico WHERE os_codigo = ?), 0) + " +
                "    COALESCE((SELECT SUM(quantidade * preco_unitario) FROM os_peca WHERE os_codigo = ?), 0), " +
                "    data_ultima_alteracao = CURRENT_TIMESTAMP " +
                "WHERE codigo = ?"
            );
            stUpdate.setInt(1, osCodigo);
            stUpdate.setInt(2, osCodigo);
            stUpdate.setInt(3, osCodigo);
            stUpdate.executeUpdate();

            stSelect = conn.prepareStatement("SELECT valor_total FROM ordem_servico WHERE codigo = ?");
            stSelect.setInt(1, osCodigo);
            rs = stSelect.executeQuery();

            if (rs.next()) {
                return rs.getDouble("valor_total");
            }
            return 0.0;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(stSelect);
            BancoDados.finalizarStatement(stUpdate);
        }
    }

    public List<ServicoDTO> buscarServicosDaOS(int osCodigo) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;

        try {
            st = conn.prepareStatement(
                "SELECT s.codigo, s.nome, s.descricao, oss.valor_unitario, s.tempo_estimado_minutos, s.ativo " +
                "FROM os_servico oss " +
                "INNER JOIN servico s ON oss.servico_codigo = s.codigo " +
                "WHERE oss.os_codigo = ? ORDER BY s.nome"
            );
            st.setInt(1, osCodigo);
            rs = st.executeQuery();

            List<ServicoDTO> lista = new ArrayList<>();
            while (rs.next()) {
                ServicoDTO servico = new ServicoDTO();
                servico.setCodigo(rs.getInt("codigo"));
                servico.setNome(rs.getString("nome"));
                servico.setDescricao(rs.getString("descricao"));
                servico.setValorMaoObra(rs.getDouble("valor_unitario"));
                servico.setTempoEstimadoMinutos(rs.getInt("tempo_estimado_minutos"));
                servico.setAtivo(rs.getBoolean("ativo"));
                lista.add(servico);
            }
            return lista;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    // Retorna as pecas vinculadas a OS (no campo quantidadeDisponivel vai a quantidade usada na OS)
    public List<PecaDTO> buscarPecasDaOS(int osCodigo) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;

        try {
            st = conn.prepareStatement(
                "SELECT p.codigo, p.nome, p.descricao, p.fabricante, op.preco_unitario, op.quantidade " +
                "FROM os_peca op " +
                "INNER JOIN peca p ON op.peca_codigo = p.codigo " +
                "WHERE op.os_codigo = ? ORDER BY p.nome"
            );
            st.setInt(1, osCodigo);
            rs = st.executeQuery();

            List<PecaDTO> lista = new ArrayList<>();
            while (rs.next()) {
                PecaDTO peca = new PecaDTO();
                peca.setCodigo(rs.getInt("codigo"));
                peca.setNome(rs.getString("nome"));
                peca.setDescricao(rs.getString("descricao"));
                peca.setFabricante(rs.getString("fabricante"));
                peca.setPrecoUnitario(rs.getDouble("preco_unitario"));
                peca.setQuantidadeDisponivel(rs.getInt("quantidade"));
                lista.add(peca);
            }
            return lista;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    public List<MecanicoDTO> buscarMecanicosDaOS(int osCodigo) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;

        try {
            st = conn.prepareStatement(
                "SELECT m.* FROM os_mecanico om " +
                "INNER JOIN mecanico m ON om.mecanico_codigo = m.codigo " +
                "WHERE om.os_codigo = ? ORDER BY m.nome_completo"
            );
            st.setInt(1, osCodigo);
            rs = st.executeQuery();

            List<MecanicoDTO> lista = new ArrayList<>();
            while (rs.next()) {
                MecanicoDTO mec = new MecanicoDTO();
                mec.setCodigo(rs.getInt("codigo"));
                mec.setNomeCompleto(rs.getString("nome_completo"));
                mec.setCpf(rs.getString("cpf"));
                mec.setTelefone(rs.getString("telefone"));
                mec.setEspecialidade(rs.getString("especialidade"));
                mec.setDataContratacao(rs.getDate("data_contratacao").toLocalDate());
                mec.setSituacao(SituacaoMecanico.valueOf(rs.getString("situacao")));
                lista.add(mec);
            }
            return lista;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    // HU 14: Verificar quantidade comprometida em OS ainda nao finalizadas
    public int buscarQuantidadeComprometidaPeca(int pecaCodigo) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;

        try {
            st = conn.prepareStatement(
                "SELECT COALESCE(SUM(op.quantidade), 0) AS total " +
                "FROM os_peca op " +
                "INNER JOIN ordem_servico os ON op.os_codigo = os.codigo " +
                "WHERE op.peca_codigo = ? " +
                "  AND os.situacao NOT IN ('CONCLUIDA', 'CANCELADA')"
            );
            st.setInt(1, pecaCodigo);
            rs = st.executeQuery();

            if (rs.next()) {
                return rs.getInt("total");
            }
            return 0;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    // ======================== SITUACAO, HISTORICO E CANCELAMENTO (HU 17 e 18) ========================

    // HU 17: Atualizar situacao da OS e gravar data_inicio_execucao quando iniciar
    public int atualizarSituacao(int osCodigo, SituacaoOS novaSituacao, String observacoes) throws SQLException {
        PreparedStatement st = null;

        try {
            st = conn.prepareStatement(
                "UPDATE ordem_servico " +
                "SET situacao = ?, " +
                "    observacoes = COALESCE(?, observacoes), " +
                "    data_inicio_execucao = CASE " +
                "        WHEN ? = 'EM_EXECUCAO' AND data_inicio_execucao IS NULL THEN CURRENT_TIMESTAMP " +
                "        ELSE data_inicio_execucao " +
                "    END, " +
                "    data_ultima_alteracao = CURRENT_TIMESTAMP " +
                "WHERE codigo = ?"
            );

            st.setString(1, novaSituacao.name());
            st.setString(2, (observacoes != null && !observacoes.trim().isEmpty()) ? observacoes.trim() : null);
            st.setString(3, novaSituacao.name());
            st.setInt(4, osCodigo);

            return st.executeUpdate();
        } finally {
            BancoDados.finalizarStatement(st);
        }
    }

    // HU 17: Registrar data, hora e observacao de cada alteracao de situacao
    public void registrarHistorico(int osCodigo, SituacaoOS situacaoAnterior,
                                   SituacaoOS situacaoNova, String observacao) throws SQLException {
        PreparedStatement st = null;

        try {
            st = conn.prepareStatement(
                "INSERT INTO os_historico (os_codigo, situacao_anterior, situacao_nova, data_hora, observacao) " +
                "VALUES (?, ?, ?, CURRENT_TIMESTAMP, ?)"
            );
            st.setInt(1, osCodigo);
            st.setString(2, situacaoAnterior != null ? situacaoAnterior.name() : null);
            st.setString(3, situacaoNova.name());
            st.setString(4, observacao);
            st.executeUpdate();
        } finally {
            BancoDados.finalizarStatement(st);
        }
    }

    public List<String> buscarHistorico(int osCodigo) throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;

        try {
            st = conn.prepareStatement(
                "SELECT situacao_anterior, situacao_nova, data_hora, observacao " +
                "FROM os_historico WHERE os_codigo = ? ORDER BY data_hora ASC"
            );
            st.setInt(1, osCodigo);
            rs = st.executeQuery();

            List<String> historico = new ArrayList<>();
            while (rs.next()) {
                String ant = rs.getString("situacao_anterior");
                String nova = rs.getString("situacao_nova");
                Timestamp dataHora = rs.getTimestamp("data_hora");
                String obs = rs.getString("observacao");

                historico.add(String.format(
                    "[%s] %s -> %s | Obs: %s",
                    dataHora.toLocalDateTime().toString().replace("T", " "),
                    (ant != null ? ant : "INICIO"),
                    nova,
                    (obs != null ? obs : "-")
                ));
            }
            return historico;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    // HU 18: Cancelar OS registrando o motivo
    public int cancelar(int osCodigo, String motivoCancelamento) throws SQLException {
        PreparedStatement st = null;

        try {
            st = conn.prepareStatement(
                "UPDATE ordem_servico " +
                "SET situacao = 'CANCELADA', motivo_cancelamento = ?, data_ultima_alteracao = CURRENT_TIMESTAMP " +
                "WHERE codigo = ?"
            );
            st.setString(1, motivoCancelamento);
            st.setInt(2, osCodigo);
            return st.executeUpdate();
        } finally {
            BancoDados.finalizarStatement(st);
        }
    }

    // HU 18: Devolver ao estoque as pecas reservadas para a OS cancelada
    public int liberarPecasDaOS(int osCodigo) throws SQLException {
        PreparedStatement st = null;

        try {
            st = conn.prepareStatement(
                "UPDATE peca p " +
                "SET quantidade_disponivel = p.quantidade_disponivel + op.quantidade " +
                "FROM os_peca op " +
                "WHERE p.codigo = op.peca_codigo AND op.os_codigo = ?"
            );
            st.setInt(1, osCodigo);
            return st.executeUpdate();
        } finally {
            BancoDados.finalizarStatement(st);
        }
    }

    // ======================== MONITORAMENTO EM THREAD (HU 22) ========================

    public List<String> buscarOrdensAtrasadas() throws SQLException {
        PreparedStatement st = null;
        ResultSet rs = null;

        String sql =
            "SELECT os.codigo, v.placa, v.modelo, " +
            "       SUM(s.tempo_estimado_minutos) AS tempo_estimado, " +
            "       FLOOR(EXTRACT(EPOCH FROM (CURRENT_TIMESTAMP - os.data_inicio_execucao)) / 60) AS tempo_decorrido " +
            "FROM ordem_servico os " +
            "INNER JOIN veiculo v ON os.veiculo_codigo = v.codigo " +
            "INNER JOIN os_servico oss ON os.codigo = oss.os_codigo " +
            "INNER JOIN servico s ON oss.servico_codigo = s.codigo " +
            "WHERE os.situacao = 'EM_EXECUCAO' " +
            "  AND os.data_inicio_execucao IS NOT NULL " +
            "GROUP BY os.codigo, v.placa, v.modelo, os.data_inicio_execucao " +
            "HAVING EXTRACT(EPOCH FROM (CURRENT_TIMESTAMP - os.data_inicio_execucao)) / 60 > SUM(s.tempo_estimado_minutos) " +
            "ORDER BY os.codigo";

        try {
            st = conn.prepareStatement(sql);
            rs = st.executeQuery();

            List<String> atrasadas = new ArrayList<>();
            while (rs.next()) {
                int codigo = rs.getInt("codigo");
                String placa = rs.getString("placa");
                String modelo = rs.getString("modelo");
                int estimado = rs.getInt("tempo_estimado");
                int decorrido = rs.getInt("tempo_decorrido");

                atrasadas.add(String.format(
                    "OS #%d (%s - %s): %d min decorridos / %d min estimados",
                    codigo, placa, modelo, decorrido, estimado
                ));
            }
            return atrasadas;
        } finally {
            BancoDados.finalizarResultSet(rs);
            BancoDados.finalizarStatement(st);
        }
    }

    // ======================== AUXILIAR ========================

    private OrdemServicoDTO instanciarOrdemServico(ResultSet rs) throws SQLException {
        ClienteDTO cliente = new ClienteDTO();
        cliente.setCodigo(rs.getInt("cliente_codigo"));
        cliente.setNomeCompleto(rs.getString("nome_completo"));
        cliente.setCpf(rs.getString("cpf"));
        cliente.setTelefone(rs.getString("telefone"));

        VeiculoDTO veiculo = new VeiculoDTO();
        veiculo.setCodigo(rs.getInt("veiculo_codigo"));
        veiculo.setCliente(cliente);
        veiculo.setPlaca(rs.getString("placa"));
        veiculo.setMarca(rs.getString("marca"));
        veiculo.setModelo(rs.getString("modelo"));
        veiculo.setAnoFabricacao(rs.getInt("ano_fabricacao"));
        veiculo.setCor(rs.getString("cor"));
        veiculo.setQuilometragemAtual(rs.getInt("quilometragem_atual"));

        OrdemServicoDTO os = new OrdemServicoDTO();
        os.setCodigo(rs.getInt("codigo"));
        os.setVeiculo(veiculo);
        os.setDataEntrada(rs.getDate("data_entrada").toLocalDate());
        os.setQuilometragemVeiculo(rs.getInt("quilometragem_veiculo"));
        os.setDescricaoProblemas(rs.getString("descricao_problemas"));
        os.setDiagnosticoInicial(rs.getString("diagnostico_inicial"));
        os.setObservacoes(rs.getString("observacoes"));
        os.setSituacao(SituacaoOS.valueOf(rs.getString("situacao")));
        os.setMotivoCancelamento(rs.getString("motivo_cancelamento"));
        os.setValorTotal(rs.getDouble("valor_total"));

        Timestamp inicioExec = rs.getTimestamp("data_inicio_execucao");
        if (inicioExec != null) {
            os.setDataInicioExecucao(inicioExec.toLocalDateTime());
        }

        Timestamp ultimaAlt = rs.getTimestamp("data_ultima_alteracao");
        if (ultimaAlt != null) {
            os.setDataUltimaAlteracao(ultimaAlt.toLocalDateTime());
        }

        return os;
    }
}