package br.com.clinicarest.service;

import br.com.clinicarest.model.Usuario;
import br.com.clinicarest.repository.UsuarioRepository;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class LoginServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private LoginService loginService;

    @Test(expected = RuntimeException.class)
    public void deveLancarErroQuandoLoginForNulo() {

        loginService.autenticar(null, "123");

    }

    @Test(expected = RuntimeException.class)
    public void deveLancarErroQuandoSenhaForNula() {

        loginService.autenticar("admin", null);

    }

    @Test(expected = RuntimeException.class)
    public void deveLancarErroQuandoUsuarioNaoExiste() {

        Mockito.when(usuarioRepository.findByLogin("teste"))
                .thenReturn(Optional.empty());

        loginService.autenticar("teste", "123");

    }

    @Test(expected = RuntimeException.class)
    public void deveLancarErroQuandoSenhaIncorreta() {

        Usuario usuario = new Usuario();
        usuario.setLogin("admin");
        usuario.setSenha("123");

        Mockito.when(usuarioRepository.findByLogin("admin"))
                .thenReturn(Optional.of(usuario));

        loginService.autenticar("admin", "999");

    }

    @Test
    public void deveAutenticarUsuario() {

        Usuario usuario = new Usuario();

        usuario.setLogin("admin");
        usuario.setSenha("123");

        Mockito.when(usuarioRepository.findByLogin("admin"))
                .thenReturn(Optional.of(usuario));

        Usuario resultado = loginService.autenticar("admin", "123");

        assertNotNull(resultado);

    }

}
