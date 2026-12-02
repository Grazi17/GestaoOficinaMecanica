package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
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

import dto.ClienteDTO;
import dto.VeiculoDTO;
import service.ClienteService;
import service.VeiculoService;

public class VeiculoWindow extends JFrame {

    private static final long serialVersionUID = 1L;

    private JTextField txtCodigo, txtPlaca, txtMarca, txtModelo, txtAno, txtCor, txtKm, txtBusca;
    private JComboBox<ClienteDTO> cbCliente;
    private JTable tblVeiculos;

    private final VeiculoService veiculoService = new VeiculoService();
    private final ClienteService clienteService = new ClienteService();

    public VeiculoWindow() {
        initComponents();
        carregarClientes();
        carregarTabela(null);
    }

    private void initComponents() {
        setTitle("Gestão de Veículos");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(860, 580);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        // Formulario
        JPanel panelForm = new JPanel(new GridLayout(4, 4, 8, 8));
        panelForm.setBorder(BorderFactory.createTitledBorder("Dados do Veículo"));

        txtCodigo = new JTextField();
        txtCodigo.setEditable(false);
        cbCliente = new JComboBox<>();
        txtPlaca = new JTextField();
        txtMarca = new JTextField();
        txtModelo = new JTextField();
        txtAno = new JTextField();
        txtCor = new JTextField();
        txtKm = new JTextField();

        panelForm.add(new JLabel("Código:"));
        panelForm.add(txtCodigo);
        panelForm.add(new JLabel("Proprietário (Cliente):"));
        panelForm.add(cbCliente);

        panelForm.add(new JLabel("Placa:"));
        panelForm.add(txtPlaca);
        panelForm.add(new JLabel("Marca:"));
        panelForm.add(txtMarca);

        panelForm.add(new JLabel("Modelo:"));
        panelForm.add(txtModelo);
        panelForm.add(new JLabel("Ano de Fabricação:"));
        panelForm.add(txtAno);

        panelForm.add(new JLabel("Cor:"));
        panelForm.add(txtCor);
        panelForm.add(new JLabel("Quilometragem Atual:"));
        panelForm.add(txtKm);

        // Botoes CRUD
        JPanel panelAcoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnCadastrar = new JButton("Cadastrar");
        btnCadastrar.addActionListener(e -> cadastrar());
        JButton btnAtualizar = new JButton("Atualizar");
        btnAtualizar.addActionListener(e -> atualizar());
        JButton btnExcluir = new JButton("Excluir");
        btnExcluir.addActionListener(e -> excluir());
        JButton btnLimpar = new JButton("Limpar");
        btnLimpar.addActionListener(e -> limparCampos());
        JButton btnListarDoCliente = new JButton("Listar Veículos do Cliente Selecionado");
        btnListarDoCliente.addActionListener(e -> listarDoClienteSelecionado());

        panelAcoes.add(btnCadastrar);
        panelAcoes.add(btnAtualizar);
        panelAcoes.add(btnExcluir);
        panelAcoes.add(btnLimpar);
        panelAcoes.add(btnListarDoCliente);

        // Painel de Busca (HU 6)
        JPanel panelBusca = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelBusca.setBorder(BorderFactory.createTitledBorder("Buscar Veículos"));
        txtBusca = new JTextField(18);
        JButton btnBuscaCod = new JButton("Por Código");
        btnBuscaCod.addActionListener(e -> buscarPorCodigo());
        JButton btnBuscaPlaca = new JButton("Por Placa");
        btnBuscaPlaca.addActionListener(e -> buscarPorPlaca());
        JButton btnBuscaCpf = new JButton("Por CPF Proprietário");
        btnBuscaCpf.addActionListener(e -> buscarPorCpf());
        JButton btnTodos = new JButton("Todos");
        btnTodos.addActionListener(e -> carregarTabela(null));

        panelBusca.add(new JLabel("Código / Placa / CPF:"));
        panelBusca.add(txtBusca);
        panelBusca.add(btnBuscaCod);
        panelBusca.add(btnBuscaPlaca);
        panelBusca.add(btnBuscaCpf);
        panelBusca.add(btnTodos);

        JPanel panelNorte = new JPanel(new BorderLayout(5, 5));
        panelNorte.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
        panelNorte.add(panelForm, BorderLayout.NORTH);
        panelNorte.add(panelAcoes, BorderLayout.CENTER);
        panelNorte.add(panelBusca, BorderLayout.SOUTH);
        add(panelNorte, BorderLayout.NORTH);

        // Tabela
        tblVeiculos = new JTable(new DefaultTableModel(
            new Object[][] {},
            new String[] { "Código", "Placa", "Marca", "Modelo", "Ano", "Cor", "KM", "Cód. Cliente", "Proprietário", "CPF" }
        ) {
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });

        tblVeiculos.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                preencherDaTabela();
            }
        });

        add(new JScrollPane(tblVeiculos), BorderLayout.CENTER);
    }

    private void carregarClientes() {
        try {
            cbCliente.removeAllItems();
            for (ClienteDTO c : clienteService.buscarTodos()) {
                cbCliente.addItem(c);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar clientes: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cadastrar() {
        try {
            VeiculoDTO v = montarObjeto();
            veiculoService.cadastrar(v);
            JOptionPane.showMessageDialog(this, "Veículo cadastrado com sucesso! Código: " + v.getCodigo());
            limparCampos();
            carregarTabela(null);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Ano e Quilometragem devem ser números inteiros válidos.", "Atenção", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao cadastrar veículo: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void atualizar() {
        try {
            if (txtCodigo.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Selecione um veículo na tabela antes de atualizar.", "Atenção", JOptionPane.WARNING_MESSAGE);
                return;
            }
            VeiculoDTO v = montarObjeto();
            v.setCodigo(Integer.parseInt(txtCodigo.getText().trim()));
            veiculoService.atualizar(v);
            JOptionPane.showMessageDialog(this, "Veículo atualizado com sucesso!");
            limparCampos();
            carregarTabela(null);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Ano e Quilometragem devem ser números inteiros válidos.", "Atenção", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao atualizar veículo: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void excluir() {
        try {
            if (txtCodigo.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Selecione um veículo na tabela antes de excluir.", "Atenção", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int codigo = Integer.parseInt(txtCodigo.getText().trim());
            int conf = JOptionPane.showConfirmDialog(this, "Deseja excluir o veículo código " + codigo + "?",
                "Confirmar Exclusão", JOptionPane.YES_NO_OPTION);
            if (conf == JOptionPane.YES_OPTION) {
                veiculoService.excluir(codigo);
                JOptionPane.showMessageDialog(this, "Veículo excluído com sucesso!");
                limparCampos();
                carregarTabela(null);
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao excluir veículo: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void buscarPorCodigo() {
        try {
            int codigo = Integer.parseInt(txtBusca.getText().trim());
            VeiculoDTO v = veiculoService.buscarPorCodigo(codigo);
            if (v == null) {
                JOptionPane.showMessageDialog(this, "Nenhum veículo encontrado com esse código.", "Busca", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            carregarTabela(Collections.singletonList(v));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Digite um código numérico válido.", "Atenção", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro na busca: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void buscarPorPlaca() {
        try {
            VeiculoDTO v = veiculoService.buscarPorPlaca(txtBusca.getText().trim());
            if (v == null) {
                JOptionPane.showMessageDialog(this, "Nenhum veículo encontrado com essa placa.", "Busca", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            carregarTabela(Collections.singletonList(v));
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro na busca: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void buscarPorCpf() {
        try {
            List<VeiculoDTO> lista = veiculoService.buscarPorCpfProprietario(txtBusca.getText().trim());
            if (lista.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nenhum veículo encontrado para o CPF informado.", "Busca", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            carregarTabela(lista);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro na busca: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void listarDoClienteSelecionado() {
        try {
            ClienteDTO cliente = (ClienteDTO) cbCliente.getSelectedItem();
            if (cliente == null) {
                JOptionPane.showMessageDialog(this, "Selecione um cliente.", "Atenção", JOptionPane.WARNING_MESSAGE);
                return;
            }
            List<VeiculoDTO> lista = veiculoService.buscarPorCliente(cliente.getCodigo());
            if (lista.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Este cliente não possui veículos cadastrados.", "Busca", JOptionPane.INFORMATION_MESSAGE);
            }
            carregarTabela(lista);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao listar veículos: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void carregarTabela(List<VeiculoDTO> listaInformada) {
        try {
            List<VeiculoDTO> lista = (listaInformada != null) ? listaInformada : veiculoService.buscarTodos();
            DefaultTableModel modelo = (DefaultTableModel) tblVeiculos.getModel();
            modelo.setRowCount(0);
            for (VeiculoDTO v : lista) {
                modelo.addRow(new Object[] {
                    v.getCodigo(), v.getPlaca(), v.getMarca(), v.getModelo(),
                    v.getAnoFabricacao(), v.getCor(), v.getQuilometragemAtual(),
                    v.getCliente().getCodigo(), v.getCliente().getNomeCompleto(), v.getCliente().getCpf()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar veículos: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private VeiculoDTO montarObjeto() {
        ClienteDTO cliente = (ClienteDTO) cbCliente.getSelectedItem();
        int ano = Integer.parseInt(txtAno.getText().trim());
        int km = Integer.parseInt(txtKm.getText().trim());
        return new VeiculoDTO(
            cliente,
            txtPlaca.getText().trim(),
            txtMarca.getText().trim(),
            txtModelo.getText().trim(),
            ano,
            txtCor.getText().trim(),
            km
        );
    }

    private void preencherDaTabela() {
        int linha = tblVeiculos.getSelectedRow();
        if (linha >= 0) {
            txtCodigo.setText(tblVeiculos.getValueAt(linha, 0).toString());
            txtPlaca.setText(tblVeiculos.getValueAt(linha, 1).toString());
            txtMarca.setText(tblVeiculos.getValueAt(linha, 2).toString());
            txtModelo.setText(tblVeiculos.getValueAt(linha, 3).toString());
            txtAno.setText(tblVeiculos.getValueAt(linha, 4).toString());
            txtCor.setText(tblVeiculos.getValueAt(linha, 5).toString());
            txtKm.setText(tblVeiculos.getValueAt(linha, 6).toString());

            int codCliente = Integer.parseInt(tblVeiculos.getValueAt(linha, 7).toString());
            for (int i = 0; i < cbCliente.getItemCount(); i++) {
                if (cbCliente.getItemAt(i).getCodigo() == codCliente) {
                    cbCliente.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    private void limparCampos() {
        txtCodigo.setText("");
        txtPlaca.setText("");
        txtMarca.setText("");
        txtModelo.setText("");
        txtAno.setText("");
        txtCor.setText("");
        txtKm.setText("");
        txtBusca.setText("");
        tblVeiculos.clearSelection();
    }
}