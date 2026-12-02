package br.edu.ifce.eventif.repository;

import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.model.StatusEvento;
import br.edu.ifce.eventif.model.Usuario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EventoRepository extends JpaRepository<Evento, Long> {
    List<Evento> findByStatus(StatusEvento status);                       // consulta derivada (RT02)
    Page<Evento> findByStatus(StatusEvento status, Pageable pageable);    // consulta paginada (RT02)
    Page<Evento> findByStatusAndCategoriaId(StatusEvento status, Long categoriaId, Pageable pageable);
    List<Evento> findByOrganizador(Usuario organizador);
    boolean existsByCategoriaId(Long categoriaId);
    List<Evento> findByOrganizadorOrderByDataInicioDesc(Usuario organizador);
}