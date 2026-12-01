package br.edu.ifce.eventif.controller;

import br.edu.ifce.eventif.exception.RegraNegocioException;
import br.edu.ifce.eventif.service.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/usuarios")
public class AdminUsuarioController {

    private final UsuarioService usuarioService;

    public AdminUsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("usuarios", usuarioService.listarTodos());
        return "admin/usuarios";
    }

    @PostMapping("/{id}/conceder-organizador")
    public String conceder(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            usuarioService.concederOrganizador(id);
            redirect.addFlashAttribute("sucesso", "Perfil de organizador concedido.");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/admin/usuarios";
    }

    @PostMapping("/{id}/retirar-organizador")
    public String retirar(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            usuarioService.retirarOrganizador(id);
            redirect.addFlashAttribute("sucesso", "Perfil de organizador retirado.");
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/admin/usuarios";
    }
}