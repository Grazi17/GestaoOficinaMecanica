package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import dto.ClienteDTO;
import dto.MecanicoDTO;
import dto.OrdemServicoDTO;
import dto.PecaDTO;
import dto.ServicoDTO;
import dto.VeiculoDTO;
import enums.SituacaoOS;
import service.ClienteService;
import service.MecanicoService;
import service.OrdemServicoService;
import service.PecaService;
import service.ServicoService;
import service.VeiculoService;

public class OrdemServicoWindow extends JFrame {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FMT_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private JTabbedPane abas;

    // Aba 1: Abertura e listagem (HU 15)
    private JComboBox<ClienteDTO> cbCliente;
    private JComboBox<VeiculoDTO> cbVeiculo;
    private JTextField txtDataEntrada, txtKm, txtProblemas, txtDiagnostico, txtObsAbertura;
    private JTable tblOrdens;

    // Aba 2: Itens, situacao e cancelamento (HUs 16, 17 e 18)
    private JLabel lblOsSelecionada;
    private JComboBox<ServicoDTO> cbServicos;
    private JComboBox<PecaDTO> cbPecas;
    private JTextField txtQtdPeca;
    private JComboBox<MecanicoDTO> cbMecanicos;
    private JComboBox<SituacaoOS> cbNovaSituacao;
    private JTextField txtObsSituacao;
    private JTextArea txtResumoItens, txtHistorico;

    private int osSelecionadaCodigo = -1;

    private final ClienteService clienteService = new ClienteService();
    private final VeiculoService veiculoService = new VeiculoService();
    private final ServicoService servicoService = new ServicoService();
    private final PecaService pecaService = new PecaService();
    private final MecanicoService mecanicoService = new MecanicoService();
    private final OrdemServicoService osService = new OrdemServicoService();

    public OrdemServicoWindow() {
        initComponents();
        carregarCombosAbertura();
        carregarCombosGerenciamento();
        carregarTabelaOS();
    }

    private void initComponents() {
        setTitle("Gestão de Ordens de Serviço");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(960, 640);
        setLocationRelativeTo(null);

        abas = new JTabbedPane();
        abas.addTab("1. Abrir / Listar Ordens de Serviço", criarAbaAbertura());
        abas.addTab("2. Itens, Situação e Cancelamento", criarAbaGerenciamento());
        add(abas, BorderLayout.CENTER);
    }

    private JPanel criarAbaAbertura() {
        JPanel painel = new JPanel(new BorderLayout(8, 8));
        painel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel form = new JPanel(new GridLayout(4, 4, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Abrir Nova Ordem de Serviço"));

        cbCliente = new JComboBox<>();
        cbCliente.addActionListener(e -> carregarVeiculosDoCliente());
        cbVeiculo = new JComboBox<>();
        txtDataEntrada = new JTextField(LocalDate.now().format(FMT_DATA));
        txtKm = new JTextField();
        txtProblemas = new JTextField();
        txtDiagnostico = new JTextField();
        txtObsAbertura = new JTextField();

        form.add(new JLabel("Cliente:"));
        form.add(cbCliente);
        form.add(new JLabel("Veículo:"));
        form.add(cbVeiculo);

        form.add(new JLabel("Data Entrada (dd/MM/yyyy):"));
        form.add(txtDataEntrada);
        form.add(new JLabel("Quilometragem:"));
        form.add(txtKm);

        form.add(new JLabel("Problemas Relatados:"));
        form.add(txtProblemas);
        form.add(new JLabel("Diagnóstico Inicial:"));
        form.add(txtDiagnostico);

        form.add(new JLabel("Observações:"));
        form.add(txtObsAbertura);
        JButton btnAbrirOS = new JButton("Abrir Ordem de Serviço");
        btnAbrirOS.addActionListener(e -> abrirOS());
        form.add(btnAbrirOS);
        JButton btnGerenciar = new JButton("Gerenciar OS Selecionada");
        btnGerenciar.addActionListener(e -> abrirAbaGerenciamento());
        form.add(btnGerenciar);

        painel.add(form, BorderLayout.NORTH);

        tblOrdens = new JTable(new DefaultTableModel(
            new Object[][] {},
            new String[] { "OS #", "Data Entrada", "Cliente", "Veículo", "Situação", "Valor Total (R$)", "Problemas" }
        ) {
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        });

        tblOrdens.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int linha = tblOrdens.getSelectedRow();
                if (linha >= 0) {
                    osSelecionadaCodigo = Integer.parseInt(tblOrdens.getValueAt(linha, 0).toString());
                    if (e.getClickCount() == 2) {
                        abrirAbaGerenciamento();
                    }
                }
            }
        });

