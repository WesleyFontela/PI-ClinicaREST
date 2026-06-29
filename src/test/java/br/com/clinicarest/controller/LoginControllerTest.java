package br.com.clinicarest.controller;

import br.com.clinicarest.dto.LoginRequest;
import br.com.clinicarest.enums.Perfil;
import br.com.clinicarest.model.Usuario;
import br.com.clinicarest.service.LoginService;
import org.junit.Test;
import static org.junit.Assert.*;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@RunWith(MockitoJUnitRunner.class)
public class LoginControllerTest {

    @Mock
    private LoginService loginService;

    @InjectMocks
    private LoginController controller;

    @Test
    public void deveRetornar200QuandoLoginForValido() {

        Usuario usuario = new Usuario();

        usuario.setId(1);
        usuario.setLogin("admin");
        usuario.setPerfil(Perfil.ADMIN);

        Mockito.when(loginService.autenticar("admin", "123"))
                .thenReturn(usuario);

        LoginRequest req = new LoginRequest();

        req.setLogin("admin");
        req.setSenha("123");

        ResponseEntity<?> resposta = controller.login(req);

        assertEquals(HttpStatus.OK, resposta.getStatusCode());

    }

}
