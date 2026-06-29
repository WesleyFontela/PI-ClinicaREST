const Medicos = {

    lista: [],
    editando: null,

    carregar() {
        Api.get("/api/medicos", dados => {
            this.lista = dados || [];
            this.montarTabela();
            this.preencherSelects();
        });
    },

    montarTabela() {
        const tbody = $("#listaMedicos");
        if (!tbody.length) return;

        tbody.empty();

        if (this.lista.length === 0) {
            tbody.append(`
                <tr>
                    <td colspan="5" class="text-center">
                        Nenhum médico cadastrado.
                    </td>
                </tr>
            `);
            return;
        }

        this.lista.forEach(m => {
            tbody.append(`
                <tr>
                    <td>${m.id ?? ""}</td>
                    <td>${m.nome ?? ""}</td>
                    <td>${m.especialidade ?? ""}</td>
                    <td>${m.crm ?? ""}</td>
                    <td>
                        <button
                            type="button"
                            class="btn btn-primary btn-sm btn-editar"
                            onclick="Medicos.editar(${m.id})">
                            Editar
                        </button>

                        <button
                            type="button"
                            class="btn btn-outline-danger btn-sm btn-excluir"
                            onclick="Medicos.excluir(${m.id})">
                            Remover
                        </button>
                    </td>
                </tr>
            `);
        });

        aplicarPermissoes();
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

        const medico = {
            nome: $("#medNome").val().trim(),
            especialidade: $("#medEspecialidade").val().trim(),
            crm: $("#medCrm").val().trim()
        };

        if (!medico.nome || !medico.especialidade || !medico.crm) {
            alert("Preencha todos os campos.");
            return;
        }

        if (this.editando == null) {
            Api.post("/api/medicos", medico, () => {
                this.limpar();
                this.carregar();
            });
        } else {
            Api.put("/api/medicos/" + this.editando, medico, () => {
                this.editando = null;
                $("#formMedico button[type=submit]").text("Salvar");
                this.limpar();
                this.carregar();
            });
        }
    },

    editar(id) {
        const medico = this.lista.find(m => m.id === id);
        if (!medico) return;

        $("#medNome").val(medico.nome || "");
        $("#medEspecialidade").val(medico.especialidade || "");
        $("#medCrm").val(medico.crm || "");

        this.editando = medico.id;
        $("#formMedico button[type=submit]").text("Salvar Alteração");

        window.scrollTo({
            top: 0,
            behavior: "smooth"
        });
    },

    excluir(id) {
        if (!Auth.isAdmin()) {
            if (typeof mostrarMensagem === "function") {
                mostrarMensagem("Somente o administrador pode excluir médicos.", "danger");
            } else {
                alert("Somente o administrador pode excluir médicos.");
            }
            return;
        }

        if (!confirm("Deseja remover este médico?")) return;

        Api.delete("/api/medicos/" + id, () => {
            this.carregar();
        });
    },

    limpar() {
        $("#formMedico")[0].reset();
        this.editando = null;
        $("#formMedico button[type=submit]").text("Salvar");
    },

    pesquisar() {
        const texto = $("#buscarMedico").val().toLowerCase();

        $("#listaMedicos tr").each(function () {
            $(this).toggle($(this).text().toLowerCase().indexOf(texto) > -1);
        });
    },

    preencherSelects() {
        const $selMedico = $("#selMedico");
        const $filtroMedico = $("#filtroMedico");

        if ($selMedico.length) {
            const valorAtual = $selMedico.val();
            $selMedico.empty().append('<option value="">-- selecione --</option>');
            this.lista.forEach(m => {
                $selMedico.append(`<option value="${m.id}">${m.nome}</option>`);
            });
            if (valorAtual) $selMedico.val(valorAtual);
        }

        if ($filtroMedico.length) {
            const valorAtual = $filtroMedico.val();
            $filtroMedico.empty().append('<option value="">-- selecione médico --</option>');
            this.lista.forEach(m => {
                $filtroMedico.append(`<option value="${m.id}">${m.nome}</option>`);
            });
            if (valorAtual) $filtroMedico.val(valorAtual);
        }
    }
};

function carregarMedicos() {
    Medicos.carregar();
}

$(function () {
    if (!$("#formMedico").length) return;

    $("#formMedico").on("submit", function (e) {
        e.preventDefault();
        Medicos.salvar();
    });

    $("#buscarMedico").on("keyup", function () {
        Medicos.pesquisar();
    });

    $("#formMedico").on("reset", function () {
        setTimeout(() => Medicos.limpar(), 0);
    });
});