package service;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import dao.BancoDados;
import dao.ClienteDAO;
import dao.VeiculoDAO;
import dto.VeiculoDTO;

public class VeiculoService {

    public void cadastrar(VeiculoDTO veiculo) throws SQLException, IOException {
        try {
            validarCampos(veiculo, true);
            veiculo.setPlaca(veiculo.getPlaca().trim().toUpperCase());

            Connection conn = BancoDados.conectar();
            ClienteDAO clienteDAO = new ClienteDAO(conn);
            VeiculoDAO dao = new VeiculoDAO(conn);

            if (clienteDAO.buscarPorCodigo(veiculo.getCliente().getCodigo()) == null) {
                throw new IllegalArgumentException("O cliente proprietário selecionado não existe.");
            }

            if (dao.buscarPorPlaca(veiculo.getPlaca()) != null) {
                throw new IllegalArgumentException("Já existe um veículo cadastrado com esta placa.");
            }

            dao.cadastrar(veiculo);
            LogService.registrar("CADASTRO", "VEICULO", String.valueOf(veiculo.getCodigo()),
                "SUCESSO", "Veículo cadastrado: " + veiculo.getPlaca() + " - " + veiculo.getModelo());
        } catch (Exception e) {
            LogService.registrarErro("CADASTRO", "VEICULO", "N/A", e);
            throw e;
        } finally {
            BancoDados.desconectar();
        }
    }

    public List<VeiculoDTO> buscarTodos() throws SQLException, IOException {
        try {
            Connection conn = BancoDados.conectar();
            return new VeiculoDAO(conn).buscarTodos();
        } finally {
            BancoDados.desconectar();
        }
    }

    public VeiculoDTO buscarPorCodigo(int codigo) throws SQLException, IOException {
        try {
            Connection conn = BancoDados.conectar();
            return new VeiculoDAO(conn).buscarPorCodigo(codigo);
        } finally {
            BancoDados.desconectar();
        }
    }

    public VeiculoDTO buscarPorPlaca(String placa) throws SQLException, IOException {
        if (placa == null || placa.trim().isEmpty()) {
            throw new IllegalArgumentException("Informe uma placa para busca.");
        }
        try {
            Connection conn = BancoDados.conectar();
            return new VeiculoDAO(conn).buscarPorPlaca(placa.trim());
        } finally {
            BancoDados.desconectar();
        }
    }

    public List<VeiculoDTO> buscarPorCpfProprietario(String cpf) throws SQLException, IOException {
        if (cpf == null || cpf.trim().isEmpty()) {
            throw new IllegalArgumentException("Informe o CPF do proprietário.");
        }
        try {
            Connection conn = BancoDados.conectar();
            return new VeiculoDAO(conn).buscarPorCpfProprietario(cpf.trim());
        } finally {
            BancoDados.desconectar();
        }
    }

    public List<VeiculoDTO> buscarPorCliente(int codigoCliente) throws SQLException, IOException {
        try {
            Connection conn = BancoDados.conectar();
            return new VeiculoDAO(conn).buscarPorCliente(codigoCliente);
        } finally {
            BancoDados.desconectar();
        }
    }

    public void atualizar(VeiculoDTO veiculo) throws SQLException, IOException {
        try {
            if (veiculo.getCodigo() <= 0) {
                throw new IllegalArgumentException("Selecione ou busque um veículo válido para atualizar.");
            }
            validarCampos(veiculo, false);
            veiculo.setPlaca(veiculo.getPlaca().trim().toUpperCase());

            Connection conn = BancoDados.conectar();
            VeiculoDAO dao = new VeiculoDAO(conn);

            if (dao.buscarPorCodigo(veiculo.getCodigo()) == null) {
                throw new IllegalArgumentException("Veículo não encontrado para atualização.");
            }

            VeiculoDTO existente = dao.buscarPorPlaca(veiculo.getPlaca());
            if (existente != null && existente.getCodigo() != veiculo.getCodigo()) {
                throw new IllegalArgumentException("Esta placa já está cadastrada para outro veículo.");
            }

            dao.atualizar(veiculo);
            LogService.registrar("ATUALIZACAO", "VEICULO", String.valueOf(veiculo.getCodigo()),
                "SUCESSO", "Veículo atualizado: " + veiculo.getPlaca());
        } catch (Exception e) {
            LogService.registrarErro("ATUALIZACAO", "VEICULO", String.valueOf(veiculo.getCodigo()), e);
            throw e;
        } finally {
            BancoDados.desconectar();
        }
    }

    public void excluir(int codigo) throws SQLException, IOException {
        try {
            if (codigo <= 0) {
                throw new IllegalArgumentException("Informe um código de veículo válido.");
            }

            Connection conn = BancoDados.conectar();
            VeiculoDAO dao = new VeiculoDAO(conn);

            if (dao.buscarPorCodigo(codigo) == null) {
                throw new IllegalArgumentException("Veículo não encontrado.");
            }

            if (dao.possuiOrdensServico(codigo)) {
                throw new IllegalArgumentException(
                    "Não é possível excluir: veículo vinculado a ordens de serviço."
                );
            }

            dao.excluir(codigo);
            LogService.registrar("EXCLUSAO", "VEICULO", String.valueOf(codigo),
                "SUCESSO", "Veículo excluído do sistema.");
        } catch (Exception e) {
            LogService.registrarErro("EXCLUSAO", "VEICULO", String.valueOf(codigo), e);
            throw e;
        } finally {
            BancoDados.desconectar();
        }
    }

    private void validarCampos(VeiculoDTO v, boolean exigirCliente) {
        if (exigirCliente && (v.getCliente() == null || v.getCliente().getCodigo() <= 0)) {
            throw new IllegalArgumentException("Selecione um cliente proprietário.");
        }
        if (v.getPlaca() == null || v.getPlaca().trim().isEmpty()) {
            throw new IllegalArgumentException("O campo Placa é obrigatório.");
        }
        if (v.getMarca() == null || v.getMarca().trim().isEmpty()) {
            throw new IllegalArgumentException("O campo Marca é obrigatório.");
        }
        if (v.getModelo() == null || v.getModelo().trim().isEmpty()) {
            throw new IllegalArgumentException("O campo Modelo é obrigatório.");
        }
        if (v.getCor() == null || v.getCor().trim().isEmpty()) {
            throw new IllegalArgumentException("O campo Cor é obrigatório.");
        }
        int anoAtual = LocalDate.now().getYear();
        if (v.getAnoFabricacao() < 1900 || v.getAnoFabricacao() > anoAtual + 1) {
            throw new IllegalArgumentException("Ano de fabricação inválido.");
        }
        if (v.getQuilometragemAtual() < 0) {
            throw new IllegalArgumentException("A quilometragem atual não pode ser negativa.");
        }
    }
}