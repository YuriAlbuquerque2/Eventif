package br.edu.ifce.eventif.config;

import br.edu.ifce.eventif.model.*;
import br.edu.ifce.eventif.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class DataLoader implements CommandLineRunner {

    private final PerfilRepository perfilRepository;
    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final EventoRepository eventoRepository;
    private final PasswordEncoder passwordEncoder;

    public DataLoader(PerfilRepository perfilRepository,
                      UsuarioRepository usuarioRepository,
                      CategoriaRepository categoriaRepository,
                      EventoRepository eventoRepository,
                      PasswordEncoder passwordEncoder) {
        this.perfilRepository = perfilRepository;
        this.usuarioRepository = usuarioRepository;
        this.categoriaRepository = categoriaRepository;
        this.eventoRepository = eventoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        // Perfis
        Perfil participante = criarPerfil("ROLE_PARTICIPANTE");
        Perfil organizadorPerfil = criarPerfil("ROLE_ORGANIZADOR");
        Perfil admin = criarPerfil("ROLE_ADMIN");

        // Um usuário de cada perfil
        criarUsuario("Administrador", "admin@eventif.com", "admin123", admin);
        Usuario organizador = criarUsuario("Organizador Teste", "organizador@eventif.com", "org123", organizadorPerfil);
        criarUsuario("Participante Teste", "participante@eventif.com", "part123", participante);

        // Categorias e eventos (só na primeira execução)
        if (eventoRepository.count() == 0) {
            Categoria computacao = criarCategoria("Computação");
            Categoria engenharia = criarCategoria("Engenharia");

            // Evento 1
            LocalDate inicio1 = LocalDate.now().plusDays(7);
            Evento semana = criarEvento("Semana de Computação IFCE",
                    "Palestras, minicursos e oficinas sobre desenvolvimento de software.",
                    "Auditório Central - IFCE Maracanaú",
                    inicio1, inicio1.plusDays(2), computacao, organizador);
            semana.getAtividades().add(criarAtividade(semana, "Abertura: o futuro do desenvolvimento web",
                    TipoAtividade.PALESTRA, "Profa. Ana Souza", inicio1.atTime(19, 0), 2, 30));
            semana.getAtividades().add(criarAtividade(semana, "Minicurso de Spring Boot",
                    TipoAtividade.MINICURSO, "Prof. Carlos Lima", inicio1.plusDays(1).atTime(14, 0), 4, 20));
            semana.getAtividades().add(criarAtividade(semana, "Oficina de Git e GitHub",
                    TipoAtividade.OFICINA, "Marina Costa", inicio1.plusDays(2).atTime(9, 0), 3, 2));
            eventoRepository.save(semana);

            // Evento 2
            LocalDate inicio2 = LocalDate.now().plusDays(20);
            Evento jornada = criarEvento("Jornada de Engenharia",
                    "Jornada com temas de sustentabilidade e prototipagem.",
                    "Bloco de Engenharia - IFCE Maracanaú",
                    inicio2, inicio2.plusDays(1), engenharia, organizador);
            jornada.getAtividades().add(criarAtividade(jornada, "Sustentabilidade na engenharia moderna",
                    TipoAtividade.PALESTRA, "Prof. Ricardo Alves", inicio2.atTime(18, 0), 2, 40));
            jornada.getAtividades().add(criarAtividade(jornada, "Oficina de Arduino",
                    TipoAtividade.OFICINA, "Julia Mendes", inicio2.plusDays(1).atTime(9, 0), 4, 15));
            eventoRepository.save(jornada);
        }
    }

    private Perfil criarPerfil(String nome) {
        return perfilRepository.findByNome(nome).orElseGet(() -> {
            Perfil p = new Perfil();
            p.setNome(nome);
            return perfilRepository.save(p);
        });
    }

    private Usuario criarUsuario(String nome, String email, String senha, Perfil perfil) {
        return usuarioRepository.findByEmail(email).orElseGet(() -> {
            Usuario u = new Usuario();
            u.setNome(nome);
            u.setEmail(email);
            u.setSenha(passwordEncoder.encode(senha));
            u.setAtivo(true);
            u.getPerfis().add(perfil);
            return usuarioRepository.save(u);
        });
    }

    private Categoria criarCategoria(String nome) {
        Categoria c = new Categoria();
        c.setNome(nome);
        return categoriaRepository.save(c);
    }

    private Evento criarEvento(String titulo, String descricao, String local,
                               LocalDate inicio, LocalDate fim,
                               Categoria categoria, Usuario organizador) {
        Evento e = new Evento();
        e.setTitulo(titulo);
        e.setDescricao(descricao);
        e.setLocal(local);
        e.setDataInicio(inicio);
        e.setDataFim(fim);
        e.setStatus(StatusEvento.PUBLICADO);
        e.setCategoria(categoria);
        e.setOrganizador(organizador);
        return e;
    }

    private Atividade criarAtividade(Evento evento, String titulo, TipoAtividade tipo,
                                     String ministrante, LocalDateTime inicio,
                                     int cargaHoraria, int vagas) {
        Atividade a = new Atividade();
        a.setTitulo(titulo);
        a.setTipo(tipo);
        a.setMinistrante(ministrante);
        a.setInicio(inicio);
        a.setFim(inicio.plusHours(cargaHoraria));
        a.setCargaHoraria(cargaHoraria);
        a.setVagas(vagas);
        a.setEvento(evento);
        return a;
    }
}