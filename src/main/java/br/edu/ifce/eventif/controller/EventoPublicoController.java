package br.edu.ifce.eventif.controller;

import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.service.CatalogoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.security.Principal;

@Controller
public class EventoPublicoController {

    private final CatalogoService catalogoService;

    public EventoPublicoController(CatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    @GetMapping("/eventos/{id}")
    public String detalhes(@PathVariable Long id, Principal principal, Model model) {
        Evento evento = catalogoService.buscarPublicado(id);
        String email = (principal != null) ? principal.getName() : null; // visitante: null
        model.addAttribute("evento", evento);
        model.addAttribute("atividades", catalogoService.detalharAtividades(evento, email));
        return "eventos/detalhe";
    }
}