package br.edu.ifce.eventif.service;

import br.edu.ifce.eventif.dto.AtividadeDetalhe;
import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.model.StatusEvento;
import br.edu.ifce.eventif.repository.AtividadeRepository;
import br.edu.ifce.eventif.repository.EventoRepository;
import br.edu.ifce.eventif.repository.InscricaoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CatalogoService {

    private static final int TAMANHO_PAGINA = 6;

    private final EventoRepository eventoRepository;
    private final AtividadeRepository atividadeRepository;
    private final InscricaoRepository inscricaoRepository;

    public CatalogoService(EventoRepository eventoRepository,
                           AtividadeRepository atividadeRepository,
                           InscricaoRepository inscricaoRepository) {
        this.eventoRepository = eventoRepository;
        this.atividadeRepository = atividadeRepository;
        this.inscricaoRepository = inscricaoRepository;
    }

    // RF09: eventos publicados, paginados, com filtro opcional por categoria
    public Page<Evento> listarPublicados(Long categoriaId, int pagina) {
        Pageable pageable = PageRequest.of(Math.max(pagina, 0), TAMANHO_PAGINA, Sort.by("dataInicio").ascending());
        if (categoriaId == null) {
            return eventoRepository.findByStatus(StatusEvento.PUBLICADO, pageable);
        }
        return eventoRepository.findByStatusAndCategoriaId(StatusEvento.PUBLICADO, categoriaId, pageable);
    }

    // RF10: só eventos publicados são exibidos ao público
    public Evento buscarPublicado(Long id) {
        return eventoRepository.findById(id)
                .filter(e -> e.getStatus() == StatusEvento.PUBLICADO)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Evento não encontrado"));
    }

    public List<AtividadeDetalhe> detalharAtividades(Evento evento, String email) {
        return atividadeRepository.findByEventoOrderByInicio(evento).stream()
                .map(a -> montar(a, email))
                .toList();
    }

    private AtividadeDetalhe montar(Atividade atividade, String email) {
        long inscritos = inscricaoRepository.countByAtividade(atividade);
        boolean inscrito = email != null
                && inscricaoRepository.existsByUsuarioEmailAndAtividade(email, atividade);
        return new AtividadeDetalhe(atividade, inscritos, inscrito);
    }
}