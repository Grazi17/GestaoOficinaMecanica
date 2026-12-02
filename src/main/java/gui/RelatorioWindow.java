package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

import dto.OrdemServicoDTO;
import enums.SituacaoOS;
import service.RelatorioService;

public class RelatorioWindow extends JFrame {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FMT_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private JComboBox<String> cbTipoRelatorio;
    private JComboBox<String> cbSituacao;
    private JTextField txtDataInicio, txtDataFim;
    private JLabel lblTotalizador;
    private JTable tblRelatorio;

    private String[] colunasAtuais;
    private List<Object[]> dadosAtuais = new ArrayList<>();
    private String nomeAbaAtual = "Relatorio";

    private final RelatorioService relatorioService = new RelatorioService();

    public RelatorioWindow() {
        initComponents();
    }

    private void initComponents() {
        setTitle("Relatórios Gerenciais e Exportação XLS");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(940, 560);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        JPanel panelFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        panelFiltros.setBorder(BorderFactory.createTitledBorder("Parâmetros do Relatório"));

        cbTipoRelatorio = new JComboBox<>(new String[] {
            "Ordens de Serviço por Período e Situação",
            "Faturamento por Período",
            "Serviços Mais Realizados",
            "Peças Mais Utilizadas"
        });

        LocalDate hoje = LocalDate.now();
        txtDataInicio = new JTextField(hoje.withDayOfMonth(1).format(FMT_DATA), 9);
        txtDataFim = new JTextField(hoje.format(FMT_DATA), 9);

        cbSituacao = new JComboBox<>();
        cbSituacao.addItem("TODAS");
        for (SituacaoOS s : SituacaoOS.values()) {
            cbSituacao.addItem(s.name());
        }

        JButton btnGerar = new JButton("Gerar Relatório");
        btnGerar.addActionListener(e -> gerarRelatorio());

        JButton btnExportar = new JButton("Exportar para XLS");
        btnExportar.addActionListener(e -> exportarXLS());

        panelFiltros.add(new JLabel("Relatório:"));
        panelFiltros.add(cbTipoRelatorio);
        panelFiltros.add(new JLabel("Início:"));
        panelFiltros.add(txtDataInicio);
        panelFiltros.add(new JLabel("Fim:"));
        panelFiltros.add(txtDataFim);
        panelFiltros.add(new JLabel("Situação OS:"));
        panelFiltros.add(cbSituacao);
        panelFiltros.add(btnGerar);
        panelFiltros.add(btnExportar);

        add(panelFiltros, BorderLayout.NORTH);

        tblRelatorio = new JTable();
        add(new JScrollPane(tblRelatorio), BorderLayout.CENTER);

        lblTotalizador = new JLabel("Selecione um relatório e clique em 'Gerar Relatório'.");
        lblTotalizador.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblTotalizador.setBorder(BorderFactory.createEmptyBorder(6, 10, 8, 10));
        add(lblTotalizador, BorderLayout.SOUTH);
    }

