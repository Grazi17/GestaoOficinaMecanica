package gui;

import java.awt.BorderLayout;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;

import thread.MonitoramentoOrdemServicoThread;
import thread.RelogioThread;

public class MenuPrincipalWindow extends JFrame {

    private static final long serialVersionUID = 1L;

    private JLabel lblRelogio;
    private JLabel lblStatusMonitor;
    private JTextArea txtOrdensAtrasadas;

    private RelogioThread relogioThread;
    private MonitoramentoOrdemServicoThread monitoramentoThread;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                MenuPrincipalWindow frame = new MenuPrincipalWindow();
                frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public MenuPrincipalWindow() {
        initComponents();
        iniciarThreads();
        configurarFechamento();
    }

    private void initComponents() {
        setTitle("Sistema de Gestão de Oficina Mecânica");
        setSize(820, 540);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Barra de Menu
        JMenuBar menuBar = new JMenuBar();

        JMenu menuCadastros = new JMenu("Cadastros");
        JMenuItem miClientes = new JMenuItem("Clientes");
        miClientes.addActionListener(e -> new ClienteWindow().setVisible(true));
        JMenuItem miVeiculos = new JMenuItem("Veículos");
        miVeiculos.addActionListener(e -> new VeiculoWindow().setVisible(true));
        JMenuItem miMecanicos = new JMenuItem("Mecânicos");
        miMecanicos.addActionListener(e -> new MecanicoWindow().setVisible(true));
        JMenuItem miServicosPecas = new JMenuItem("Serviços e Peças");
        miServicosPecas.addActionListener(e -> new ServicoPecaWindow().setVisible(true));
        menuCadastros.add(miClientes);
        menuCadastros.add(miVeiculos);
        menuCadastros.add(miMecanicos);
        menuCadastros.add(miServicosPecas);

        JMenu menuOperacoes = new JMenu("Operações");
        JMenuItem miOS = new JMenuItem("Ordens de Serviço");
        miOS.addActionListener(e -> new OrdemServicoWindow().setVisible(true));
        JMenuItem miPagamentos = new JMenuItem("Pagamentos");
        miPagamentos.addActionListener(e -> new PagamentoWindow().setVisible(true));
        JMenuItem miRelatorios = new JMenuItem("Relatórios e Exportação XLS");
        miRelatorios.addActionListener(e -> new RelatorioWindow().setVisible(true));
        menuOperacoes.add(miOS);
        menuOperacoes.add(miPagamentos);
        menuOperacoes.add(miRelatorios);

        JMenu menuAjuda = new JMenu("Ajuda");
        JMenuItem miSobre = new JMenuItem("Sobre");
        miSobre.addActionListener(e -> new SobreWindow().setVisible(true));
        menuAjuda.add(miSobre);

        menuBar.add(menuCadastros);
        menuBar.add(menuOperacoes);
        menuBar.add(menuAjuda);
        setJMenuBar(menuBar);

        // Topo: Titulo + Relogio (HU 21)
        JPanel panelTopo = new JPanel(new BorderLayout(10, 5));
        panelTopo.setBorder(BorderFactory.createEmptyBorder(10, 15, 5, 15));

        JLabel lblTitulo = new JLabel("Gestão de Oficina Mecânica");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 20));
        panelTopo.add(lblTitulo, BorderLayout.WEST);

        lblRelogio = new JLabel("Carregando relógio...", SwingConstants.RIGHT);
        lblRelogio.setFont(new Font("Monospaced", Font.BOLD, 16));
        panelTopo.add(lblRelogio, BorderLayout.EAST);

        add(panelTopo, BorderLayout.NORTH);

        // Centro: Botoes de acesso rapido aos modulos
        JPanel panelBotoes = new JPanel(new GridLayout(2, 4, 12, 12));
        panelBotoes.setBorder(BorderFactory.createTitledBorder("Módulos do Sistema"));

        JButton btnClientes = new JButton("Clientes");
        btnClientes.addActionListener(e -> new ClienteWindow().setVisible(true));

        JButton btnVeiculos = new JButton("Veículos");
        btnVeiculos.addActionListener(e -> new VeiculoWindow().setVisible(true));

        JButton btnMecanicos = new JButton("Mecânicos");
        btnMecanicos.addActionListener(e -> new MecanicoWindow().setVisible(true));

        JButton btnServicosPecas = new JButton("Serviços e Peças");
        btnServicosPecas.addActionListener(e -> new ServicoPecaWindow().setVisible(true));

        JButton btnOS = new JButton("Ordens de Serviço");
        btnOS.addActionListener(e -> new OrdemServicoWindow().setVisible(true));

        JButton btnPagamentos = new JButton("Pagamentos");
        btnPagamentos.addActionListener(e -> new PagamentoWindow().setVisible(true));

        JButton btnRelatorios = new JButton("Relatórios (XLS)");
        btnRelatorios.addActionListener(e -> new RelatorioWindow().setVisible(true));

        JButton btnSobre = new JButton("Sobre");
        btnSobre.addActionListener(e -> new SobreWindow().setVisible(true));

        panelBotoes.add(btnClientes);
        panelBotoes.add(btnVeiculos);
        panelBotoes.add(btnMecanicos);
        panelBotoes.add(btnServicosPecas);
        panelBotoes.add(btnOS);
        panelBotoes.add(btnPagamentos);
        panelBotoes.add(btnRelatorios);
        panelBotoes.add(btnSobre);

        JPanel panelCentroWrapper = new JPanel(new BorderLayout());
        panelCentroWrapper.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        panelCentroWrapper.add(panelBotoes, BorderLayout.CENTER);
        add(panelCentroWrapper, BorderLayout.CENTER);

        // Rodape: Monitoramento de OS Atrasadas (HU 22)
        JPanel panelMonitor = new JPanel(new BorderLayout(5, 5));
        panelMonitor.setBorder(BorderFactory.createTitledBorder("Monitoramento Automático de Ordens de Serviço (Thread)"));

        lblStatusMonitor = new JLabel("Iniciando monitoramento...");
        lblStatusMonitor.setFont(new Font("SansSerif", Font.BOLD, 13));
        panelMonitor.add(lblStatusMonitor, BorderLayout.NORTH);

        txtOrdensAtrasadas = new JTextArea(6, 50);
        txtOrdensAtrasadas.setEditable(false);
        panelMonitor.add(new JScrollPane(txtOrdensAtrasadas), BorderLayout.CENTER);

        JPanel panelSulWrapper = new JPanel(new BorderLayout());
        panelSulWrapper.setBorder(BorderFactory.createEmptyBorder(5, 15, 10, 15));
        panelSulWrapper.add(panelMonitor, BorderLayout.CENTER);
        add(panelSulWrapper, BorderLayout.SOUTH);
    }

    private void iniciarThreads() {
        relogioThread = new RelogioThread(lblRelogio);
        relogioThread.start();

        monitoramentoThread = new MonitoramentoOrdemServicoThread(lblStatusMonitor, txtOrdensAtrasadas);
        monitoramentoThread.start();
    }

    private void configurarFechamento() {
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (relogioThread != null) {
                    relogioThread.parar();
                }
                if (monitoramentoThread != null) {
                    monitoramentoThread.parar();
                }
                dispose();
                System.exit(0);
            }
        });
    }
}