        painel.add(new JScrollPane(tblOrdens), BorderLayout.CENTER);
        return painel;
    }

    private JPanel criarAbaGerenciamento() {
        JPanel painel = new JPanel(new BorderLayout(8, 8));
        painel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        lblOsSelecionada = new JLabel("Selecione uma Ordem de Serviço na aba 1.");
        lblOsSelecionada.setFont(new Font("SansSerif", Font.BOLD, 14));
        painel.add(lblOsSelecionada, BorderLayout.NORTH);

        // Painel de inclusao de itens + alteracao de situacao
        JPanel controles = new JPanel(new GridLayout(4, 1, 6, 6));

        // Servico
        JPanel pServ = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pServ.setBorder(BorderFactory.createTitledBorder("Adicionar Serviço (apenas ativos)"));
        cbServicos = new JComboBox<>();
        JButton btnAddServ = new JButton("Adicionar Serviço");
        btnAddServ.addActionListener(e -> adicionarServico());
        pServ.add(cbServicos);
        pServ.add(btnAddServ);

        // Peca
        JPanel pPeca = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pPeca.setBorder(BorderFactory.createTitledBorder("Adicionar Peça (valida estoque)"));
        cbPecas = new JComboBox<>();
        txtQtdPeca = new JTextField("1", 5);
        JButton btnAddPeca = new JButton("Adicionar Peça");
        btnAddPeca.addActionListener(e -> adicionarPeca());
        pPeca.add(cbPecas);
        pPeca.add(new JLabel("Qtd:"));
        pPeca.add(txtQtdPeca);
        pPeca.add(btnAddPeca);

        // Mecanico
        JPanel pMec = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pMec.setBorder(BorderFactory.createTitledBorder("Atribuir Mecânico (apenas ativos)"));
        cbMecanicos = new JComboBox<>();
        JButton btnAddMec = new JButton("Atribuir Mecânico");
        btnAddMec.addActionListener(e -> adicionarMecanico());
        pMec.add(cbMecanicos);
        pMec.add(btnAddMec);

        // Situacao e Cancelamento (HUs 17 e 18)
        JPanel pSit = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pSit.setBorder(BorderFactory.createTitledBorder("Alterar Situação / Cancelar OS"));
        cbNovaSituacao = new JComboBox<>(new SituacaoOS[] {
            SituacaoOS.EM_EXECUCAO, SituacaoOS.AGUARDANDO_PECAS, SituacaoOS.CONCLUIDA
        });
        txtObsSituacao = new JTextField(22);
        JButton btnAtualizarSit = new JButton("Atualizar Situação");
        btnAtualizarSit.addActionListener(e -> atualizarSituacao());
        JButton btnCancelar = new JButton("Cancelar OS");
        btnCancelar.addActionListener(e -> cancelarOS());

        pSit.add(new JLabel("Nova Situação:"));
        pSit.add(cbNovaSituacao);
        pSit.add(new JLabel("Obs:"));
        pSit.add(txtObsSituacao);
        pSit.add(btnAtualizarSit);
        pSit.add(btnCancelar);

        controles.add(pServ);
        controles.add(pPeca);
        controles.add(pMec);
        controles.add(pSit);

        // Resumo dos itens e historico
        JPanel detalhes = new JPanel(new GridLayout(1, 2, 8, 8));
        txtResumoItens = new JTextArea();
        txtResumoItens.setEditable(false);
        JScrollPane spItens = new JScrollPane(txtResumoItens);
        spItens.setBorder(BorderFactory.createTitledBorder("Serviços, Peças e Mecânicos da OS"));

        txtHistorico = new JTextArea();
        txtHistorico.setEditable(false);
        JScrollPane spHist = new JScrollPane(txtHistorico);
        spHist.setBorder(BorderFactory.createTitledBorder("Histórico de Situações (Data/Hora)"));

        detalhes.add(spItens);
        detalhes.add(spHist);

        JPanel centro = new JPanel(new BorderLayout(8, 8));
        centro.add(controles, BorderLayout.NORTH);
        centro.add(detalhes, BorderLayout.CENTER);
        painel.add(centro, BorderLayout.CENTER);

        return painel;
    }

    private void carregarCombosAbertura() {
        try {
            cbCliente.removeAllItems();
            for (ClienteDTO c : clienteService.buscarTodos()) {
                cbCliente.addItem(c);
            }
            carregarVeiculosDoCliente();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar clientes: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void carregarVeiculosDoCliente() {
        try {
            cbVeiculo.removeAllItems();
            ClienteDTO c = (ClienteDTO) cbCliente.getSelectedItem();
            if (c != null) {
                for (VeiculoDTO v : veiculoService.buscarPorCliente(c.getCodigo())) {
                    cbVeiculo.addItem(v);
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar veículos: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void carregarCombosGerenciamento() {
        try {
            cbServicos.removeAllItems();
            for (ServicoDTO s : servicoService.buscarAtivos()) {
                cbServicos.addItem(s);
            }

            cbPecas.removeAllItems();
            for (PecaDTO p : pecaService.buscarTodos()) {
                cbPecas.addItem(p);
            }

            cbMecanicos.removeAllItems();
            for (MecanicoDTO m : mecanicoService.buscarAtivos()) {
                cbMecanicos.addItem(m);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar combos: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void abrirOS() {
        try {
            VeiculoDTO v = (VeiculoDTO) cbVeiculo.getSelectedItem();
            LocalDate data = LocalDate.parse(txtDataEntrada.getText().trim(), FMT_DATA);
            int km = Integer.parseInt(txtKm.getText().trim());

            OrdemServicoDTO os = new OrdemServicoDTO();
            os.setVeiculo(v);
            os.setDataEntrada(data);
            os.setQuilometragemVeiculo(km);
            os.setDescricaoProblemas(txtProblemas.getText().trim());
            os.setDiagnosticoInicial(txtDiagnostico.getText().trim());
            os.setObservacoes(txtObsAbertura.getText().trim());

            osService.abrirOrdemServico(os);
            JOptionPane.showMessageDialog(this, "Ordem de Serviço #" + os.getCodigo() + " aberta com sucesso!");
            txtKm.setText("");
            txtProblemas.setText("");
            txtDiagnostico.setText("");
            txtObsAbertura.setText("");
            osSelecionadaCodigo = os.getCodigo();
            carregarTabelaOS();
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Data inválida. Use dd/MM/yyyy.", "Atenção", JOptionPane.WARNING_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Informe uma quilometragem inteira válida.", "Atenção", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void carregarTabelaOS() {
        try {
            DefaultTableModel modelo = (DefaultTableModel) tblOrdens.getModel();
            modelo.setRowCount(0);
            for (OrdemServicoDTO os : osService.buscarTodas()) {
                modelo.addRow(new Object[] {
                    os.getCodigo(),
                    os.getDataEntrada().format(FMT_DATA),
                    os.getVeiculo().getCliente().getNomeCompleto(),
                    os.getVeiculo().getPlaca() + " - " + os.getVeiculo().getModelo(),
                    os.getSituacao().getDescricao(),
                    String.format("%.2f", os.getValorTotal()),
                    os.getDescricaoProblemas()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar OS: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void abrirAbaGerenciamento() {
        if (osSelecionadaCodigo <= 0) {
            JOptionPane.showMessageDialog(this, "Selecione uma Ordem de Serviço na tabela.", "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }
        carregarCombosGerenciamento();
        carregarDetalhesOS();
        abas.setSelectedIndex(1);
    }

    private void carregarDetalhesOS() {
        try {
            OrdemServicoDTO os = osService.buscarPorCodigo(osSelecionadaCodigo);
            if (os == null) {
                return;
            }
            lblOsSelecionada.setText(String.format(
                "OS #%d | Veículo: %s (%s) | Cliente: %s | Situação: %s | Valor Total: R$ %.2f",
                os.getCodigo(), os.getVeiculo().getPlaca(), os.getVeiculo().getModelo(),
                os.getVeiculo().getCliente().getNomeCompleto(), os.getSituacao().getDescricao(), os.getValorTotal()
            ));

            StringBuilder sb = new StringBuilder();
            sb.append("=== SERVIÇOS ===\n");
            List<ServicoDTO> servicos = osService.buscarServicosDaOS(osSelecionadaCodigo);
            for (ServicoDTO s : servicos) {
                sb.append(String.format("• %s - R$ %.2f (%d min)\n", s.getNome(), s.getValorMaoObra(), s.getTempoEstimadoMinutos()));
            }

            sb.append("\n=== PEÇAS ===\n");
            List<PecaDTO> pecas = osService.buscarPecasDaOS(osSelecionadaCodigo);
            for (PecaDTO p : pecas) {
                double sub = p.getPrecoUnitario() * p.getQuantidadeDisponivel();
                sb.append(String.format("• %s | Qtd: %d x R$ %.2f = R$ %.2f\n",
                    p.getNome(), p.getQuantidadeDisponivel(), p.getPrecoUnitario(), sub));
            }

            sb.append("\n=== MECÂNICOS RESPONSÁVEIS ===\n");
            List<MecanicoDTO> mecs = osService.buscarMecanicosDaOS(osSelecionadaCodigo);
            for (MecanicoDTO m : mecs) {
                sb.append("• ").append(m.getNomeCompleto()).append(" (").append(m.getEspecialidade()).append(")\n");
            }
            txtResumoItens.setText(sb.toString());

            StringBuilder sbHist = new StringBuilder();
            for (String linha : osService.buscarHistorico(osSelecionadaCodigo)) {
                sbHist.append(linha).append("\n");
            }
            txtHistorico.setText(sbHist.toString());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar detalhes da OS: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void adicionarServico() {
        try {
            if (osSelecionadaCodigo <= 0) {
                throw new IllegalArgumentException("Selecione uma OS na aba 1.");
            }
            ServicoDTO s = (ServicoDTO) cbServicos.getSelectedItem();
            if (s == null) {
                throw new IllegalArgumentException("Nenhum serviço ativo disponível.");
            }
            double total = osService.adicionarServico(osSelecionadaCodigo, s.getCodigo());
            JOptionPane.showMessageDialog(this, String.format("Serviço adicionado! Novo total: R$ %.2f", total));
            carregarDetalhesOS();
            carregarTabelaOS();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void adicionarPeca() {
        try {
            if (osSelecionadaCodigo <= 0) {
                throw new IllegalArgumentException("Selecione uma OS na aba 1.");
            }
            PecaDTO p = (PecaDTO) cbPecas.getSelectedItem();
            if (p == null) {
                throw new IllegalArgumentException("Nenhuma peça disponível.");
            }
            int qtd = Integer.parseInt(txtQtdPeca.getText().trim());
            double total = osService.adicionarPeca(osSelecionadaCodigo, p.getCodigo(), qtd);
            JOptionPane.showMessageDialog(this, String.format("Peça adicionada! Novo total: R$ %.2f", total));
            carregarCombosGerenciamento();
            carregarDetalhesOS();
            carregarTabelaOS();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Informe uma quantidade inteira válida.", "Atenção", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void adicionarMecanico() {
        try {
            if (osSelecionadaCodigo <= 0) {
                throw new IllegalArgumentException("Selecione uma OS na aba 1.");
            }
            MecanicoDTO m = (MecanicoDTO) cbMecanicos.getSelectedItem();
            if (m == null) {
                throw new IllegalArgumentException("Nenhum mecânico ativo disponível.");
            }
            osService.adicionarMecanico(osSelecionadaCodigo, m.getCodigo());
            JOptionPane.showMessageDialog(this, "Mecânico atribuído à OS com sucesso!");
            carregarDetalhesOS();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void atualizarSituacao() {
        try {
            if (osSelecionadaCodigo <= 0) {
                throw new IllegalArgumentException("Selecione uma OS na aba 1.");
            }
            SituacaoOS nova = (SituacaoOS) cbNovaSituacao.getSelectedItem();
            osService.atualizarSituacao(osSelecionadaCodigo, nova, txtObsSituacao.getText().trim());
            JOptionPane.showMessageDialog(this, "Situação atualizada para " + nova.getDescricao() + "!");
            txtObsSituacao.setText("");
            carregarDetalhesOS();
            carregarTabelaOS();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void cancelarOS() {
        try {
            if (osSelecionadaCodigo <= 0) {
                throw new IllegalArgumentException("Selecione uma OS na aba 1.");
            }
            int conf = JOptionPane.showConfirmDialog(
                this,
                "Tem certeza que deseja cancelar a OS #" + osSelecionadaCodigo + "?\nAs peças reservadas voltarão ao estoque.",
                "Confirmar Cancelamento",
                JOptionPane.YES_NO_OPTION
            );
            if (conf == JOptionPane.YES_OPTION) {
                String motivo = JOptionPane.showInputDialog(this, "Informe o motivo do cancelamento:");
                if (motivo == null) {
                    return;
                }
                osService.cancelarOrdemServico(osSelecionadaCodigo, motivo);
                JOptionPane.showMessageDialog(this, "OS cancelada e peças liberadas com sucesso!");
                carregarCombosGerenciamento();
                carregarDetalhesOS();
                carregarTabelaOS();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        }
    }
}