const Api = {

    headersBase() {
        const usuario = Auth.usuario();
        const headers = {};

        if (usuario) {
            headers["X-Login"] = usuario.login || "";
            headers["X-Perfil"] = usuario.perfil || "";
        }

        return headers;
    },

    get(url, sucesso, falha) {
        $.ajax({
            url: url,
            method: "GET",
            headers: this.headersBase(),
            success: sucesso,
            error: function (xhr) {
                console.error("GET " + url, xhr);
                if (falha) falha(xhr);
                else alert("Erro ao acessar o servidor.");
            }
        });
    },

    post(url, body, sucesso, falha) {
        $.ajax({
            url: url,
            method: "POST",
            contentType: "application/json",
            data: JSON.stringify(body),
            headers: this.headersBase(),
            success: sucesso,
            error: function (xhr) {
                console.error("POST " + url, xhr);
                if (falha) falha(xhr);
                else alert("Erro ao salvar.");
            }
        });
    },

    put(url, body, sucesso, falha) {
        $.ajax({
            url: url,
            method: "PUT",
            contentType: "application/json",
            data: JSON.stringify(body),
            headers: this.headersBase(),
            success: sucesso,
            error: function (xhr) {
                console.error("PUT " + url, xhr);
                if (falha) falha(xhr);
                else alert("Erro ao atualizar.");
            }
        });
    },

    delete(url, sucesso, falha) {
        $.ajax({
            url: url,
            method: "DELETE",
            headers: this.headersBase(),
            success: sucesso,
            error: function (xhr) {
                console.error("DELETE " + url, xhr);
                if (falha) falha(xhr);
                else alert("Erro ao excluir.");
            }
        });
    }
};