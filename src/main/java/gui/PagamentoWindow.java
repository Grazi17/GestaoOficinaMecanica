package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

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

import dto.OrdemServicoDTO;
import dto.PagamentoDTO;
import enums.FormaPagamento;
import enums.SituacaoOS;
import service.OrdemServicoService;
import service.PagamentoService;

public class PagamentoWindow extends JFrame {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FMT_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private JComboBox<OrdemServicoDTO> cbOsConcluidas;
    private JComboBox<FormaPagamento> cbFormaPagamento;
    private JTextField txtValorPago, txtDataPagamento;
    private JLabel lblResumoFinanceiro;
    private JTable tblPagamentos;

    private final OrdemServicoService osService = new OrdemServicoService();
    private final PagamentoService pagamentoService = new PagamentoService();

    public PagamentoWindow() {
        initComponents();
        carregarOSConcluidas();
    }

    private void initComponents() {
        setTitle("Registro de Pagamentos");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(800, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        JPanel form = new JPanel(new GridLayout(3, 4, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Dados do Pagamento (Somente OS Concluídas)"));

        cbOsConcluidas = new JComboBox<>();
        cbOsConcluidas.addActionListener(e -> atualizarResumoETabela());
        txtValorPago = new JTextField();
        txtDataPagamento = new JTextField(LocalDate.now().format(FMT_DATA));
        cbFormaPagamento = new JComboBox<>(FormaPagamento.values());

        form.add(new JLabel("OS Concluída:"));
        form.add(cbOsConcluidas);
        form.add(new JLabel("Forma de Pagamento:"));
        form.add(cbFormaPagamento);

        form.add(new JLabel("Valor Pago (R$):"));
        form.add(txtValorPago);
        form.add(new JLabel("Data (dd/MM/yyyy):"));
        form.add(txtDataPagamento);

        JButton btnRegistrar = new JButton("Registrar Pagamento");
        btnRegistrar.addActionListener(e -> registrarPagamento());
        JButton btnAtualizarLista = new JButton("Recarregar OS Concluídas");
        btnAtualizarLista.addActionListener(e -> carregarOSConcluidas());

        form.add(btnRegistrar);
        form.add(btnAtualizarLista);
        form.add(new JLabel(""));
        form.add(new JLabel(""));

        lblResumoFinanceiro = new JLabel("Selecione uma Ordem de Serviço concluída.");
        lblResumoFinanceiro.setFont(new Font("SansSerif", Font.BOLD, 14));
        JPanel pResumo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pResumo.add(lblResumoFinanceiro);

        JPanel norte = new JPanel(new BorderLayout(5, 5));
        norte.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
        norte.add(form, BorderLayout.NORTH);
        norte.add(pResumo, BorderLayout.SOUTH);
        add(norte, BorderLayout.NORTH);

        tblPagamentos = new JTable(new DefaultTableModel(
            new Object[][] {},
            new String[] { "Código", "OS #", "Data", "Forma de Pagamento", "Valor Pago (R$)" }
        ) {
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        });

        add(new JScrollPane(tblPagamentos), BorderLayout.CENTER);
    }

    private void carregarOSConcluidas() {
        try {
            cbOsConcluidas.removeAllItems();
            for (OrdemServicoDTO os : osService.buscarPorSituacao(SituacaoOS.CONCLUIDA)) {
                cbOsConcluidas.addItem(os);
            }
            atualizarResumoETabela();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar OS concluídas: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void atualizarResumoETabela() {
        try {
            DefaultTableModel modelo = (DefaultTableModel) tblPagamentos.getModel();
            modelo.setRowCount(0);

            OrdemServicoDTO os = (OrdemServicoDTO) cbOsConcluidas.getSelectedItem();
            if (os == null) {
                lblResumoFinanceiro.setText("Nenhuma OS concluída disponível.");
                return;
            }

            double totalPago = pagamentoService.buscarTotalPagoPorOS(os.getCodigo());
            double saldo = pagamentoService.calcularSaldoPendente(os.getCodigo());
            lblResumoFinanceiro.setText(String.format(
                "Total da OS: R$ %.2f   |   Total Pago: R$ %.2f   |   Saldo Pendente: R$ %.2f",
                os.getValorTotal(), totalPago, saldo
            ));

            for (PagamentoDTO p : pagamentoService.buscarPorOS(os.getCodigo())) {
                modelo.addRow(new Object[] {
                    p.getCodigo(),
                    p.getOrdemServico().getCodigo(),
                    p.getDataPagamento().format(FMT_DATA),
                    p.getFormaPagamento().getDescricao(),
                    String.format("%.2f", p.getValorPago())
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar pagamentos: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void registrarPagamento() {
        try {
            OrdemServicoDTO os = (OrdemServicoDTO) cbOsConcluidas.getSelectedItem();
            double valor = Double.parseDouble(txtValorPago.getText().trim().replace(",", "."));
            LocalDate data = LocalDate.parse(txtDataPagamento.getText().trim(), FMT_DATA);
            FormaPagamento forma = (FormaPagamento) cbFormaPagamento.getSelectedItem();

            PagamentoDTO pagamento = new PagamentoDTO(os, valor, data, forma);
            pagamentoService.registrarPagamento(pagamento);

            JOptionPane.showMessageDialog(this, "Pagamento registrado com sucesso! Código: " + pagamento.getCodigo());
            txtValorPago.setText("");
            atualizarResumoETabela();
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Data inválida. Use dd/MM/yyyy.", "Atenção", JOptionPane.WARNING_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Informe um valor numérico válido.", "Atenção", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        }
    }
}