package gui;

import java.awt.EventQueue;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

import dto.ClienteDTO;
import service.ClienteService;

public class ClienteWindow extends JFrame {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private JPanel contentPane;
    private JTextField txtCodigo;
    private JTextField txtNome;
    private JTextField txtCpf;
    private JTextField txtTelefone;
    private JTextField txtEmail;
    private JTextField txtDataNascimento;
    private JTextField txtBusca;
    private JTable tblClientes;

    private ClienteService clienteService;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                ClienteWindow frame = new ClienteWindow();
                frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public ClienteWindow() {
        this.clienteService = new ClienteService();
        initComponents();
        carregarTabela();
    }

    private void initComponents() {
        setTitle("Gestão de Clientes");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setBounds(100, 100, 760, 560);
        setLocationRelativeTo(null);

        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(10, 10, 10, 10));
        contentPane.setLayout(null);
        setContentPane(contentPane);

        JPanel panelDados = new JPanel();
        panelDados.setBorder(new TitledBorder(null, "Dados do Cliente", TitledBorder.LEADING, TitledBorder.TOP));
        panelDados.setBounds(10, 10, 724, 185);
        panelDados.setLayout(null);
        contentPane.add(panelDados);

        JLabel lblCodigo = new JLabel("Código:");
        lblCodigo.setBounds(15, 25, 60, 20);
        panelDados.add(lblCodigo);

        txtCodigo = new JTextField();
        txtCodigo.setEditable(false);
        txtCodigo.setBounds(75, 25, 80, 22);
        panelDados.add(txtCodigo);

        JLabel lblNome = new JLabel("Nome Completo:");
        lblNome.setBounds(175, 25, 100, 20);
        panelDados.add(lblNome);

        txtNome = new JTextField();
        txtNome.setBounds(280, 25, 425, 22);
        panelDados.add(txtNome);

        JLabel lblCpf = new JLabel("CPF:");
        lblCpf.setBounds(15, 65, 60, 20);
        panelDados.add(lblCpf);

        txtCpf = new JTextField();
        txtCpf.setBounds(75, 65, 160, 22);
        panelDados.add(txtCpf);

        JLabel lblTelefone = new JLabel("Telefone:");
        lblTelefone.setBounds(255, 65, 65, 20);
        panelDados.add(lblTelefone);

        txtTelefone = new JTextField();
        txtTelefone.setBounds(320, 65, 155, 22);
        panelDados.add(txtTelefone);

        JLabel lblDataNasc = new JLabel("Nasc. (dd/MM/yyyy):");
        lblDataNasc.setBounds(490, 65, 125, 20);
        panelDados.add(lblDataNasc);

        txtDataNascimento = new JTextField();
        txtDataNascimento.setBounds(615, 65, 90, 22);
        panelDados.add(txtDataNascimento);

        JLabel lblEmail = new JLabel("E-mail:");
        lblEmail.setBounds(15, 105, 60, 20);
        panelDados.add(lblEmail);

        txtEmail = new JTextField();
        txtEmail.setBounds(75, 105, 630, 22);
        panelDados.add(txtEmail);

        JButton btnCadastrar = new JButton("Cadastrar");
        btnCadastrar.setBounds(15, 145, 110, 26);
        btnCadastrar.addActionListener(e -> cadastrarCliente());
        panelDados.add(btnCadastrar);

        JButton btnAtualizar = new JButton("Atualizar");
        btnAtualizar.setBounds(135, 145, 110, 26);
        btnAtualizar.addActionListener(e -> atualizarCliente());
        panelDados.add(btnAtualizar);

        JButton btnExcluir = new JButton("Excluir");
        btnExcluir.setBounds(255, 145, 110, 26);
        btnExcluir.addActionListener(e -> excluirCliente());
        panelDados.add(btnExcluir);

        JButton btnLimpar = new JButton("Limpar");
        btnLimpar.setBounds(375, 145, 110, 26);
        btnLimpar.addActionListener(e -> limparCampos());
        panelDados.add(btnLimpar);

        JPanel panelBusca = new JPanel();
        panelBusca.setBorder(new TitledBorder(null, "Buscar Cliente", TitledBorder.LEADING, TitledBorder.TOP));
        panelBusca.setBounds(10, 205, 724, 65);
        panelBusca.setLayout(null);
        contentPane.add(panelBusca);

        JLabel lblBusca = new JLabel("Código ou CPF:");
        lblBusca.setBounds(15, 25, 100, 20);
        panelBusca.add(lblBusca);

        txtBusca = new JTextField();
        txtBusca.setBounds(115, 25, 210, 22);
        panelBusca.add(txtBusca);

        JButton btnBuscarCodigo = new JButton("Buscar por Código");
        btnBuscarCodigo.setBounds(335, 23, 145, 26);
        btnBuscarCodigo.addActionListener(e -> buscarPorCodigo());
        panelBusca.add(btnBuscarCodigo);

        JButton btnBuscarCpf = new JButton("Buscar por CPF");
        btnBuscarCpf.setBounds(490, 23, 125, 26);
        btnBuscarCpf.addActionListener(e -> buscarPorCpf());
        panelBusca.add(btnBuscarCpf);

        JButton btnListarTodos = new JButton("Todos");
        btnListarTodos.setBounds(625, 23, 85, 26);
        btnListarTodos.addActionListener(e -> carregarTabela());
        panelBusca.add(btnListarTodos);

        JScrollPane scrollPane = new JScrollPane();
        scrollPane.setBounds(10, 280, 724, 230);
        contentPane.add(scrollPane);

