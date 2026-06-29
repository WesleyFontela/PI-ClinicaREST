const Consultas = {

    lista: [],
    pacientes: [],
    medicos: [],
    editando: null,

    carregar() {
        const self = this;

        Api.get("/api/pacientes", function (dados) {
            self.pacientes = dados || [];
            self.preencherSelectPacientes();
        });

        Api.get("/api/medicos", function (dados) {
            self.medicos = dados || [];
            self.preencherSelectMedicos();
        });

        Api.get("/api/consultas", function (dados) {
            self.lista = dados || [];
            self.montarTabela();
        });
    },

    montarTabela() {
        const tbody = $("#listaConsultas");
        if (!tbody.length) return;

        tbody.empty();

        if (this.lista.length === 0) {
            tbody.append(`
                <tr>
                    <td colspan="7" class="text-center">
                        Nenhuma consulta cadastrada.
                    </td>
                </tr>
            `);
            aplicarPermissoes();
            return;
        }

        this.lista.forEach(c => {
            const pacienteNome = c.pacienteNome || (c.paciente ? c.paciente.nome : "");
            const medicoNome = c.medicoNome || (c.medico ? c.medico.nome : "");
            const data = c.dataAgendada || c.data || "";
            const hora = c.horaAgendada ? String(c.horaAgendada).slice(0, 5) : "";
            const status = c.status || "";

            tbody.append(`
                <tr>
                    <td>${c.id ?? ""}</td>
                    <td>${pacienteNome}</td>
                    <td>${medicoNome}</td>
                    <td>${data}</td>
                    <td>${hora}</td>
                    <td>${status}</td>
                    <td>
                        <button
                            class="btn btn-primary btn-sm btn-status"
                            onclick="Consultas.editarStatus(${c.id})">
                            Editar Status
                        </button>
                        
                        <button
                            class="btn btn-outline-danger btn-sm btn-excluir"
                            onclick="Consultas.excluir(${c.id})">
                            Remover
                        </button>
                    </td>
                </tr>
            `);
        });

        aplicarPermissoes();
    },

    preencherSelectPacientes() {
        const $sel = $("#selPaciente");
        if (!$sel.length) return;

        const valorAtual = $sel.val();
        $sel.empty().append('<option value="">-- selecione --</option>');

        this.pacientes.forEach(p => {
            $sel.append(`<option value="${p.id}">${p.nome}</option>`);
        });

        if (valorAtual) $sel.val(valorAtual);
    },

    preencherSelectMedicos() {
        const $sel = $("#selMedico");
        if (!$sel.length) return;

        const valorAtual = $sel.val();
        $sel.empty().append('<option value="">-- selecione --</option>');

        this.medicos.forEach(m => {
            $sel.append(`<option value="${m.id}">${m.nome}</option>`);
        });

        if (valorAtual) $sel.val(valorAtual);
    },

    salvar() {
        const usuario = Auth.usuario();
        if (!usuario) {
            window.location.href = "index.html";
            return;
        }

        if (!Auth.isAdmin() && !Auth.isRecepcionista()) {
            if (typeof mostrarMensagem === "function") {
                mostrarMensagem("Acesso negado.", "danger");
            } else {
                alert("Acesso negado.");
            }
            return;
        }

        const pacienteId = parseInt($("#selPaciente").val() || "0", 10);
        const medicoId = parseInt($("#selMedico").val() || "0", 10);
        const dataAgendada = $("#dataConsulta").val();
        const horaAgendada = $("#horaConsulta").val();

        let status = "AGENDADA";
        if ($("#selStatus").length && $("#selStatus").is(":visible")) {
            status = $("#selStatus").val() || "AGENDADA";
        }

        if (!pacienteId || !medicoId || !dataAgendada || !horaAgendada) {
            alert("Preencha todos os campos.");
            return;
        }

        const consulta = {
            pacienteId: pacienteId,
            medicoId: medicoId,
            status: status,
            dataAgendada: dataAgendada,
            horaAgendada: horaAgendada
        };

        if (this.editando == null) {
            Api.post("/api/consultas", consulta, () => {
                this.limpar();
                this.carregar();
            });
        } else {
            Api.put("/api/consultas/" + this.editando, consulta, () => {
                this.editando = null;
                $("#formConsulta button[type=submit]").text("Agendar");
                this.limpar();
                this.carregar();
            });
        }
    },

    editar(id) {
        const usuario = Auth.usuario();
        if (!usuario) return;

        const consulta = this.lista.find(c => c.id === id);
        if (!consulta) return;

        if (!Auth.isAdmin() && !Auth.isRecepcionista()) {
            if (typeof mostrarMensagem === "function") {
                mostrarMensagem("Acesso negado.", "danger");
            } else {
                alert("Acesso negado.");
            }
            return;
        }

        $("#selPaciente").val(consulta.pacienteId || (consulta.paciente ? consulta.paciente.id : ""));
        $("#selMedico").val(consulta.medicoId || (consulta.medico ? consulta.medico.id : ""));
        $("#dataConsulta").val(consulta.dataAgendada || consulta.data || "");
        $("#horaConsulta").val(consulta.horaAgendada ? String(consulta.horaAgendada).slice(0, 5) : "");

        if ($("#selStatus").length) {
            $("#selStatus").val(consulta.status || "AGENDADA");
        }

        this.editando = consulta.id;
        $("#formConsulta button[type=submit]").text("Salvar Alteração");

        window.scrollTo({
            top: 0,
            behavior: "smooth"
        });
    },

    editarStatus(id) {
        const usuario = Auth.usuario();
        if (!usuario) return;

        const consulta = this.lista.find(c => c.id === id);
        if (!consulta) return;

        if (usuario.perfil === "MEDICO") {
            // médico não acessa esta tela, mas deixo a proteção aqui
            if (typeof mostrarMensagem === "function") {
                mostrarMensagem("Acesso negado.", "danger");
            } else {
                alert("Acesso negado.");
            }
            return;
        }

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
            pacienteId: consulta.pacienteId || (consulta.paciente ? consulta.paciente.id : null),
            medicoId: consulta.medicoId || (consulta.medico ? consulta.medico.id : null),
            dataAgendada: consulta.dataAgendada || consulta.data,
            horaAgendada: consulta.horaAgendada || consulta.hora,
            status: statusUpper
        };

        Api.put("/api/consultas/" + id, payload, () => {
            this.carregar();
        });
    },

    excluir(id) {
        if (!Auth.isAdmin()) {
            if (typeof mostrarMensagem === "function") {
                mostrarMensagem("Somente o administrador pode excluir consultas.", "danger");
            } else {
                alert("Somente o administrador pode excluir consultas.");
            }
            return;
        }

        if (!confirm("Deseja remover esta consulta?")) return;

        Api.delete("/api/consultas/" + id, () => {
            this.carregar();
        });
    },

    limpar() {
        $("#formConsulta")[0].reset();
        this.editando = null;
        $("#formConsulta button[type=submit]").text("Agendar");
    },

    pesquisar() {
        const texto = $("#buscarConsulta").val().toLowerCase();

        $("#listaConsultas tr").each(function () {
            $(this).toggle($(this).text().toLowerCase().indexOf(texto) > -1);
        });
    }
};

function carregarConsultas() {
    Consultas.carregar();
}

$(function () {
    if (!$("#formConsulta").length && !$("#listaConsultas").length) return;

    $("#formConsulta").on("submit", function (e) {
        e.preventDefault();
        Consultas.salvar();
    });

    $("#buscarConsulta").on("keyup", function () {
        Consultas.pesquisar();
    });

    $("#formConsulta").on("reset", function () {
        setTimeout(() => Consultas.limpar(), 0);
    });
});