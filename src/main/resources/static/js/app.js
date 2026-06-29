$(function () {

    if (!Auth.logado()) {

        window.location = "index.html";

        return;

    }

    aplicarPermissoes();

    if ($("#listaPacientes").length) {

        carregarPacientes();

    }

    if ($("#listaMedicos").length) {

        carregarMedicos();

    }

    if ($("#listaConsultas").length) {

        carregarConsultas();

    }

    if ($("#relatorioTabela").length) {

        iniciarRelatorios();

    }

    $("#btnSair").click(function () {

        Auth.logout();

    });

});