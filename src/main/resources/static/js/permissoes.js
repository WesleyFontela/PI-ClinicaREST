function aplicarPermissoes() {

    const usuario = Auth.usuario();

    if (!usuario) {
        window.location.href = "index.html";
        return;
    }

    const perfil = usuario.perfil;
    const pagina = window.location.pathname.split("/").pop();

    // Estado padrão
    $(".menu-pacientes").show();
    $(".menu-medicos").show();
    $(".menu-consultas").show();
    $(".menu-relatorios").show();

    $(".form-paciente").show();
    $(".form-medico").show();
    $(".form-consulta").show();
    $(".status-consulta").show();

    $(".btn-editar").show();
    $(".btn-excluir").show();
    $(".btn-status").show();

    switch (perfil) {

        case "ADMIN":
            // acesso total
            break;

        case "RECEPCIONISTA":

            // pode acessar todas as telas
            // não exclui registros
            $(".btn-excluir").hide();            

            // status é definido automaticamente pelo backend
            $(".status-consulta").hide();

            break;

        case "MEDICO":

            // médico só pode acessar relatórios
            if (pagina !== "relatorios.html") {
                window.location.href = "relatorios.html";
                return;
            }

            // esconde menus
            $(".menu-pacientes").hide();
            $(".menu-medicos").hide();
            $(".menu-consultas").hide();

            // não utiliza formulários de cadastro
            $(".form-paciente").hide();
            $(".form-medico").hide();
            $(".form-consulta").hide();

            // não edita nem exclui registros
            $(".btn-editar").hide();
            $(".btn-excluir").hide();

            // mantém apenas alteração de status
            $(".btn-status").show();

            break;

        default:
            Auth.logout();
            return;
    }

}