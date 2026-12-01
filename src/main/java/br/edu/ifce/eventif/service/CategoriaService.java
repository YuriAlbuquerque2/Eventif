package br.edu.ifce.eventif.service;

import br.edu.ifce.eventif.exception.RegraNegocioException;
import br.edu.ifce.eventif.model.Categoria;
import br.edu.ifce.eventif.repository.CategoriaRepository;
import br.edu.ifce.eventif.repository.EventoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final EventoRepository eventoRepository;

    public CategoriaService(CategoriaRepository categoriaRepository,
                            EventoRepository eventoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.eventoRepository = eventoRepository;
    }

    public List<Categoria> listar() {
        return categoriaRepository.findAll(Sort.by("nome"));
    }

    public Categoria buscar(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Categoria não encontrada."));
    }

    public void salvar(Categoria form) {
        Categoria categoria = (form.getId() == null) ? new Categoria() : buscar(form.getId());
        categoria.setNome(form.getNome().trim());
        categoriaRepository.save(categoria);
    }

    public void excluir(Long id) {
        Categoria categoria = buscar(id);
        if (eventoRepository.existsByCategoriaId(id)) {
            throw new RegraNegocioException("Não é possível excluir: existem eventos nesta categoria.");
        }
        categoriaRepository.delete(categoria);
    }
}