package br.com.clinicarest.service;

import br.com.clinicarest.model.Usuario;
import br.com.clinicarest.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LoginService {

    private final UsuarioRepository usuarioRepository;

    public LoginService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public Usuario autenticar(String login, String senha) {

        if (login == null || login.isBlank()) {
            throw new RuntimeException("Informe o login.");
        }

        if (senha == null || senha.isBlank()) {
            throw new RuntimeException("Informe a senha.");
        }

        Usuario usuario = usuarioRepository.findByLogin(login)
                .orElseThrow(()
                        -> new RuntimeException("Login ou senha inválidos."));

        if (!usuario.getSenha().equals(senha)) {
            throw new RuntimeException("Login ou senha inválidos.");
        }

        return usuario;
    }
}
