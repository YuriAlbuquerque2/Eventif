package br.edu.ifce.eventif.service;

import br.edu.ifce.eventif.exception.RegraNegocioException;
import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.Inscricao;
import br.edu.ifce.eventif.model.StatusEvento;
import br.edu.ifce.eventif.repository.InscricaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PresencaService {

    private final AtividadeService atividadeService;
    private final InscricaoRepository inscricaoRepository;

    public PresencaService(AtividadeService atividadeService, InscricaoRepository inscricaoRepository) {
        this.atividadeService = atividadeService;
        this.inscricaoRepository = inscricaoRepository;
    }

    public List<Inscricao> listarInscritos(Atividade atividade) {
        return inscricaoRepository.findByAtividadeOrderByUsuarioNomeAsc(atividade);
    }

    @Transactional
    public void registrarPresenca(Long eventoId, Long atividadeId, List<Long> presentes, String email) {
        // RS05: só o organizador dono do evento chega até aqui (senão, 403)
        Atividade atividade = atividadeService.buscar(eventoId, atividadeId, email);

        if (atividade.getEvento().getStatus() == StatusEvento.ENCERRADO) {
            throw new RegraNegocioException("Evento encerrado: a presença não pode mais ser alterada.");
        }

        // só as inscrições DESTA atividade são alteradas; ids estranhos enviados no formulário são ignorados
        List<Inscricao> inscricoes = inscricaoRepository.findByAtividadeOrderByUsuarioNomeAsc(atividade);
        for (Inscricao inscricao : inscricoes) {
            inscricao.setPresente(presentes.contains(inscricao.getId()));
        }
        inscricaoRepository.saveAll(inscricoes);
    }
}