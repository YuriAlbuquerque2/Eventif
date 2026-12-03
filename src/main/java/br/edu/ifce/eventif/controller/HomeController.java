package br.edu.ifce.eventif.controller;

import br.edu.ifce.eventif.service.CategoriaService;
import br.edu.ifce.eventif.service.CatalogoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class HomeController {

    private final CatalogoService catalogoService;
    private final CategoriaService categoriaService;

    public HomeController(CatalogoService catalogoService, CategoriaService categoriaService) {
        this.catalogoService = catalogoService;
        this.categoriaService = categoriaService;
    }

    @GetMapping("/")
    public String home(@RequestParam(required = false) Long categoria,
                       @RequestParam(defaultValue = "0") int pagina,
                       Model model) {
        model.addAttribute("eventos", catalogoService.listarPublicados(categoria, pagina));
        model.addAttribute("categorias", categoriaService.listar());
        model.addAttribute("categoriaSelecionada", categoria);
        return "index";
    }
}