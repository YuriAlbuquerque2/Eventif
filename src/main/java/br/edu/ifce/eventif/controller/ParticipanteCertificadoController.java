package br.edu.ifce.eventif.controller;

import br.edu.ifce.eventif.exception.RegraNegocioException;
import br.edu.ifce.eventif.service.CertificadoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/participante/certificados")
public class ParticipanteCertificadoController {

    private final CertificadoService certificadoService;

    public ParticipanteCertificadoController(CertificadoService certificadoService) {
        this.certificadoService = certificadoService;
    }

    @GetMapping("/{eventoId}")
    public String certificado(@PathVariable Long eventoId, Principal principal,
                              Model model, RedirectAttributes redirect) {
        try {
            model.addAttribute("cert", certificadoService.gerar(eventoId, principal.getName()));
            return "participante/certificado";
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
            return "redirect:/participante/inscricoes";
        }
    }
}