    private void gerarRelatorio() {
        try {
            int tipo = cbTipoRelatorio.getSelectedIndex();
            dadosAtuais = new ArrayList<>();

            if (tipo == 0) {
                LocalDate ini = LocalDate.parse(txtDataInicio.getText().trim(), FMT_DATA);
                LocalDate fim = LocalDate.parse(txtDataFim.getText().trim(), FMT_DATA);
                String sitSel = (String) cbSituacao.getSelectedItem();
                SituacaoOS sit = "TODAS".equals(sitSel) ? null : SituacaoOS.valueOf(sitSel);

                nomeAbaAtual = "Ordens_Servico";
                colunasAtuais = new String[] { "OS #", "Data Entrada", "Cliente", "Placa", "Modelo", "Situação", "Valor Total (R$)" };
                List<OrdemServicoDTO> lista = relatorioService.gerarRelatorioOS(ini, fim, sit);
                double soma = 0;
                for (OrdemServicoDTO os : lista) {
                    soma += os.getValorTotal();
                    dadosAtuais.add(new Object[] {
                        os.getCodigo(), os.getDataEntrada().format(FMT_DATA),
                        os.getVeiculo().getCliente().getNomeCompleto(),
                        os.getVeiculo().getPlaca(), os.getVeiculo().getModelo(),
                        os.getSituacao().getDescricao(), os.getValorTotal()
                    });
                }
                lblTotalizador.setText(String.format("Registros: %d   |   Soma Estimada das OS: R$ %.2f", lista.size(), soma));

            } else if (tipo == 1) {
                LocalDate ini = LocalDate.parse(txtDataInicio.getText().trim(), FMT_DATA);
                LocalDate fim = LocalDate.parse(txtDataFim.getText().trim(), FMT_DATA);

                nomeAbaAtual = "Faturamento";
                colunasAtuais = new String[] { "Cód. Pag.", "Data Pagamento", "OS #", "Cliente", "Placa", "Forma", "Valor Recebido (R$)" };
                List<Object[]> bruto = relatorioService.gerarRelatorioFaturamento(ini, fim);
                double totalFaturado = 0;
                for (Object[] linha : bruto) {
                    LocalDate dataPag = (LocalDate) linha[1];
                    double valor = ((Number) linha[6]).doubleValue();
                    totalFaturado += valor;
                    dadosAtuais.add(new Object[] {
                        linha[0], dataPag.format(FMT_DATA), linha[2], linha[3], linha[4], linha[5], valor
                    });
                }
                lblTotalizador.setText(String.format("Pagamentos Recebidos: %d   |   Faturamento Total: R$ %.2f", bruto.size(), totalFaturado));

            } else if (tipo == 2) {
                nomeAbaAtual = "Servicos_Mais_Realizados";
                colunasAtuais = new String[] { "Código", "Serviço", "Qtd. Realizada", "Total Gerado (R$)" };
                dadosAtuais = relatorioService.gerarRelatorioServicosMaisRealizados();
                lblTotalizador.setText("Total de tipos de serviços listados: " + dadosAtuais.size());

            } else {
                nomeAbaAtual = "Pecas_Mais_Utilizadas";
                colunasAtuais = new String[] { "Código", "Peça", "Fabricante", "Qtd. Utilizada", "Valor Total (R$)" };
                dadosAtuais = relatorioService.gerarRelatorioPecasMaisUtilizadas();
                lblTotalizador.setText("Total de tipos de peças listadas: " + dadosAtuais.size());
            }

            DefaultTableModel modelo = new DefaultTableModel(colunasAtuais, 0) {
                private static final long serialVersionUID = 1L;
                @Override
                public boolean isCellEditable(int r, int c) { return false; }
            };
            for (Object[] row : dadosAtuais) {
                modelo.addRow(row);
            }
            tblRelatorio.setModel(modelo);

            if (dadosAtuais.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nenhum registro encontrado para os filtros informados.", "Relatório", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Informe datas válidas no formato dd/MM/yyyy.", "Atenção", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportarXLS() {
        try {
            if (dadosAtuais == null || dadosAtuais.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Gere um relatório com dados antes de exportar.", "Atenção", JOptionPane.WARNING_MESSAGE);
                return;
            }

            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Salvar Relatório em Excel (.xls)");
            chooser.setSelectedFile(new File(nomeAbaAtual + ".xls"));
            chooser.setFileFilter(new FileNameExtensionFilter("Planilha Excel (*.xls)", "xls"));

            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                File salvo = relatorioService.exportarParaXLS(
                    chooser.getSelectedFile(), nomeAbaAtual, colunasAtuais, dadosAtuais
                );
                JOptionPane.showMessageDialog(this, "Arquivo XLS exportado com sucesso em:\n" + salvo.getAbsolutePath());
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao exportar arquivo XLS: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}