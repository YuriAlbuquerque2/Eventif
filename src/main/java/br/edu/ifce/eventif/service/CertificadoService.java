package br.edu.ifce.eventif.service;

import br.edu.ifce.eventif.dto.CertificadoDados;
import br.edu.ifce.eventif.exception.RegraNegocioException;
import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.model.Inscricao;
import br.edu.ifce.eventif.model.StatusEvento;
import br.edu.ifce.eventif.model.Usuario;
import br.edu.ifce.eventif.repository.EventoRepository;
import br.edu.ifce.eventif.repository.InscricaoRepository;
import br.edu.ifce.eventif.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CertificadoService {

    private final EventoRepository eventoRepository;
    private final InscricaoRepository inscricaoRepository;
    private final UsuarioRepository usuarioRepository;

    public CertificadoService(EventoRepository eventoRepository,
                              InscricaoRepository inscricaoRepository,
                              UsuarioRepository usuarioRepository) {
        this.eventoRepository = eventoRepository;
        this.inscricaoRepository = inscricaoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public CertificadoDados gerar(Long eventoId, String email) {
        Evento evento = eventoRepository.findById(eventoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Evento não encontrado"));

        // RN07: só para evento encerrado
        if (evento.getStatus() != StatusEvento.ENCERRADO) {
            throw new RegraNegocioException("O certificado só está disponível para eventos encerrados.");
        }

        // RN07: e só com presença em pelo menos uma atividade (do usuário da sessão)
        List<Inscricao> presencas = inscricaoRepository
                .findByUsuarioEmailAndAtividadeEventoAndPresenteTrueOrderByAtividadeInicio(email, evento);
        if (presencas.isEmpty()) {
            throw new RegraNegocioException("Você não tem presença registrada em nenhuma atividade deste evento.");
        }

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Usuário autenticado não encontrado."));
        List<Atividade> atividades = presencas.stream().map(Inscricao::getAtividade).toList();
        int total = atividades.stream().mapToInt(Atividade::getCargaHoraria).sum();

        return new CertificadoDados(usuario.getNome(), evento, atividades, total);
    }
}