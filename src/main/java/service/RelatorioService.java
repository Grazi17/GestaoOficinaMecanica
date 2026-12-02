package service;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;

import dao.BancoDados;
import dao.OrdemServicoDAO;
import dao.RelatorioDAO;
import dto.OrdemServicoDTO;
import enums.SituacaoOS;

public class RelatorioService {

    public List<OrdemServicoDTO> gerarRelatorioOS(LocalDate inicio, LocalDate fim,
                                                  SituacaoOS situacao) throws SQLException, IOException {
        validarPeriodo(inicio, fim);
        try {
            Connection conn = BancoDados.conectar();
            return new OrdemServicoDAO(conn).buscarPorPeriodoESituacao(inicio, fim, situacao);
        } finally {
            BancoDados.desconectar();
        }
    }

    public List<Object[]> gerarRelatorioFaturamento(LocalDate inicio, LocalDate fim) throws SQLException, IOException {
        validarPeriodo(inicio, fim);
        try {
            Connection conn = BancoDados.conectar();
            return new RelatorioDAO(conn).buscarFaturamentoPorPeriodo(inicio, fim);
        } finally {
            BancoDados.desconectar();
        }
    }

    public List<Object[]> gerarRelatorioServicosMaisRealizados() throws SQLException, IOException {
        try {
            Connection conn = BancoDados.conectar();
            return new RelatorioDAO(conn).buscarServicosMaisRealizados();
        } finally {
            BancoDados.desconectar();
        }
    }

    public List<Object[]> gerarRelatorioPecasMaisUtilizadas() throws SQLException, IOException {
        try {
            Connection conn = BancoDados.conectar();
            return new RelatorioDAO(conn).buscarPecasMaisUtilizadas();
        } finally {
            BancoDados.desconectar();
        }
    }

    // Exporta os dados exibidos na tabela de qualquer relatorio para arquivo .xls
    public File exportarParaXLS(File arquivoDestino, String nomeAba,
                                String[] colunas, List<Object[]> dados) throws IOException {
        if (arquivoDestino == null) {
            throw new IllegalArgumentException("Selecione um destino para salvar o arquivo.");
        }
        if (dados == null || dados.isEmpty()) {
            throw new IllegalArgumentException("Não há dados gerados para exportar.");
        }

        File arquivoFinal = arquivoDestino.getName().toLowerCase().endsWith(".xls")
            ? arquivoDestino
            : new File(arquivoDestino.getAbsolutePath() + ".xls");

        try (Workbook workbook = new HSSFWorkbook();
             FileOutputStream fos = new FileOutputStream(arquivoFinal)) {

            Sheet sheet = workbook.createSheet(nomeAba);

            CellStyle estiloCabecalho = workbook.createCellStyle();
            Font fonteNegrito = workbook.createFont();
            fonteNegrito.setBold(true);
            estiloCabecalho.setFont(fonteNegrito);

            Row headerRow = sheet.createRow(0);
            for (int c = 0; c < colunas.length; c++) {
                Cell cell = headerRow.createCell(c);
                cell.setCellValue(colunas[c]);
                cell.setCellStyle(estiloCabecalho);
            }

            for (int r = 0; r < dados.size(); r++) {
                Row row = sheet.createRow(r + 1);
                Object[] linha = dados.get(r);
                for (int c = 0; c < linha.length; c++) {
                    Cell cell = row.createCell(c);
                    Object valor = linha[c];
                    if (valor == null) {
                        cell.setCellValue("");
                    } else if (valor instanceof Number) {
                        cell.setCellValue(((Number) valor).doubleValue());
                    } else {
                        cell.setCellValue(valor.toString());
                    }
                }
            }

            for (int c = 0; c < colunas.length; c++) {
                sheet.autoSizeColumn(c);
            }

            workbook.write(fos);
            LogService.registrar("EXPORTACAO_XLS", "RELATORIO", nomeAba,
                "SUCESSO", "Relatório exportado para: " + arquivoFinal.getAbsolutePath());
            return arquivoFinal;
        } catch (IOException e) {
            LogService.registrarErro("EXPORTACAO_XLS", "RELATORIO", nomeAba, e);
            throw e;
        }
    }

    private void validarPeriodo(LocalDate inicio, LocalDate fim) {
        if (inicio == null || fim == null) {
            throw new IllegalArgumentException("Informe a data inicial e a data final.");
        }
        if (inicio.isAfter(fim)) {
            throw new IllegalArgumentException("A data inicial não pode ser posterior à data final.");
        }
    }
}