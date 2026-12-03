package br.edu.ifce.eventif.controller;

import br.edu.ifce.eventif.exception.RegraNegocioException;
import br.edu.ifce.eventif.service.InscricaoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/participante")
public class ParticipanteInscricaoController {

    private final InscricaoService inscricaoService;

    public ParticipanteInscricaoController(InscricaoService inscricaoService) {
        this.inscricaoService = inscricaoService;
    }

    @GetMapping("/inscricoes")
    public String minhasInscricoes(Principal principal, Model model) {
        model.addAttribute("inscricoes", inscricaoService.listarDoUsuario(principal.getName()));
        return "participante/inscricoes";
    }

    @PostMapping("/atividades/{atividadeId}/inscrever")
    public String inscrever(@PathVariable Long atividadeId, Principal principal,
                            RedirectAttributes redirect) {
        Long eventoId = inscricaoService.eventoIdDaAtividade(atividadeId);
        try {
            inscricaoService.inscrever(atividadeId, principal.getName());
            redirect.addFlashAttribute("sucesso", "Inscrição realizada com sucesso!");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/eventos/" + eventoId;
    }

    @PostMapping("/inscricoes/{id}/cancelar")
    public String cancelar(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        try {
            inscricaoService.cancelar(id, principal.getName());
            redirect.addFlashAttribute("sucesso", "Inscrição cancelada.");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/participante/inscricoes";
    }
}