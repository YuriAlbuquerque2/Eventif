package br.edu.ifce.eventif.repository;

import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.Inscricao;
import br.edu.ifce.eventif.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import br.edu.ifce.eventif.model.Evento;

public interface InscricaoRepository extends JpaRepository<Inscricao, Long> {
    List<Inscricao> findByUsuarioOrderByDataHoraDesc(Usuario usuario);
    List<Inscricao> findByAtividade(Atividade atividade);
    boolean existsByUsuarioAndAtividade(Usuario usuario, Atividade atividade);
    long countByAtividade(Atividade atividade);
    boolean existsByUsuarioEmailAndAtividade(String email, Atividade atividade);
    List<Inscricao> findByAtividadeOrderByUsuarioNomeAsc(Atividade atividade);
    List<Inscricao> findByUsuarioEmailAndAtividadeEventoAndPresenteTrueOrderByAtividadeInicio(String email, Evento evento);
}