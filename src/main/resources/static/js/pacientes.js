const Pacientes = {

    lista: [],
    editando: null,

    carregar() {
        Api.get("/api/pacientes", dados => {
            this.lista = dados || [];
            this.montarTabela();
        });
    },

    montarTabela() {
        const tbody = $("#listaPacientes");
        if (!tbody.length) return;

        tbody.empty();

        if (this.lista.length === 0) {
            tbody.append(`
                <tr>
                    <td colspan="5" class="text-center">
                        Nenhum paciente cadastrado.
                    </td>
                </tr>
            `);
            return;
        }

        this.lista.forEach(p => {
            tbody.append(`
                <tr>
                    <td>${p.id ?? ""}</td>
                    <td>${p.nome ?? ""}</td>
                    <td>${p.cpf ?? ""}</td>
                    <td>${p.telefone ?? ""}</td>
                    <td>
                        <button
                            type="button"
                            class="btn btn-primary btn-sm btn-editar"
                            onclick="Pacientes.editar(${p.id})">
                            Editar
                        </button>

                        <button
                            type="button"
                            class="btn btn-outline-danger btn-sm btn-excluir"
                            onclick="Pacientes.excluir(${p.id})">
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
            mostrarMensagem ? mostrarMensagem("Acesso negado.", "danger") : alert("Acesso negado.");
            return;
        }

        const paciente = {
            nome: $("#nome").val().trim(),
            cpf: $("#cpf").val().trim(),
            telefone: $("#telefone").val().trim()
        };

        if (!paciente.nome || !paciente.cpf || !paciente.telefone) {
            alert("Preencha todos os campos.");
            return;
        }

        if (this.editando == null) {
            Api.post("/api/pacientes", paciente, () => {
                this.limpar();
                this.carregar();
            });
        } else {
            Api.put("/api/pacientes/" + this.editando, paciente, () => {
                this.editando = null;
                $("#formPaciente button[type=submit]").text("Salvar");
                this.limpar();
                this.carregar();
            });
        }
    },

    editar(id) {
        const paciente = this.lista.find(p => p.id === id);
        if (!paciente) return;

        $("#nome").val(paciente.nome || "");
        $("#cpf").val(paciente.cpf || "");
        $("#telefone").val(paciente.telefone || "");

        this.editando = paciente.id;
        $("#formPaciente button[type=submit]").text("Salvar Alteração");

        window.scrollTo({
            top: 0,
            behavior: "smooth"
        });
    },

    excluir(id) {
        if (!Auth.isAdmin()) {
            mostrarMensagem ? mostrarMensagem("Somente o administrador pode excluir pacientes.", "danger") : alert("Somente o administrador pode excluir pacientes.");
            return;
        }

        if (!confirm("Deseja remover este paciente?")) return;

        Api.delete("/api/pacientes/" + id, () => {
            this.carregar();
        });
    },

    limpar() {
        $("#formPaciente")[0].reset();
        this.editando = null;
        $("#formPaciente button[type=submit]").text("Salvar");
    },

    pesquisar() {
        const texto = $("#buscarPaciente").val().toLowerCase();

        $("#listaPacientes tr").each(function () {
            $(this).toggle($(this).text().toLowerCase().indexOf(texto) > -1);
        });
    }
};

function carregarPacientes() {
    Pacientes.carregar();
}

$(function () {
    if (!$("#formPaciente").length) return;

    $("#formPaciente").on("submit", function (e) {
        e.preventDefault();
        Pacientes.salvar();
    });

    $("#buscarPaciente").on("keyup", function () {
        Pacientes.pesquisar();
    });

    $("#formPaciente").on("reset", function () {
        setTimeout(() => Pacientes.limpar(), 0);
    });
});