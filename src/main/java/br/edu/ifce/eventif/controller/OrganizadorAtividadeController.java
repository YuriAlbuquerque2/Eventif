package br.edu.ifce.eventif.controller;

import br.edu.ifce.eventif.dto.AtividadeForm;
import br.edu.ifce.eventif.exception.RegraNegocioException;
import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.model.TipoAtividade;
import br.edu.ifce.eventif.service.AtividadeService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/organizador/eventos/{eventoId}/atividades")
public class OrganizadorAtividadeController {

    private static final String VIEW_FORM = "organizador/atividade-form";

    private final AtividadeService atividadeService;

    public OrganizadorAtividadeController(AtividadeService atividadeService) {
        this.atividadeService = atividadeService;
    }

    @GetMapping
    public String listar(@PathVariable Long eventoId, Principal principal, Model model) {
        model.addAttribute("evento", atividadeService.buscarEvento(eventoId, principal.getName()));
        model.addAttribute("atividades", atividadeService.listar(eventoId, principal.getName()));
        return "organizador/atividades";
    }

    @GetMapping("/nova")
    public String nova(@PathVariable Long eventoId, Principal principal,
                       Model model, RedirectAttributes redirect) {
        try {
            Evento evento = atividadeService.buscarEventoEditavel(eventoId, principal.getName());
            prepararForm(model, evento, null);
            model.addAttribute("form", new AtividadeForm());
            return VIEW_FORM;
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
            return redirecionarLista(eventoId);
        }
    }

    @PostMapping
    public String criar(@PathVariable Long eventoId,
                        @Valid @ModelAttribute("form") AtividadeForm form, BindingResult result,
                        Principal principal, Model model, RedirectAttributes redirect) {
        Evento evento = atividadeService.buscarEvento(eventoId, principal.getName());
        if (!result.hasErrors()) {
            try {
                atividadeService.criar(eventoId, form, principal.getName());
                redirect.addFlashAttribute("sucesso", "Atividade criada com sucesso.");
                return redirecionarLista(eventoId);
            } catch (RegraNegocioException e) {
                result.reject("regra.negocio", e.getMessage());
            }
        }
        prepararForm(model, evento, null);
        return VIEW_FORM;
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long eventoId, @PathVariable Long id,
                         Principal principal, Model model, RedirectAttributes redirect) {
        try {
            Atividade atividade = atividadeService.buscarParaEdicao(eventoId, id, principal.getName());
            prepararForm(model, atividade.getEvento(), id);
            model.addAttribute("form", AtividadeForm.de(atividade));
            return VIEW_FORM;
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
            return redirecionarLista(eventoId);
        }
    }

    @PostMapping("/{id}")
    public String atualizar(@PathVariable Long eventoId, @PathVariable Long id,
                            @Valid @ModelAttribute("form") AtividadeForm form, BindingResult result,
                            Principal principal, Model model, RedirectAttributes redirect) {
        Evento evento = atividadeService.buscarEvento(eventoId, principal.getName());
        if (!result.hasErrors()) {
            try {
                atividadeService.atualizar(eventoId, id, form, principal.getName());
                redirect.addFlashAttribute("sucesso", "Atividade atualizada com sucesso.");
                return redirecionarLista(eventoId);
            } catch (RegraNegocioException e) {
                result.reject("regra.negocio", e.getMessage());
            }
        }
        prepararForm(model, evento, id);
        return VIEW_FORM;
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long eventoId, @PathVariable Long id,
                          Principal principal, RedirectAttributes redirect) {
        try {
            atividadeService.excluir(eventoId, id, principal.getName());
            redirect.addFlashAttribute("sucesso", "Atividade excluída.");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return redirecionarLista(eventoId);
    }

    private void prepararForm(Model model, Evento evento, Long atividadeId) {
        model.addAttribute("evento", evento);
        model.addAttribute("atividadeId", atividadeId);
        model.addAttribute("tipos", TipoAtividade.values());
    }

    private String redirecionarLista(Long eventoId) {
        return "redirect:/organizador/eventos/" + eventoId + "/atividades";
    }
}