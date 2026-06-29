const Relatorios = {

    lista: [],
    relatorioAtual: [],
    pacientes: [],
    medicos: [],

    carregar() {

        const usuario = Auth.usuario();
        const self = this;

        if (usuario.perfil !== "MEDICO") {

            Api.get("/api/pacientes", function (dados) {
                self.pacientes = dados || [];
                self.preencherSelectPacientes();
            });

            Api.get("/api/medicos", function (dados) {
                self.medicos = dados || [];
                self.preencherSelectMedicos();
            });

        }

        Api.get("/api/consultas", function (dados) {
            self.lista = dados || [];
            self.relatorioAtual = self.lista.slice();
            self.montarTabela(self.relatorioAtual);
        });

    },

    preencherSelectPacientes() {
        const $sel = $("#filtroPaciente");
        if (!$sel.length) return;

        const valorAtual = $sel.val();
        $sel.empty().append('<option value="">-- selecione paciente --</option>');

        this.pacientes.forEach(p => {
            $sel.append(`<option value="${p.id}">${p.nome}</option>`);
        });

        if (valorAtual) $sel.val(valorAtual);
    },

    preencherSelectMedicos() {
        const $sel = $("#filtroMedico");
        if (!$sel.length) return;

        const valorAtual = $sel.val();
        $sel.empty().append('<option value="">-- selecione médico --</option>');

        this.medicos.forEach(m => {
            $sel.append(`<option value="${m.id}">${m.nome}</option>`);
        });

        if (valorAtual) $sel.val(valorAtual);
    },

    gerar() {
        const tipo = $('input[name="filtro"]:checked').val();
        let resultado = this.lista.slice();

        if (tipo === "paciente") {
            const idPac = parseInt($("#filtroPaciente").val() || "0", 10);
            if (idPac) {
                resultado = resultado.filter(c => c.pacienteId === idPac);
            }
        }

        if (tipo === "medico") {
            const idMed = parseInt($("#filtroMedico").val() || "0", 10);
            if (idMed) {
                resultado = resultado.filter(c => c.medicoId === idMed);
            }
        }

        if (tipo === "status") {
            const st = $("#filtroStatus").val();
            if (st) {
                resultado = resultado.filter(c => (c.status || "") === st);
            }
        }

        if (tipo === "periodo") {
            const inicio = $("#dataInicio").val();
            const fim = $("#dataFim").val();

            if (inicio) {
                resultado = resultado.filter(c => {
                    const data = c.dataAgendada;
                    return data && data >= inicio;
                });
            }

            if (fim) {
                resultado = resultado.filter(c => {
                    const data = c.dataAgendada;
                    return data && data <= fim;
                });
            }
        }

        this.relatorioAtual = resultado;
        this.montarTabela(resultado);
    },

    montarTabela(lista) {
        const tbody = $("#relatorioTabela");
        if (!tbody.length) return;

        const consultas = Array.isArray(lista) ? lista : this.relatorioAtual;
        const usuario = Auth.usuario();
        const perfil = usuario ? usuario.perfil : "";

        tbody.empty();

        if (!consultas.length) {
            tbody.append(`
                <tr>
                    <td colspan="7" class="text-center">
                        Nenhuma consulta encontrada.
                    </td>
                </tr>
            `);
            return;
        }

        consultas.forEach(c => {
            const pacienteNome = c.pacienteNome;
            const medicoNome = c.medicoNome;
            const data = c.dataAgendada;
            const hora = String(c.horaAgendada).substring(0, 5);
            const status = c.status;

            let acoes = "";

            if (perfil === "ADMIN") {
                acoes = `
                    <button class="btn btn-primary btn-sm btn-status" onclick="Relatorios.editarStatus(${c.id})">
                        Editar Status
                    </button>
                    <button class="btn btn-outline-danger btn-sm btn-excluir" onclick="Relatorios.excluir(${c.id})">
                        Remover
                    </button>
                `;
            } else if (perfil === "RECEPCIONISTA") {
                acoes = `
                    <button class="btn btn-primary btn-sm btn-status" onclick="Relatorios.editarStatus(${c.id})">
                        Editar Status
                    </button>
                `;
            } else if (perfil === "MEDICO") {
                acoes = `
                    <button class="btn btn-primary btn-sm btn-status" onclick="Relatorios.editarStatus(${c.id})">
                        Editar Status
                    </button>
                `;
            }

            tbody.append(`
                <tr>
                    <td>${c.id ?? ""}</td>
                    <td>${pacienteNome}</td>
                    <td>${medicoNome}</td>
                    <td>${data}</td>
                    <td>${hora}</td>
                    <td>${status}</td>
                    <td>${acoes}</td>
                </tr>
            `);
        });

        aplicarPermissoes();
    },

    editarStatus(id) {
        const usuario = Auth.usuario();
        if (!usuario) return;

        const consulta = this.lista.find(c => c.id === id);
        if (!consulta) return;

        const novo = prompt(
            "Informe o novo status (AGENDADA, REALIZADA, CANCELADA):",
            consulta.status || "AGENDADA"
        );

        if (!novo) return;

        const statusUpper = novo.trim().toUpperCase();

        if (!["AGENDADA", "REALIZADA", "CANCELADA"].includes(statusUpper)) {
            alert("Status inválido.");
            return;
        }

        const payload = {
            pacienteId: consulta.pacienteId,
            medicoId: consulta.medicoId,
            dataAgendada: consulta.dataAgendada,
            horaAgendada: consulta.horaAgendada,
            status: statusUpper
        };

        Api.put("/api/consultas/" + id, payload, () => {
            this.carregar();
        });
    },

    excluir(id) {
        if (!Auth.isAdmin()) {
            alert("Somente o administrador pode excluir consultas.");
            return;
        }

        if (!confirm("Deseja remover esta consulta?")) return;

        Api.delete("/api/consultas/" + id, () => {
            this.carregar();
        });
    },

    pesquisar() {
        const texto = $("#buscarRelatorio").val().toLowerCase();

        $("#relatorioTabela tr").each(function () {
            $(this).toggle($(this).text().toLowerCase().indexOf(texto) > -1);
        });
    },

    inicializar() {
        const usuario = Auth.usuario();
        if (!usuario) {
            window.location = "index.html";
            return;
        }

        if (usuario.perfil === "MEDICO") {
            $("#formRelatorio").closest(".form-card").hide();
        } else {
            $("#formRelatorio").closest(".form-card").show();
        }
    }
};

