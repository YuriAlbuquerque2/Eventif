package br.edu.ifce.eventif.controller;

import br.edu.ifce.eventif.exception.RegraNegocioException;
import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.service.AtividadeService;
import br.edu.ifce.eventif.service.PresencaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/organizador/eventos/{eventoId}/atividades/{atividadeId}/inscritos")
public class OrganizadorPresencaController {

    private final AtividadeService atividadeService;
    private final PresencaService presencaService;

    public OrganizadorPresencaController(AtividadeService atividadeService, PresencaService presencaService) {
        this.atividadeService = atividadeService;
        this.presencaService = presencaService;
    }

    @GetMapping
    public String listar(@PathVariable Long eventoId, @PathVariable Long atividadeId,
                         Principal principal, Model model) {
        Atividade atividade = atividadeService.buscar(eventoId, atividadeId, principal.getName());
        model.addAttribute("atividade", atividade);
        model.addAttribute("evento", atividade.getEvento());
        model.addAttribute("inscricoes", presencaService.listarInscritos(atividade));
        return "organizador/inscritos";
    }

    @PostMapping
    public String salvar(@PathVariable Long eventoId, @PathVariable Long atividadeId,
                         @RequestParam(name = "presentes", required = false) List<Long> presentes,
                         Principal principal, RedirectAttributes redirect) {
        try {
            presencaService.registrarPresenca(eventoId, atividadeId,
                    presentes == null ? List.of() : presentes, principal.getName());
            redirect.addFlashAttribute("sucesso", "Presença registrada com sucesso.");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/organizador/eventos/" + eventoId + "/atividades/" + atividadeId + "/inscritos";
    }
}