package br.com.clinicarest.dto;

import br.com.clinicarest.enums.Perfil;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class LoginResponse {

    private Integer id;
    private String login;
    private Perfil perfil;

    public LoginResponse(Integer id, String login, Perfil perfil) {
        this.id = id;
        this.login = login;
        this.perfil = perfil;
    }
}
