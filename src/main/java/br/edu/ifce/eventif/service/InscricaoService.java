package br.edu.ifce.eventif.service;

import br.edu.ifce.eventif.exception.RegraNegocioException;
import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.Inscricao;
import br.edu.ifce.eventif.model.StatusEvento;
import br.edu.ifce.eventif.model.Usuario;
import br.edu.ifce.eventif.repository.AtividadeRepository;
import br.edu.ifce.eventif.repository.InscricaoRepository;
import br.edu.ifce.eventif.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class InscricaoService {

    private final InscricaoRepository inscricaoRepository;
    private final AtividadeRepository atividadeRepository;
    private final UsuarioRepository usuarioRepository;

    public InscricaoService(InscricaoRepository inscricaoRepository,
                            AtividadeRepository atividadeRepository,
                            UsuarioRepository usuarioRepository) {
        this.inscricaoRepository = inscricaoRepository;
        this.atividadeRepository = atividadeRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public Long eventoIdDaAtividade(Long atividadeId) {
        return atividadeRepository.findById(atividadeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Atividade não encontrada"))
                .getEvento().getId();
    }

    @Transactional
    public Inscricao inscrever(Long atividadeId, String email) {
        // trava a linha da atividade até o fim da transação (evita estourar as vagas)
        Atividade atividade = atividadeRepository.buscarParaInscricao(atividadeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Atividade não encontrada"));
        // RS06: o usuário vem da sessão, nunca do formulário
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Usuário autenticado não encontrado."));

        // RN03
        if (atividade.getEvento().getStatus() != StatusEvento.PUBLICADO) {
            throw new RegraNegocioException("Só é possível se inscrever em atividades de eventos publicados.");
        }
        // RN04
        if (inscricaoRepository.existsByUsuarioAndAtividade(usuario, atividade)) {
            throw new RegraNegocioException("Você já está inscrito nesta atividade.");
        }
        // RN05
        if (inscricaoRepository.countByAtividade(atividade) >= atividade.getVagas()) {
            throw new RegraNegocioException("As vagas desta atividade estão esgotadas.");
        }

        Inscricao inscricao = new Inscricao();
        inscricao.setUsuario(usuario);
        inscricao.setAtividade(atividade);
        inscricao.setDataHora(LocalDateTime.now());
        inscricao.setPresente(false);
        return inscricaoRepository.save(inscricao);
    }

    @Transactional
    public void cancelar(Long inscricaoId, String email) {
        Inscricao inscricao = inscricaoRepository.findById(inscricaoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Inscrição não encontrada"));

        // RS06: só o dono da inscrição pode cancelar (senão, 403)
        if (!inscricao.getUsuario().getEmail().equals(email)) {
            throw new AccessDeniedException("Você não tem permissão para cancelar esta inscrição.");
        }

        // RN06
        Atividade atividade = inscricao.getAtividade();
        if (!LocalDateTime.now().isBefore(atividade.getInicio())) {
            throw new RegraNegocioException("O cancelamento só é permitido antes do início da atividade.");
        }

        atividade.getInscricoes().remove(inscricao);
        inscricaoRepository.delete(inscricao);
    }

    // RF13: só as inscrições do usuário logado
    public List<Inscricao> listarDoUsuario(String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Usuário autenticado não encontrado."));
        return inscricaoRepository.findByUsuarioOrderByDataHoraDesc(usuario);
    }
}