function iniciarRelatorios() {
    Relatorios.inicializar();
    Relatorios.carregar();
}

$(function () {

    if (!$("#formRelatorio").length) return;

    function atualizarFiltros() {

        const tipo = $('input[name="filtro"]:checked').val();

        $("#filtroPaciente").prop("disabled", tipo !== "paciente");

        $("#filtroMedico").prop("disabled", tipo !== "medico");

        $("#filtroStatus").prop("disabled", tipo !== "status");

        $("#dataInicio").prop("disabled", tipo !== "periodo");

        $("#dataFim").prop("disabled", tipo !== "periodo");

    }

    // Atualiza ao trocar o rádio
    $('input[name="filtro"]').on("change", atualizarFiltros);

    // Estado inicial
    atualizarFiltros();

    $("#btnGerar").on("click", function () {
        Relatorios.gerar();
    });

    $("#buscarRelatorio").on("keyup", function () {
        Relatorios.pesquisar();
    });

    $("#formRelatorio").on("reset", function () {

        setTimeout(() => {

            $("#porPaciente").prop("checked", true);

            $("#filtroPaciente").val("");

            $("#filtroMedico").val("");

            $("#filtroStatus").val("");

            $("#dataInicio").val("");

            $("#dataFim").val("");

            atualizarFiltros();

            Relatorios.relatorioAtual = Relatorios.lista.slice();

            Relatorios.montarTabela(Relatorios.relatorioAtual);

        }, 0);

    });

});