package br.edu.ifce.eventif.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TesteAcessoController {

    @GetMapping("/organizador/painel")
    public String organizador() { return "Área do ORGANIZADOR"; }

    @GetMapping("/admin/painel")
    public String admin() { return "Área do ADMIN"; }

    @GetMapping("/participante/painel")
    public String participante() { return "Área do PARTICIPANTE"; }
}