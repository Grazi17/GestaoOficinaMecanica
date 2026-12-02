
package dto;

public class ServicoDTO {

    private int codigo;
    private String nome;
    private String descricao;
    private double valorMaoObra;
    private int tempoEstimadoMinutos;
    private boolean ativo;

    public ServicoDTO() {
        this.ativo = true;
    }

    public ServicoDTO(String nome, String descricao, double valorMaoObra, int tempoEstimadoMinutos) {
        this.nome = nome;
        this.descricao = descricao;
        this.valorMaoObra = valorMaoObra;
        this.tempoEstimadoMinutos = tempoEstimadoMinutos;
        this.ativo = true;
    }

    

    public int getCodigo() {
		return codigo;
	}

	public void setCodigo(int codigo) {
		this.codigo = codigo;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

	public double getValorMaoObra() {
		return valorMaoObra;
	}

	public void setValorMaoObra(double valorMaoObra) {
		this.valorMaoObra = valorMaoObra;
	}

	public int getTempoEstimadoMinutos() {
		return tempoEstimadoMinutos;
	}

	public void setTempoEstimadoMinutos(int tempoEstimadoMinutos) {
		this.tempoEstimadoMinutos = tempoEstimadoMinutos;
	}

	public boolean isAtivo() {
		return ativo;
	}

	public void setAtivo(boolean ativo) {
		this.ativo = ativo;
	}

	@Override
    public String toString() {
        return String.format("%d - %s (R$ %.2f | %d min)", codigo, nome, valorMaoObra, tempoEstimadoMinutos);
    }
}