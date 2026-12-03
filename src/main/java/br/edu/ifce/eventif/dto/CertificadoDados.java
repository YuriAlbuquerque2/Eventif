package br.edu.ifce.eventif.dto;

import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.Evento;

import java.util.List;

public class CertificadoDados {

    private final String nomeParticipante;
    private final Evento evento;
    private final List<Atividade> atividades;
    private final int cargaHorariaTotal;

    public CertificadoDados(String nomeParticipante, Evento evento,
                            List<Atividade> atividades, int cargaHorariaTotal) {
        this.nomeParticipante = nomeParticipante;
        this.evento = evento;
        this.atividades = atividades;
        this.cargaHorariaTotal = cargaHorariaTotal;
    }

    public String getNomeParticipante() { return nomeParticipante; }
    public Evento getEvento() { return evento; }
    public List<Atividade> getAtividades() { return atividades; }
    public int getCargaHorariaTotal() { return cargaHorariaTotal; }
}