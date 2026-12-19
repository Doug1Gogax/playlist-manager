

const API_URL = "/playlists";

/* Função central de requisições HTTP */

async function requisicao(endpoint = "", opcoes = {}) {

    const configuracao = {
        ...opcoes,
        headers: {
            "Accept": "application/json",
            ...(opcoes.body
                ? { "Content-Type": "application/json" }
                : {}),
            ...opcoes.headers
        }
    };

    let resposta;

    try {

        resposta = await fetch(
            `${API_URL}${endpoint}`,
            configuracao
        );

    } catch (erro) {

        throw new Error(
            "Não foi possível conectar ao servidor. " +
            "Verifique se o backend está em execução."
        );

    }

    /* Tratamento de erros HTTP */

    if (!resposta.ok) {

        let mensagem = `Erro HTTP ${resposta.status}`;

        try {

            const dados = await resposta.json();

            mensagem = dados.mensagem
                || dados.message
                || mensagem;

        } catch {

            

        }

        const erro = new Error(mensagem);

        erro.status = resposta.status;

        throw erro;

    }

    

    if (resposta.status === 204) {
        return null;
    }

    

    return await resposta.json();

}



export async function listarPlaylists() {

    return requisicao("", {
        method: "GET"
    });

}



export async function buscarPlaylist(id) {

    return requisicao(`/${encodeURIComponent(id)}`, {
        method: "GET"
    });

}



export async function criarPlaylist(playlist) {

    return requisicao("", {
        method: "POST",
        body: JSON.stringify(playlist)
    });

}



export async function atualizarPlaylist(id, playlist) {

    return requisicao(`/${encodeURIComponent(id)}`, {
        method: "PUT",
        body: JSON.stringify(playlist)
    });

}



export async function excluirPlaylist(id) {

    return requisicao(`/${encodeURIComponent(id)}`, {
        method: "DELETE"
    });

}
