
package dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import enums.SituacaoOS;

public class OrdemServicoDTO {

    private int codigo;
    private VeiculoDTO veiculo;
    private LocalDate dataEntrada;
    private int quilometragemVeiculo;
    private String descricaoProblemas;
    private String diagnosticoInicial;
    private String observacoes;
    private SituacaoOS situacao;
    private String motivoCancelamento;
    private LocalDateTime dataInicioExecucao;
    private LocalDateTime dataUltimaAlteracao;
    private double valorTotal;

    public OrdemServicoDTO() {
        this.situacao = SituacaoOS.ABERTA;
    }

    public int getCodigo() {
        return codigo;
    }

    public void setCodigo(int codigo) {
        this.codigo = codigo;
    }

    public VeiculoDTO getVeiculo() {
        return veiculo;
    }

    public void setVeiculo(VeiculoDTO veiculo) {
        this.veiculo = veiculo;
    }

    public LocalDate getDataEntrada() {
        return dataEntrada;
    }

    public void setDataEntrada(LocalDate dataEntrada) {
        this.dataEntrada = dataEntrada;
    }

    public int getQuilometragemVeiculo() {
        return quilometragemVeiculo;
    }

    public void setQuilometragemVeiculo(int quilometragemVeiculo) {
        this.quilometragemVeiculo = quilometragemVeiculo;
    }

    public String getDescricaoProblemas() {
        return descricaoProblemas;
    }

    public void setDescricaoProblemas(String descricaoProblemas) {
        this.descricaoProblemas = descricaoProblemas;
    }

    public String getDiagnosticoInicial() {
        return diagnosticoInicial;
    }

    public void setDiagnosticoInicial(String diagnosticoInicial) {
        this.diagnosticoInicial = diagnosticoInicial;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public SituacaoOS getSituacao() {
        return situacao;
    }

    public void setSituacao(SituacaoOS situacao) {
        this.situacao = situacao;
    }

    public String getMotivoCancelamento() {
        return motivoCancelamento;
    }

    public void setMotivoCancelamento(String motivoCancelamento) {
        this.motivoCancelamento = motivoCancelamento;
    }

    public LocalDateTime getDataInicioExecucao() {
        return dataInicioExecucao;
    }

    public void setDataInicioExecucao(LocalDateTime dataInicioExecucao) {
        this.dataInicioExecucao = dataInicioExecucao;
    }

    public LocalDateTime getDataUltimaAlteracao() {
        return dataUltimaAlteracao;
    }

    public void setDataUltimaAlteracao(LocalDateTime dataUltimaAlteracao) {
        this.dataUltimaAlteracao = dataUltimaAlteracao;
    }

    public double getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(double valorTotal) {
        this.valorTotal = valorTotal;
    }

    @Override
    public String toString() {
        String placa = (veiculo != null) ? veiculo.getPlaca() : "";
        return "OS #" + codigo + " - " + placa + " (" + situacao + ")";
    }
}