package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import dto.PecaDTO;
import dto.ServicoDTO;
import service.PecaService;
import service.ServicoService;

public class ServicoPecaWindow extends JFrame {

    private static final long serialVersionUID = 1L;

    // Servicos
    private JTextField txtServCodigo, txtServNome, txtServDesc, txtServValor, txtServTempo;
    private JCheckBox chkServAtivo;
    private JTable tblServicos;

    // Pecas
    private JTextField txtPecaCodigo, txtPecaNome, txtPecaDesc, txtPecaFab, txtPecaPreco, txtPecaQtd;
    private JTable tblPecas;

    private final ServicoService servicoService = new ServicoService();
    private final PecaService pecaService = new PecaService();

    public ServicoPecaWindow() {
        initComponents();
        carregarServicos();
        carregarPecas();
    }

    private void initComponents() {
        setTitle("Gestão de Serviços e Peças");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(860, 560);
        setLocationRelativeTo(null);

        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Serviços", criarAbaServicos());
        abas.addTab("Peças", criarAbaPecas());
        add(abas, BorderLayout.CENTER);
    }

    private JPanel criarAbaServicos() {
        JPanel painel = new JPanel(new BorderLayout(8, 8));
        painel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel form = new JPanel(new GridLayout(3, 4, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Dados do Serviço"));

        txtServCodigo = new JTextField();
        txtServCodigo.setEditable(false);
        txtServNome = new JTextField();
        txtServDesc = new JTextField();
        txtServValor = new JTextField();
        txtServTempo = new JTextField();
        chkServAtivo = new JCheckBox("Serviço Ativo", true);

        form.add(new JLabel("Código:"));
        form.add(txtServCodigo);
        form.add(new JLabel("Nome:"));
        form.add(txtServNome);

        form.add(new JLabel("Descrição:"));
        form.add(txtServDesc);
        form.add(new JLabel("Valor Mão de Obra (R$):"));
        form.add(txtServValor);

        form.add(new JLabel("Tempo Estimado (min):"));
        form.add(txtServTempo);
        form.add(new JLabel("Situação:"));
        form.add(chkServAtivo);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnCad = new JButton("Cadastrar");
        btnCad.addActionListener(e -> cadastrarServico());
        JButton btnAtu = new JButton("Atualizar");
        btnAtu.addActionListener(e -> atualizarServico());
        JButton btnDesativar = new JButton("Ativar / Desativar");
        btnDesativar.addActionListener(e -> alternarAtivoServico());
        JButton btnExc = new JButton("Excluir");
        btnExc.addActionListener(e -> excluirServico());
        JButton btnLimpar = new JButton("Limpar");
        btnLimpar.addActionListener(e -> limparServico());

        botoes.add(btnCad);
        botoes.add(btnAtu);
        botoes.add(btnDesativar);
        botoes.add(btnExc);
        botoes.add(btnLimpar);

        JPanel norte = new JPanel(new BorderLayout());
        norte.add(form, BorderLayout.NORTH);
        norte.add(botoes, BorderLayout.SOUTH);
        painel.add(norte, BorderLayout.NORTH);

        tblServicos = new JTable(new DefaultTableModel(
            new Object[][] {},
            new String[] { "Código", "Nome", "Descrição", "Valor (R$)", "Tempo (min)", "Ativo" }
        ) {
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        });

        tblServicos.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int linha = tblServicos.getSelectedRow();
                if (linha >= 0) {
                    txtServCodigo.setText(tblServicos.getValueAt(linha, 0).toString());
                    txtServNome.setText(tblServicos.getValueAt(linha, 1).toString());
                    txtServDesc.setText(String.valueOf(tblServicos.getValueAt(linha, 2)));
                    txtServValor.setText(tblServicos.getValueAt(linha, 3).toString());
                    txtServTempo.setText(tblServicos.getValueAt(linha, 4).toString());
                    chkServAtivo.setSelected("SIM".equals(tblServicos.getValueAt(linha, 5).toString()));
                }
            }
        });

