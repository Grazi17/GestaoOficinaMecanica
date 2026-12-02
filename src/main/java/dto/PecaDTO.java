package dto;

public class PecaDTO {

    private int codigo;
    private String nome;
    private String descricao;
    private String fabricante;
    private double precoUnitario;
    private int quantidadeDisponivel;

    public PecaDTO() {}

    public PecaDTO(String nome, String descricao, String fabricante, double precoUnitario, int quantidadeDisponivel) {
        this.nome = nome;
        this.descricao = descricao;
        this.fabricante = fabricante;
        this.precoUnitario = precoUnitario;
        this.quantidadeDisponivel = quantidadeDisponivel;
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

	public String getFabricante() {
		return fabricante;
	}

	public void setFabricante(String fabricante) {
		this.fabricante = fabricante;
	}

	public double getPrecoUnitario() {
		return precoUnitario;
	}

	public void setPrecoUnitario(double precoUnitario) {
		this.precoUnitario = precoUnitario;
	}

	public int getQuantidadeDisponivel() {
		return quantidadeDisponivel;
	}

	public void setQuantidadeDisponivel(int quantidadeDisponivel) {
		this.quantidadeDisponivel = quantidadeDisponivel;
	}

	@Override
    public String toString() {
        return String.format("%d - %s (R$ %.2f | Estoque: %d)", codigo, nome, precoUnitario, quantidadeDisponivel);
    }
}