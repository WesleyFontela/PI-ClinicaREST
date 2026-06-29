const Auth = {

    salvar(usuario) {
        sessionStorage.setItem("clinic_user", JSON.stringify(usuario));
    },

    usuario() {
        const json = sessionStorage.getItem("clinic_user");
        return json ? JSON.parse(json) : null;
    },

    remover() {
        sessionStorage.removeItem("clinic_user");
    },

    logado() {
        return this.usuario() !== null;
    },

    perfil() {
        const usuario = this.usuario();
        return usuario ? usuario.perfil : "";
    },

    isAdmin() {
        return this.perfil() === "ADMIN";
    },

    isRecepcionista() {
        return this.perfil() === "RECEPCIONISTA";
    },

    isMedico() {
        return this.perfil() === "MEDICO";
    },

    logout() {
        this.remover();
        window.location.href = "index.html";
    }

};