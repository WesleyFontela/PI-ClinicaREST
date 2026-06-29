package br.com.clinicarest.controller;

import br.com.clinicarest.dto.LoginRequest;
import br.com.clinicarest.dto.LoginResponse;
import br.com.clinicarest.model.Usuario;
import br.com.clinicarest.service.LoginService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class LoginController {

    private final LoginService loginService;

    public LoginController(LoginService loginService) {
        this.loginService = loginService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request) {

        Usuario usuario = loginService.autenticar(
                request.getLogin(),
                request.getSenha());

        LoginResponse response = new LoginResponse(
                usuario.getId(),
                usuario.getLogin(),
                usuario.getPerfil()
        );

        return ResponseEntity.ok(response);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<String> tratarErro(RuntimeException ex) {
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(ex.getMessage());
    }
}
