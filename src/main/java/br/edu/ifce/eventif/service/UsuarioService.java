package br.edu.ifce.eventif.service;

import br.edu.ifce.eventif.dto.CadastroForm;
import br.edu.ifce.eventif.exception.RegraNegocioException;
import br.edu.ifce.eventif.model.Perfil;
import br.edu.ifce.eventif.model.Usuario;
import br.edu.ifce.eventif.repository.PerfilRepository;
import br.edu.ifce.eventif.repository.UsuarioRepository;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioService {

    private static final String ROLE_PARTICIPANTE = "ROLE_PARTICIPANTE";
    private static final String ROLE_ORGANIZADOR = "ROLE_ORGANIZADOR";
    private static final String ROLE_ADMIN = "ROLE_ADMIN";

    private final UsuarioRepository usuarioRepository;
    private final PerfilRepository perfilRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository,
                          PerfilRepository perfilRepository,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.perfilRepository = perfilRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Usuario cadastrar(CadastroForm form) {
        String email = form.getEmail().trim().toLowerCase();

        // RN01: email único
        if (usuarioRepository.existsByEmail(email)) {
            throw new RegraNegocioException("Já existe uma conta com este email.");
        }

        Usuario usuario = new Usuario();
        usuario.setNome(form.getNome().trim());
        usuario.setEmail(email);
        usuario.setSenha(passwordEncoder.encode(form.getSenha()));
        usuario.setAtivo(true);
        // RF01: toda conta nova recebe ROLE_PARTICIPANTE
        usuario.getPerfis().add(buscarPerfil(ROLE_PARTICIPANTE));
        return usuarioRepository.save(usuario);
    }

    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll(Sort.by("nome"));
    }

    // RF04: o organizador passa a ter ROLE_ORGANIZADOR no lugar de ROLE_PARTICIPANTE
    @Transactional
    public void concederOrganizador(Long id) {
        Usuario usuario = buscar(id);
        validarNaoAdmin(usuario);
        if (usuario.temPerfil(ROLE_ORGANIZADOR)) {
            throw new RegraNegocioException("O usuário já é organizador.");
        }
        trocarPerfil(usuario, ROLE_PARTICIPANTE, ROLE_ORGANIZADOR);
    }

    @Transactional
    public void retirarOrganizador(Long id) {
        Usuario usuario = buscar(id);
        validarNaoAdmin(usuario);
        if (!usuario.temPerfil(ROLE_ORGANIZADOR)) {
            throw new RegraNegocioException("O usuário não é organizador.");
        }
        trocarPerfil(usuario, ROLE_ORGANIZADOR, ROLE_PARTICIPANTE);
    }

    private void trocarPerfil(Usuario usuario, String remover, String adicionar) {
        usuario.getPerfis().removeIf(p -> p.getNome().equals(remover));
        usuario.getPerfis().add(buscarPerfil(adicionar));
        usuarioRepository.save(usuario);
    }

    private void validarNaoAdmin(Usuario usuario) {
        if (usuario.temPerfil(ROLE_ADMIN)) {
            throw new RegraNegocioException("Não é possível alterar os perfis de um administrador.");
        }
    }

    private Usuario buscar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Usuário não encontrado."));
    }

    private Perfil buscarPerfil(String nome) {
        return perfilRepository.findByNome(nome)
                .orElseThrow(() -> new IllegalStateException("Perfil não cadastrado: " + nome));
    }
}