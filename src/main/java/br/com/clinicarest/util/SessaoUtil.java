package br.com.clinicarest.util;

import br.com.clinicarest.model.Usuario;
import jakarta.servlet.http.HttpSession;

public class SessaoUtil {

    public static Usuario usuarioLogado(HttpSession session) {

        return (Usuario) session.getAttribute("usuario");
    }

    public static boolean isAdmin(HttpSession session) {

        Usuario u = usuarioLogado(session);

        return u != null && "ADMIN".equals(u.getPerfil());
    }

    public static boolean isRecepcionista(HttpSession session) {

        Usuario u = usuarioLogado(session);

        return u != null && "RECEPCIONISTA".equals(u.getPerfil());
    }

    public static boolean isMedico(HttpSession session) {

        Usuario u = usuarioLogado(session);

        return u != null && "MEDICO".equals(u.getPerfil());
    }
}
