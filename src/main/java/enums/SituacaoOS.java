package enums;

public enum SituacaoOS {
    ABERTA("Aberta"),
    EM_EXECUCAO("Em Execução"),
    AGUARDANDO_PECAS("Aguardando Peças"),
    CONCLUIDA("Concluída"),
    CANCELADA("Cancelada");

    private final String descricao;

    SituacaoOS(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    public boolean podeTransicionarPara(SituacaoOS nova) {
        if (nova == null || this == nova) {
            return false;
        }
        switch (this) {
            case ABERTA:
                return nova == EM_EXECUCAO || nova == AGUARDANDO_PECAS || nova == CANCELADA;
            case EM_EXECUCAO:
                return nova == AGUARDANDO_PECAS || nova == CONCLUIDA || nova == CANCELADA;
            case AGUARDANDO_PECAS:
                return nova == EM_EXECUCAO || nova == CONCLUIDA || nova == CANCELADA;
            default:
                return false;
        }
    }

    @Override
    public String toString() {
        return descricao;
    }
}