        tblClientes = new JTable();
        tblClientes.setModel(new DefaultTableModel(
            new Object[][] {},
            new String[] { "Código", "Nome Completo", "CPF", "Telefone", "E-mail", "Nascimento" }
        ) {
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });

        tblClientes.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                preencherCamposDaTabela();
            }
        });

        scrollPane.setViewportView(tblClientes);
    }

    private void cadastrarCliente() {
        try {
            ClienteDTO cliente = montarObjetoDosCampos();
            clienteService.cadastrar(cliente);
            JOptionPane.showMessageDialog(this, "Cliente cadastrado com sucesso! Código: " + cliente.getCodigo());
            limparCampos();
            carregarTabela();
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Data inválida. Use o formato dd/MM/yyyy.", "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao cadastrar cliente: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void atualizarCliente() {
        try {
            if (txtCodigo.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Selecione ou busque um cliente antes de atualizar.", "Atenção", JOptionPane.WARNING_MESSAGE);
                return;
            }
            ClienteDTO cliente = montarObjetoDosCampos();
            cliente.setCodigo(Integer.parseInt(txtCodigo.getText().trim()));
            clienteService.atualizar(cliente);
            JOptionPane.showMessageDialog(this, "Cliente atualizado com sucesso!");
            limparCampos();
            carregarTabela();
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Data inválida. Use o formato dd/MM/yyyy.", "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao atualizar cliente: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void excluirCliente() {
        try {
            if (txtCodigo.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Selecione ou busque um cliente antes de excluir.", "Atenção", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int codigo = Integer.parseInt(txtCodigo.getText().trim());
            int confirmacao = JOptionPane.showConfirmDialog(
                this,
                "Tem certeza que deseja excluir o cliente de código " + codigo + "?",
                "Confirmar Exclusão",
                JOptionPane.YES_NO_OPTION
            );

            if (confirmacao == JOptionPane.YES_OPTION) {
                clienteService.excluir(codigo);
                JOptionPane.showMessageDialog(this, "Cliente excluído com sucesso!");
                limparCampos();
                carregarTabela();
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao excluir cliente: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void buscarPorCodigo() {
        try {
            int codigo = Integer.parseInt(txtBusca.getText().trim());
            ClienteDTO cliente = clienteService.buscarPorCodigo(codigo);
            if (cliente == null) {
                JOptionPane.showMessageDialog(this, "Nenhum cliente encontrado com o código " + codigo + ".", "Busca", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            preencherCampos(cliente);
            atualizarTabelaUnica(cliente);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Digite um número inteiro válido para o código.", "Atenção", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro na busca: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void buscarPorCpf() {
        try {
            ClienteDTO cliente = clienteService.buscarPorCpf(txtBusca.getText().trim());
            if (cliente == null) {
                JOptionPane.showMessageDialog(this, "Nenhum cliente encontrado com o CPF informado.", "Busca", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            preencherCampos(cliente);
            atualizarTabelaUnica(cliente);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro na busca: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void carregarTabela() {
        try {
            DefaultTableModel modelo = (DefaultTableModel) tblClientes.getModel();
            modelo.setRowCount(0);
            List<ClienteDTO> clientes = clienteService.buscarTodos();
            for (ClienteDTO c : clientes) {
                modelo.addRow(new Object[] {
                    c.getCodigo(),
                    c.getNomeCompleto(),
                    c.getCpf(),
                    c.getTelefone(),
                    c.getEmail(),
                    c.getDataNascimento().format(FORMATO_DATA)
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar clientes: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void atualizarTabelaUnica(ClienteDTO c) {
        DefaultTableModel modelo = (DefaultTableModel) tblClientes.getModel();
        modelo.setRowCount(0);
        modelo.addRow(new Object[] {
            c.getCodigo(),
            c.getNomeCompleto(),
            c.getCpf(),
            c.getTelefone(),
            c.getEmail(),
            c.getDataNascimento().format(FORMATO_DATA)
        });
    }

    private ClienteDTO montarObjetoDosCampos() {
        String dataTexto = txtDataNascimento.getText().trim();
        LocalDate dataNasc = dataTexto.isEmpty() ? null : LocalDate.parse(dataTexto, FORMATO_DATA);
        return new ClienteDTO(
            txtNome.getText().trim(),
            txtCpf.getText().trim(),
            txtTelefone.getText().trim(),
            txtEmail.getText().trim(),
            dataNasc
        );
    }

    private void preencherCampos(ClienteDTO c) {
        txtCodigo.setText(String.valueOf(c.getCodigo()));
        txtNome.setText(c.getNomeCompleto());
        txtCpf.setText(c.getCpf());
        txtTelefone.setText(c.getTelefone());
        txtEmail.setText(c.getEmail());
        txtDataNascimento.setText(c.getDataNascimento().format(FORMATO_DATA));
    }

    private void preencherCamposDaTabela() {
        int linha = tblClientes.getSelectedRow();
        if (linha >= 0) {
            txtCodigo.setText(tblClientes.getValueAt(linha, 0).toString());
            txtNome.setText(tblClientes.getValueAt(linha, 1).toString());
            txtCpf.setText(tblClientes.getValueAt(linha, 2).toString());
            txtTelefone.setText(tblClientes.getValueAt(linha, 3).toString());
            txtEmail.setText(tblClientes.getValueAt(linha, 4).toString());
            txtDataNascimento.setText(tblClientes.getValueAt(linha, 5).toString());
        }
    }

    private void limparCampos() {
        txtCodigo.setText("");
        txtNome.setText("");
        txtCpf.setText("");
        txtTelefone.setText("");
        txtEmail.setText("");
        txtDataNascimento.setText("");
        txtBusca.setText("");
        tblClientes.clearSelection();
    }
}