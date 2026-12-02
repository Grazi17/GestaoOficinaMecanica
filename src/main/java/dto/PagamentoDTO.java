package dto;

import java.time.LocalDate;
import enums.FormaPagamento;

public class PagamentoDTO {

    private int codigo;
    private OrdemServicoDTO ordemServico;
    private double valorPago;
    private LocalDate dataPagamento;
    private FormaPagamento formaPagamento;

    public PagamentoDTO() {}

    public PagamentoDTO(OrdemServicoDTO ordemServico, double valorPago,
                        LocalDate dataPagamento, FormaPagamento formaPagamento) {
        this.ordemServico = ordemServico;
        this.valorPago = valorPago;
        this.dataPagamento = dataPagamento;
        this.formaPagamento = formaPagamento;
    }

	public int getCodigo() {
		return codigo;
	}

	public void setCodigo(int codigo) {
		this.codigo = codigo;
	}

	public OrdemServicoDTO getOrdemServico() {
		return ordemServico;
	}

	public void setOrdemServico(OrdemServicoDTO ordemServico) {
		this.ordemServico = ordemServico;
	}

	public double getValorPago() {
		return valorPago;
	}

	public void setValorPago(double valorPago) {
		this.valorPago = valorPago;
	}

	public LocalDate getDataPagamento() {
		return dataPagamento;
	}

	public void setDataPagamento(LocalDate dataPagamento) {
		this.dataPagamento = dataPagamento;
	}

	public FormaPagamento getFormaPagamento() {
		return formaPagamento;
	}

	public void setFormaPagamento(FormaPagamento formaPagamento) {
		this.formaPagamento = formaPagamento;
	}
    
}