        painel.add(new JScrollPane(tblServicos), BorderLayout.CENTER);
        return painel;
    }

    private JPanel criarAbaPecas() {
        JPanel painel = new JPanel(new BorderLayout(8, 8));
        painel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel form = new JPanel(new GridLayout(3, 4, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Dados da Peça"));

        txtPecaCodigo = new JTextField();
        txtPecaCodigo.setEditable(false);
        txtPecaNome = new JTextField();
        txtPecaDesc = new JTextField();
        txtPecaFab = new JTextField();
        txtPecaPreco = new JTextField();
        txtPecaQtd = new JTextField();

        form.add(new JLabel("Código:"));
        form.add(txtPecaCodigo);
        form.add(new JLabel("Nome:"));
        form.add(txtPecaNome);

        form.add(new JLabel("Descrição:"));
        form.add(txtPecaDesc);
        form.add(new JLabel("Fabricante:"));
        form.add(txtPecaFab);

        form.add(new JLabel("Preço Unitário (R$):"));
        form.add(txtPecaPreco);
        form.add(new JLabel("Quantidade Disponível:"));
        form.add(txtPecaQtd);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnCad = new JButton("Cadastrar");
        btnCad.addActionListener(e -> cadastrarPeca());
        JButton btnAtu = new JButton("Atualizar");
        btnAtu.addActionListener(e -> atualizarPeca());
        JButton btnExc = new JButton("Excluir");
        btnExc.addActionListener(e -> excluirPeca());
        JButton btnLimpar = new JButton("Limpar");
        btnLimpar.addActionListener(e -> limparPeca());

        botoes.add(btnCad);
        botoes.add(btnAtu);
        botoes.add(btnExc);
        botoes.add(btnLimpar);

        JPanel norte = new JPanel(new BorderLayout());
        norte.add(form, BorderLayout.NORTH);
        norte.add(botoes, BorderLayout.SOUTH);
        painel.add(norte, BorderLayout.NORTH);

        tblPecas = new JTable(new DefaultTableModel(
            new Object[][] {},
            new String[] { "Código", "Nome", "Descrição", "Fabricante", "Preço (R$)", "Estoque" }
        ) {
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        });

        tblPecas.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int linha = tblPecas.getSelectedRow();
                if (linha >= 0) {
                    txtPecaCodigo.setText(tblPecas.getValueAt(linha, 0).toString());
                    txtPecaNome.setText(tblPecas.getValueAt(linha, 1).toString());
                    txtPecaDesc.setText(String.valueOf(tblPecas.getValueAt(linha, 2)));
                    txtPecaFab.setText(String.valueOf(tblPecas.getValueAt(linha, 3)));
                    txtPecaPreco.setText(tblPecas.getValueAt(linha, 4).toString());
                    txtPecaQtd.setText(tblPecas.getValueAt(linha, 5).toString());
                }
            }
        });

        painel.add(new JScrollPane(tblPecas), BorderLayout.CENTER);
        return painel;
    }

    private void cadastrarServico() {
        try {
            ServicoDTO s = montarServico();
            servicoService.cadastrar(s);
            JOptionPane.showMessageDialog(this, "Serviço cadastrado! Código: " + s.getCodigo());
            limparServico();
            carregarServicos();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Informe valores numéricos válidos para valor e tempo.", "Atenção", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void atualizarServico() {
        try {
            if (txtServCodigo.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Selecione um serviço na tabela.", "Atenção", JOptionPane.WARNING_MESSAGE);
                return;
            }
            ServicoDTO s = montarServico();
            s.setCodigo(Integer.parseInt(txtServCodigo.getText().trim()));
            servicoService.atualizar(s);
            JOptionPane.showMessageDialog(this, "Serviço atualizado com sucesso!");
            limparServico();
            carregarServicos();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Informe valores numéricos válidos para valor e tempo.", "Atenção", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void alternarAtivoServico() {
        try {
            if (txtServCodigo.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Selecione um serviço na tabela.", "Atenção", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int cod = Integer.parseInt(txtServCodigo.getText().trim());
            boolean novoEstado = !chkServAtivo.isSelected();
            servicoService.alterarAtivo(cod, novoEstado);
            JOptionPane.showMessageDialog(this, "Serviço " + (novoEstado ? "ativado" : "desativado") + "!");
            limparServico();
            carregarServicos();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void excluirServico() {
        try {
            if (txtServCodigo.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Selecione um serviço na tabela.", "Atenção", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int cod = Integer.parseInt(txtServCodigo.getText().trim());
            int conf = JOptionPane.showConfirmDialog(this, "Deseja excluir o serviço código " + cod + "?",
                "Confirmar", JOptionPane.YES_NO_OPTION);
            if (conf == JOptionPane.YES_OPTION) {
                servicoService.excluir(cod);
                JOptionPane.showMessageDialog(this, "Serviço excluído!");
                limparServico();
                carregarServicos();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void cadastrarPeca() {
        try {
            PecaDTO p = montarPeca();
            pecaService.cadastrar(p);
            JOptionPane.showMessageDialog(this, "Peça cadastrada! Código: " + p.getCodigo());
            limparPeca();
            carregarPecas();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Informe números válidos para preço e quantidade.", "Atenção", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void atualizarPeca() {
        try {
            if (txtPecaCodigo.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Selecione uma peça na tabela.", "Atenção", JOptionPane.WARNING_MESSAGE);
                return;
            }
            PecaDTO p = montarPeca();
            p.setCodigo(Integer.parseInt(txtPecaCodigo.getText().trim()));
            pecaService.atualizar(p);
            JOptionPane.showMessageDialog(this, "Peça atualizada com sucesso!");
            limparPeca();
            carregarPecas();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Informe números válidos para preço e quantidade.", "Atenção", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void excluirPeca() {
        try {
            if (txtPecaCodigo.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Selecione uma peça na tabela.", "Atenção", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int cod = Integer.parseInt(txtPecaCodigo.getText().trim());
            int conf = JOptionPane.showConfirmDialog(this, "Deseja excluir a peça código " + cod + "?",
                "Confirmar", JOptionPane.YES_NO_OPTION);
            if (conf == JOptionPane.YES_OPTION) {
                pecaService.excluir(cod);
                JOptionPane.showMessageDialog(this, "Peça excluída!");
                limparPeca();
                carregarPecas();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void carregarServicos() {
        try {
            DefaultTableModel modelo = (DefaultTableModel) tblServicos.getModel();
            modelo.setRowCount(0);
            for (ServicoDTO s : servicoService.buscarTodos()) {
                modelo.addRow(new Object[] {
                    s.getCodigo(), s.getNome(), s.getDescricao(),
                    String.format("%.2f", s.getValorMaoObra()),
                    s.getTempoEstimadoMinutos(), s.isAtivo() ? "SIM" : "NÃO"
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar serviços: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void carregarPecas() {
        try {
            DefaultTableModel modelo = (DefaultTableModel) tblPecas.getModel();
            modelo.setRowCount(0);
            for (PecaDTO p : pecaService.buscarTodos()) {
                modelo.addRow(new Object[] {
                    p.getCodigo(), p.getNome(), p.getDescricao(), p.getFabricante(),
                    String.format("%.2f", p.getPrecoUnitario()), p.getQuantidadeDisponivel()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar peças: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private ServicoDTO montarServico() {
        double valor = Double.parseDouble(txtServValor.getText().trim().replace(",", "."));
        int tempo = Integer.parseInt(txtServTempo.getText().trim());
        ServicoDTO s = new ServicoDTO(txtServNome.getText().trim(), txtServDesc.getText().trim(), valor, tempo);
        s.setAtivo(chkServAtivo.isSelected());
        return s;
    }

    private PecaDTO montarPeca() {
        double preco = Double.parseDouble(txtPecaPreco.getText().trim().replace(",", "."));
        int qtd = Integer.parseInt(txtPecaQtd.getText().trim());
        return new PecaDTO(txtPecaNome.getText().trim(), txtPecaDesc.getText().trim(),
            txtPecaFab.getText().trim(), preco, qtd);
    }

    private void limparServico() {
        txtServCodigo.setText("");
        txtServNome.setText("");
        txtServDesc.setText("");
        txtServValor.setText("");
        txtServTempo.setText("");
        chkServAtivo.setSelected(true);
        tblServicos.clearSelection();
    }

    private void limparPeca() {
        txtPecaCodigo.setText("");
        txtPecaNome.setText("");
        txtPecaDesc.setText("");
        txtPecaFab.setText("");
        txtPecaPreco.setText("");
        txtPecaQtd.setText("");
        tblPecas.clearSelection();
    }
}