package br.edu.ifce.eventif.service;

import br.edu.ifce.eventif.dto.EventoForm;
import br.edu.ifce.eventif.exception.RegraNegocioException;
import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.model.StatusEvento;
import br.edu.ifce.eventif.model.Usuario;
import br.edu.ifce.eventif.repository.CategoriaRepository;
import br.edu.ifce.eventif.repository.EventoRepository;
import br.edu.ifce.eventif.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class EventoService {

    private final EventoRepository eventoRepository;
    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;

    public EventoService(EventoRepository eventoRepository,
                         UsuarioRepository usuarioRepository,
                         CategoriaRepository categoriaRepository) {
        this.eventoRepository = eventoRepository;
        this.usuarioRepository = usuarioRepository;
        this.categoriaRepository = categoriaRepository;
    }

    public List<Evento> listarDoOrganizador(String email) {
        return eventoRepository.findByOrganizadorOrderByDataInicioDesc(buscarUsuario(email));
    }

    // RS05: só o dono acessa o evento; outro usuário recebe 403
    public Evento buscarDoOrganizador(Long id, String email) {
        Evento evento = eventoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Evento não encontrado"));
        if (!evento.getOrganizador().getEmail().equals(email)) {
            throw new AccessDeniedException("Você não tem permissão para acessar este evento.");
        }
        return evento;
    }

    public Evento buscarParaEdicao(Long id, String email) {
        Evento evento = buscarDoOrganizador(id, email);
        if (evento.getStatus() == StatusEvento.ENCERRADO) {
            throw new RegraNegocioException("Eventos encerrados não podem ser editados.");
        }
        return evento;
    }

    @Transactional
    public Evento criar(EventoForm form, String email) {
        validarPeriodo(form);
        Evento evento = new Evento();
        preencher(evento, form);
        evento.setOrganizador(buscarUsuario(email));
        evento.setStatus(StatusEvento.RASCUNHO); // RF05: nasce em rascunho
        return eventoRepository.save(evento);
    }

    @Transactional
    public Evento atualizar(Long id, EventoForm form, String email) {
        Evento evento = buscarParaEdicao(id, email);
        validarPeriodo(form);

        // RN02: as atividades já cadastradas precisam continuar dentro do período do evento
        for (Atividade a : evento.getAtividades()) {
            if (a.getInicio().toLocalDate().isBefore(form.getDataInicio())
                    || a.getFim().toLocalDate().isAfter(form.getDataFim())) {
                throw new RegraNegocioException("O novo período deixaria a atividade \""
                        + a.getTitulo() + "\" fora das datas do evento.");
            }
        }
        preencher(evento, form);
        return eventoRepository.save(evento);
    }

    // RF06
    @Transactional
    public void publicar(Long id, String email) {
        Evento evento = buscarDoOrganizador(id, email);
        if (evento.getStatus() != StatusEvento.RASCUNHO) {
            throw new RegraNegocioException("Só é possível publicar eventos em rascunho.");
        }
        evento.setStatus(StatusEvento.PUBLICADO);
        eventoRepository.save(evento);
    }

    @Transactional
    public void encerrar(Long id, String email) {
        Evento evento = buscarDoOrganizador(id, email);
        if (evento.getStatus() != StatusEvento.PUBLICADO) {
            throw new RegraNegocioException("Só é possível encerrar eventos publicados.");
        }
        evento.setStatus(StatusEvento.ENCERRADO);
        eventoRepository.save(evento);
    }

    @Transactional
    public void excluir(Long id, String email) {
        Evento evento = buscarDoOrganizador(id, email);
        if (evento.getStatus() != StatusEvento.RASCUNHO) {
            throw new RegraNegocioException("Só é possível excluir eventos em rascunho.");
        }
        eventoRepository.delete(evento);
    }

    // RN02: dataFim >= dataInicio
    private void validarPeriodo(EventoForm form) {
        if (form.getDataFim().isBefore(form.getDataInicio())) {
            throw new RegraNegocioException("A data de fim não pode ser anterior à data de início.");
        }
    }

    private void preencher(Evento evento, EventoForm form) {
        evento.setTitulo(form.getTitulo().trim());
        evento.setDescricao(form.getDescricao());
        evento.setLocal(form.getLocal().trim());
        evento.setDataInicio(form.getDataInicio());
        evento.setDataFim(form.getDataFim());
        evento.setCategoria(categoriaRepository.findById(form.getCategoriaId())
                .orElseThrow(() -> new RegraNegocioException("Categoria inválida.")));
    }

    private Usuario buscarUsuario(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Usuário autenticado não encontrado."));
    }
}