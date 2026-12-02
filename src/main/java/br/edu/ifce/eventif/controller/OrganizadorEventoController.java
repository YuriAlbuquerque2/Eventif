package br.edu.ifce.eventif.controller;

import br.edu.ifce.eventif.dto.EventoForm;
import br.edu.ifce.eventif.exception.RegraNegocioException;
import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.service.CategoriaService;
import br.edu.ifce.eventif.service.EventoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/organizador/eventos")
public class OrganizadorEventoController {

    private static final String VIEW_FORM = "organizador/evento-form";
    private static final String REDIRECT_LISTA = "redirect:/organizador/eventos";

    private final EventoService eventoService;
    private final CategoriaService categoriaService;

    public OrganizadorEventoController(EventoService eventoService, CategoriaService categoriaService) {
        this.eventoService = eventoService;
        this.categoriaService = categoriaService;
    }

    @GetMapping
    public String listar(Principal principal, Model model) {
        model.addAttribute("eventos", eventoService.listarDoOrganizador(principal.getName()));
        return "organizador/eventos";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("form", new EventoForm());
        model.addAttribute("categorias", categoriaService.listar());
        return VIEW_FORM;
    }

    @PostMapping
    public String criar(@Valid @ModelAttribute("form") EventoForm form, BindingResult result,
                        Principal principal, Model model, RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                eventoService.criar(form, principal.getName());
                redirect.addFlashAttribute("sucesso",
                        "Evento criado como rascunho. Adicione atividades e publique quando estiver pronto.");
                return REDIRECT_LISTA;
            } catch (RegraNegocioException e) {
                result.reject("regra.negocio", e.getMessage());
            }
        }
        model.addAttribute("categorias", categoriaService.listar());
        return VIEW_FORM;
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Principal principal,
                         Model model, RedirectAttributes redirect) {
        try {
            Evento evento = eventoService.buscarParaEdicao(id, principal.getName());
            model.addAttribute("form", EventoForm.de(evento));
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
            return REDIRECT_LISTA;
        }
        model.addAttribute("eventoId", id);
        model.addAttribute("categorias", categoriaService.listar());
        return VIEW_FORM;
    }

    @PostMapping("/{id}")
    public String atualizar(@PathVariable Long id,
                            @Valid @ModelAttribute("form") EventoForm form, BindingResult result,
                            Principal principal, Model model, RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                eventoService.atualizar(id, form, principal.getName());
                redirect.addFlashAttribute("sucesso", "Evento atualizado com sucesso.");
                return REDIRECT_LISTA;
            } catch (RegraNegocioException e) {
                result.reject("regra.negocio", e.getMessage());
            }
        }
        model.addAttribute("eventoId", id);
        model.addAttribute("categorias", categoriaService.listar());
        return VIEW_FORM;
    }

    @PostMapping("/{id}/publicar")
    public String publicar(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        try {
            eventoService.publicar(id, principal.getName());
            redirect.addFlashAttribute("sucesso", "Evento publicado! Agora ele aparece na página inicial.");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return REDIRECT_LISTA;
    }

    @PostMapping("/{id}/encerrar")
    public String encerrar(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        try {
            eventoService.encerrar(id, principal.getName());
            redirect.addFlashAttribute("sucesso", "Evento encerrado.");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return REDIRECT_LISTA;
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        try {
            eventoService.excluir(id, principal.getName());
            redirect.addFlashAttribute("sucesso", "Evento excluído.");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return REDIRECT_LISTA;
    }
}