package br.edu.ifce.eventif.repository;

import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.Evento;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AtividadeRepository extends JpaRepository<Atividade, Long> {
    List<Atividade> findByEventoOrderByInicio(Evento evento);
}