package br.edu.ifce.eventif.dto;

import br.edu.ifce.eventif.model.Atividade;

public class AtividadeDetalhe {

    private final Atividade atividade;
    private final long inscritos;
    private final boolean inscrito;

    public AtividadeDetalhe(Atividade atividade, long inscritos, boolean inscrito) {
        this.atividade = atividade;
        this.inscritos = inscritos;
        this.inscrito = inscrito;
    }

    public Atividade getAtividade() { return atividade; }

    public boolean isInscrito() { return inscrito; }

    public long getVagasRestantes() {
        return Math.max(0, atividade.getVagas() - inscritos);
    }

    public boolean isEsgotada() {
        return getVagasRestantes() == 0;
    }
}