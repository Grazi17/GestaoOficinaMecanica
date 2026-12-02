package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import dto.MecanicoDTO;
import enums.SituacaoMecanico;
import service.MecanicoService;

public class MecanicoWindow extends JFrame {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FMT_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private JTextField txtCodigo, txtNome, txtCpf, txtTelefone, txtEspecialidade, txtDataContratacao, txtBusca;
    private JComboBox<SituacaoMecanico> cbSituacao;
    private JTable tblMecanicos;

    private final MecanicoService mecanicoService = new MecanicoService();

    public MecanicoWindow() {
        initComponents();
        carregarTabela(null);
    }

    private void initComponents() {
        setTitle("Gestão de Mecânicos");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(860, 560);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        JPanel panelForm = new JPanel(new GridLayout(4, 4, 8, 8));
        panelForm.setBorder(BorderFactory.createTitledBorder("Dados do Mecânico"));

        txtCodigo = new JTextField();
        txtCodigo.setEditable(false);
        txtNome = new JTextField();
        txtCpf = new JTextField();
        txtTelefone = new JTextField();
        txtEspecialidade = new JTextField();
        txtDataContratacao = new JTextField();
        cbSituacao = new JComboBox<>(SituacaoMecanico.values());

        panelForm.add(new JLabel("Código:"));
        panelForm.add(txtCodigo);
        panelForm.add(new JLabel("Nome Completo:"));
        panelForm.add(txtNome);

        panelForm.add(new JLabel("CPF:"));
        panelForm.add(txtCpf);
        panelForm.add(new JLabel("Telefone:"));
        panelForm.add(txtTelefone);

        panelForm.add(new JLabel("Especialidade:"));
        panelForm.add(txtEspecialidade);
        panelForm.add(new JLabel("Data Contratação (dd/MM/yyyy):"));
        panelForm.add(txtDataContratacao);

        panelForm.add(new JLabel("Situação:"));
        panelForm.add(cbSituacao);
        panelForm.add(new JLabel(""));
        panelForm.add(new JLabel(""));

        JPanel panelAcoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnCadastrar = new JButton("Cadastrar");
        btnCadastrar.addActionListener(e -> cadastrar());
        JButton btnAtualizar = new JButton("Atualizar");
        btnAtualizar.addActionListener(e -> atualizar());
        JButton btnAlterarSit = new JButton("Ativar / Desativar");
        btnAlterarSit.addActionListener(e -> alternarSituacao());
        JButton btnExcluir = new JButton("Excluir");
        btnExcluir.addActionListener(e -> excluir());
        JButton btnLimpar = new JButton("Limpar");
        btnLimpar.addActionListener(e -> limparCampos());

        panelAcoes.add(btnCadastrar);
        panelAcoes.add(btnAtualizar);
        panelAcoes.add(btnAlterarSit);
        panelAcoes.add(btnExcluir);
        panelAcoes.add(btnLimpar);

        JPanel panelBusca = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelBusca.setBorder(BorderFactory.createTitledBorder("Consultar / Filtrar Mecânicos"));
        txtBusca = new JTextField(16);
        JButton btnCod = new JButton("Por Código");
        btnCod.addActionListener(e -> buscarPorCodigo());
        JButton btnCpf = new JButton("Por CPF");
        btnCpf.addActionListener(e -> buscarPorCpf());
        JButton btnNome = new JButton("Por Nome");
        btnNome.addActionListener(e -> buscarPorNome());
        JButton btnEsp = new JButton("Por Especialidade");
        btnEsp.addActionListener(e -> buscarPorEspecialidade());
        JButton btnTodos = new JButton("Todos");
        btnTodos.addActionListener(e -> carregarTabela(null));

        panelBusca.add(new JLabel("Filtro:"));
        panelBusca.add(txtBusca);
        panelBusca.add(btnCod);
        panelBusca.add(btnCpf);
        panelBusca.add(btnNome);
        panelBusca.add(btnEsp);
        panelBusca.add(btnTodos);

        JPanel panelNorte = new JPanel(new BorderLayout(5, 5));
        panelNorte.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
        panelNorte.add(panelForm, BorderLayout.NORTH);
        panelNorte.add(panelAcoes, BorderLayout.CENTER);
        panelNorte.add(panelBusca, BorderLayout.SOUTH);
        add(panelNorte, BorderLayout.NORTH);

        tblMecanicos = new JTable(new DefaultTableModel(
            new Object[][] {},
            new String[] { "Código", "Nome Completo", "CPF", "Telefone", "Especialidade", "Contratação", "Situação" }
        ) {
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });

        tblMecanicos.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                preencherDaTabela();
            }
        });

        add(new JScrollPane(tblMecanicos), BorderLayout.CENTER);
    }

    private void cadastrar() {
        try {
            MecanicoDTO m = montarObjeto();
            mecanicoService.cadastrar(m);
            JOptionPane.showMessageDialog(this, "Mecânico cadastrado! Código: " + m.getCodigo());
            limparCampos();
            carregarTabela(null);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Data inválida. Use dd/MM/yyyy.", "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao cadastrar: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void atualizar() {
        try {
            if (txtCodigo.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Selecione um mecânico na tabela.", "Atenção", JOptionPane.WARNING_MESSAGE);
                return;
            }
            MecanicoDTO m = montarObjeto();
            m.setCodigo(Integer.parseInt(txtCodigo.getText().trim()));
            mecanicoService.atualizar(m);
            JOptionPane.showMessageDialog(this, "Mecânico atualizado com sucesso!");
            limparCampos();
            carregarTabela(null);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Data inválida. Use dd/MM/yyyy.", "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao atualizar: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void alternarSituacao() {
        try {
            if (txtCodigo.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Selecione um mecânico na tabela.", "Atenção", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int codigo = Integer.parseInt(txtCodigo.getText().trim());
            SituacaoMecanico atual = (SituacaoMecanico) cbSituacao.getSelectedItem();
            SituacaoMecanico nova = (atual == SituacaoMecanico.ATIVO) ? SituacaoMecanico.INATIVO : SituacaoMecanico.ATIVO;
            mecanicoService.alterarSituacao(codigo, nova);
            JOptionPane.showMessageDialog(this, "Situação alterada para " + nova + "!");
            limparCampos();
            carregarTabela(null);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao alterar situação: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void excluir() {
        try {
            if (txtCodigo.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Selecione um mecânico na tabela.", "Atenção", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int codigo = Integer.parseInt(txtCodigo.getText().trim());
            int conf = JOptionPane.showConfirmDialog(this, "Deseja excluir o mecânico código " + codigo + "?",
                "Confirmar Exclusão", JOptionPane.YES_NO_OPTION);
            if (conf == JOptionPane.YES_OPTION) {
                mecanicoService.excluir(codigo);
                JOptionPane.showMessageDialog(this, "Mecânico excluído com sucesso!");
                limparCampos();
                carregarTabela(null);
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao excluir: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void buscarPorCodigo() {
        try {
            MecanicoDTO m = mecanicoService.buscarPorCodigo(Integer.parseInt(txtBusca.getText().trim()));
            if (m == null) {
                JOptionPane.showMessageDialog(this, "Mecânico não encontrado.", "Busca", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            carregarTabela(Collections.singletonList(m));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Digite um código numérico válido.", "Atenção", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro na busca: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void buscarPorCpf() {
        try {
            MecanicoDTO m = mecanicoService.buscarPorCpf(txtBusca.getText().trim());
            if (m == null) {
                JOptionPane.showMessageDialog(this, "Mecânico não encontrado.", "Busca", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            carregarTabela(Collections.singletonList(m));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void buscarPorNome() {
        try {
            List<MecanicoDTO> lista = mecanicoService.buscarPorNome(txtBusca.getText().trim());
            if (lista.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nenhum mecânico encontrado com esse nome.", "Busca", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            carregarTabela(lista);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void buscarPorEspecialidade() {
        try {
            List<MecanicoDTO> lista = mecanicoService.buscarPorEspecialidade(txtBusca.getText().trim());
            if (lista.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nenhum mecânico encontrado com essa especialidade.", "Busca", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            carregarTabela(lista);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void carregarTabela(List<MecanicoDTO> listaInformada) {
        try {
            List<MecanicoDTO> lista = (listaInformada != null) ? listaInformada : mecanicoService.buscarTodos();
            DefaultTableModel modelo = (DefaultTableModel) tblMecanicos.getModel();
            modelo.setRowCount(0);
            for (MecanicoDTO m : lista) {
                modelo.addRow(new Object[] {
                    m.getCodigo(), m.getNomeCompleto(), m.getCpf(), m.getTelefone(),
                    m.getEspecialidade(), m.getDataContratacao().format(FMT_DATA), m.getSituacao()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar mecânicos: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private MecanicoDTO montarObjeto() {
        String dataStr = txtDataContratacao.getText().trim();
        LocalDate data = dataStr.isEmpty() ? null : LocalDate.parse(dataStr, FMT_DATA);
        MecanicoDTO m = new MecanicoDTO(
            txtNome.getText().trim(), txtCpf.getText().trim(),
            txtTelefone.getText().trim(), txtEspecialidade.getText().trim(), data
        );
        m.setSituacao((SituacaoMecanico) cbSituacao.getSelectedItem());
        return m;
    }

    private void preencherDaTabela() {
        int linha = tblMecanicos.getSelectedRow();
        if (linha >= 0) {
            txtCodigo.setText(tblMecanicos.getValueAt(linha, 0).toString());
            txtNome.setText(tblMecanicos.getValueAt(linha, 1).toString());
            txtCpf.setText(tblMecanicos.getValueAt(linha, 2).toString());
            txtTelefone.setText(tblMecanicos.getValueAt(linha, 3).toString());
            txtEspecialidade.setText(tblMecanicos.getValueAt(linha, 4).toString());
            txtDataContratacao.setText(tblMecanicos.getValueAt(linha, 5).toString());
            cbSituacao.setSelectedItem(SituacaoMecanico.valueOf(tblMecanicos.getValueAt(linha, 6).toString()));
        }
    }

    private void limparCampos() {
        txtCodigo.setText("");
        txtNome.setText("");
        txtCpf.setText("");
        txtTelefone.setText("");
        txtEspecialidade.setText("");
        txtDataContratacao.setText("");
        txtBusca.setText("");
        cbSituacao.setSelectedItem(SituacaoMecanico.ATIVO);
        tblMecanicos.clearSelection();
    }
}