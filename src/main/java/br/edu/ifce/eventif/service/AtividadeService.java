package br.edu.ifce.eventif.service;

import br.edu.ifce.eventif.dto.AtividadeForm;
import br.edu.ifce.eventif.exception.RegraNegocioException;
import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.model.StatusEvento;
import br.edu.ifce.eventif.repository.AtividadeRepository;
import br.edu.ifce.eventif.repository.InscricaoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class AtividadeService {

    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final AtividadeRepository atividadeRepository;
    private final InscricaoRepository inscricaoRepository;
    private final EventoService eventoService;

    public AtividadeService(AtividadeRepository atividadeRepository,
                            InscricaoRepository inscricaoRepository,
                            EventoService eventoService) {
        this.atividadeRepository = atividadeRepository;
        this.inscricaoRepository = inscricaoRepository;
        this.eventoService = eventoService;
    }

    // RS05: só o dono do evento chega até aqui (senão, 403)
    public Evento buscarEvento(Long eventoId, String email) {
        return eventoService.buscarDoOrganizador(eventoId, email);
    }

    public Evento buscarEventoEditavel(Long eventoId, String email) {
        Evento evento = buscarEvento(eventoId, email);
        if (evento.getStatus() == StatusEvento.ENCERRADO) {
            throw new RegraNegocioException("Evento encerrado: não é possível alterar suas atividades.");
        }
        return evento;
    }

    public List<Atividade> listar(Long eventoId, String email) {
        return atividadeRepository.findByEventoOrderByInicio(buscarEvento(eventoId, email));
    }

    public Atividade buscar(Long eventoId, Long id, String email) {
        Evento evento = buscarEvento(eventoId, email);
        Atividade atividade = atividadeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Atividade não encontrada"));
        // a atividade precisa pertencer ao evento da URL
        if (!atividade.getEvento().getId().equals(evento.getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Atividade não encontrada");
        }
        return atividade;
    }

    public Atividade buscarParaEdicao(Long eventoId, Long id, String email) {
        buscarEventoEditavel(eventoId, email);
        return buscar(eventoId, id, email);
    }

    @Transactional
    public Atividade criar(Long eventoId, AtividadeForm form, String email) {
        Evento evento = buscarEventoEditavel(eventoId, email);
        validar(form, evento);
        Atividade atividade = new Atividade();
        atividade.setEvento(evento);
        preencher(atividade, form);
        return atividadeRepository.save(atividade);
    }

    @Transactional
    public Atividade atualizar(Long eventoId, Long id, AtividadeForm form, String email) {
        Atividade atividade = buscarParaEdicao(eventoId, id, email);
        validar(form, atividade.getEvento());

        long inscritos = inscricaoRepository.countByAtividade(atividade);
        if (form.getVagas() < inscritos) {
            throw new RegraNegocioException("Já existem " + inscritos
                    + " inscritos; as vagas não podem ser menos que isso.");
        }
        preencher(atividade, form);
        return atividadeRepository.save(atividade);
    }

    @Transactional
    public void excluir(Long eventoId, Long id, String email) {
        Atividade atividade = buscarParaEdicao(eventoId, id, email);
        if (inscricaoRepository.countByAtividade(atividade) > 0) {
            throw new RegraNegocioException("Não é possível excluir: existem inscrições nesta atividade.");
        }
        atividade.getEvento().getAtividades().remove(atividade);
        atividadeRepository.delete(atividade);
    }

    // RN02: fim > início, dentro do período do evento
    private void validar(AtividadeForm form, Evento evento) {
        if (!form.getFim().isAfter(form.getInicio())) {
            throw new RegraNegocioException("O fim da atividade deve ser posterior ao início.");
        }
        LocalDate dataInicio = form.getInicio().toLocalDate();
        LocalDate dataFim = form.getFim().toLocalDate();
        if (dataInicio.isBefore(evento.getDataInicio()) || dataFim.isAfter(evento.getDataFim())) {
            throw new RegraNegocioException("A atividade deve ocorrer dentro do período do evento ("
                    + evento.getDataInicio().format(DATA) + " a " + evento.getDataFim().format(DATA) + ").");
        }
    }

    private void preencher(Atividade atividade, AtividadeForm form) {
        atividade.setTitulo(form.getTitulo().trim());
        atividade.setTipo(form.getTipo());
        atividade.setMinistrante(form.getMinistrante().trim());
        atividade.setInicio(form.getInicio());
        atividade.setFim(form.getFim());
        atividade.setCargaHoraria(form.getCargaHoraria());
        atividade.setVagas(form.getVagas());
    }
}