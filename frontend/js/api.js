
const API_URL = "/lists";
const AUTH_URL = "/auth";



function redirecionarLogin() {

    window.location.replace("/login.html");

}

async function tratarErro(resposta) {

    const mensagens = {

        400: "Verifique os dados informados.",

        401: "Sua sessão expirou. Faça login novamente.",

        403: "Operação não autorizada. Tente novamente.",

        404: "Recurso não encontrado.",

        409: "Já existe um registro com esses dados.",

        500: "Ocorreu um erro interno no servidor."

    };

    let mensagem = mensagens[resposta.status]
        || `Erro HTTP ${resposta.status}`;

    try {

        const dados = await resposta.json();

        mensagem = dados?.mensagem
            || dados?.message
            || mensagem;

    } catch {


    }

    if (resposta.status === 401) {

        redirecionarLogin();

    }

    const erro = new Error(mensagem);

    erro.status = resposta.status;

    throw erro;

}


async function executarRequisicao(url, opcoes = {}) {

    let resposta;

    try {

        resposta = await fetch(url, {

            ...opcoes,

            credentials: "same-origin",

            cache: "no-store"

        });

    } catch {

        throw new Error(

            "Não foi possível conectar ao servidor. " +

            "Verifique se o backend está em execução."

        );

    }

    if (!resposta.ok) {

        await tratarErro(resposta);

    }

    if (resposta.status === 204) {

        return null;

    }

    return await resposta.json();

}

export async function obterCsrf() {

    const csrf = await executarRequisicao(

        `${AUTH_URL}/csrf`,

        {

            method: "GET",

            headers: {

                "Accept": "application/json"

            }

        }

    );

    if (!csrf?.token || !csrf?.headerName) {

        throw new Error(

            "Não foi possível obter o token de segurança."

        );

    }

    return csrf;

}


async function requisicao(url, opcoes = {}) {

    const metodo = (

        opcoes.method || "GET"

    ).toUpperCase();

    const headers = {

        "Accept": "application/json",

        ...(opcoes.body

            ? { "Content-Type": "application/json" }

            : {}),

        ...opcoes.headers

    };

    const metodosSeguros = [

        "GET",

        "HEAD",

        "OPTIONS"

    ];

    if (!metodosSeguros.includes(metodo)) {

        const csrf = await obterCsrf();

        headers[csrf.headerName] = csrf.token;

    }

    return executarRequisicao(url, {

        ...opcoes,

        method: metodo,

        headers

    });

}

function converterResposta(playlist) {
    return {
        nome: playlist.nome,
        descricao: playlist["descrição"],
        musicas: playlist["músicas"] || []
    };
}

function converterRequisicao(playlist) {
    return {
        nome: playlist.nome,
        "descrição": playlist.descricao,
        "músicas": playlist.musicas || []
    };
}

/* Listar playlists */

export async function listarPlaylists() {
    const listas = await requisicao(API_URL, {
        method: "GET"
    });

    return listas.map(converterResposta);
}



export async function buscarPlaylist(nome) {
    const playlist = await requisicao(
        `${API_URL}/${encodeURIComponent(nome)}`,
        {
            method: "GET"
        }
    );

    return converterResposta(playlist);
}

export async function criarPlaylist(playlist) {
    const resultado = await requisicao(API_URL, {
        method: "POST",
        body: JSON.stringify(
            converterRequisicao(playlist)
        )
    });

    return converterResposta(resultado);
}

/* Atualizar playlist pelo nome */

export async function atualizarPlaylist(
    nomeOriginal,
    playlist
) {
    const resultado = await requisicao(
        `${API_URL}/${encodeURIComponent(nomeOriginal)}`,
        {
            method: "PUT",
            body: JSON.stringify(
                converterRequisicao(playlist)
            )
        }
    );

    return converterResposta(resultado);
}


export async function excluirPlaylist(nome) {
    return requisicao(
        `${API_URL}/${encodeURIComponent(nome)}`,
        {
            method: "DELETE"
        }
    );
}

/* Consultar usuário autenticado */

export async function consultarUsuario() {
    return requisicao(`${AUTH_URL}/me`, {
        method: "GET"
    });
}

/* Encerrar sessão do usuário */

export async function encerrarSessao() {
    await requisicao(`${AUTH_URL}/logout`, {
        method: "POST"
    });

    redirecionarLogin();
}
