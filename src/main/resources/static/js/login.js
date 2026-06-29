$(function () {
    const $form = $("#formLogin");

    function showInvalidCredentials() {
        let $alert = $("#loginInvalidAlert");

        if ($alert.length === 0) {
            $alert = $(`
                <div id="loginInvalidAlert" class="alert alert-danger mt-2" role="alert">
                    Usuário ou senha inválidos.
                </div>
            `);
            $form.prepend($alert);
        } else {
            $alert.text("Usuário ou senha inválidos.").show();
        }
    }

    function hideInvalidCredentials() {
        $("#loginInvalidAlert").hide();
    }

    async function loginToServer(login, senha) {
        try {
            const res = await fetch("/api/auth/login", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({ login, senha })
            });

            if (!res.ok) return null;
            return await res.json();
        } catch (e) {
            console.error("Erro no login:", e);
            return null;
        }
    }

    $form.on("submit", async function (e) {
        e.preventDefault();
        hideInvalidCredentials();

        const login = $("#login").val() ? $("#login").val().trim() : "";
        const senha = $("#senha").val() ? $("#senha").val().trim() : "";

        $("#login, #senha").removeClass("is-invalid");

        if (!login || !senha) {
            if (!login) $("#login").addClass("is-invalid");
            if (!senha) $("#senha").addClass("is-invalid");
            return;
        }

        const serverUser = await loginToServer(login, senha);

        if (serverUser) {
            Auth.salvar(serverUser);

            if (serverUser.perfil === "MEDICO") {
                window.location.href = "consultas.html";
            } else {
                window.location.href = "pacientes.html";
            }

            return;
        }

        showInvalidCredentials();
        $("#login, #senha").addClass("is-invalid");
    });

    $("#login, #senha").on("input", function () {
        $(this).removeClass("is-invalid");
        hideInvalidCredentials();
    });
});