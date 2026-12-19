
const API_URL = "/playlists";
const AUTH_URL = "/auth";

/* Redirecionamento para autenticação */

function redirecionarLogin() {

    window.location.replace("/login.html");

}

/* Tratamento de erros HTTP */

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

        // Mantém a mensagem padrão.

    }

    if (resposta.status === 401) {

        redirecionarLogin();

    }

    const erro = new Error(mensagem);

    erro.status = resposta.status;

    throw erro;

}

/* Função central de comunicação HTTP */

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

/* Obter token de proteção CSRF */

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

/* Configuração das requisições */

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

    /* Operações que alteram dados precisam de CSRF */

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

/* =========================================
   PLAYLISTS
========================================= */

/* Listar playlists do usuário autenticado */

export async function listarPlaylists() {

    return requisicao(API_URL, {

        method: "GET"

    });

}

/* Buscar playlist pelo identificador */

export async function buscarPlaylist(id) {

    return requisicao(

        `${API_URL}/${encodeURIComponent(id)}`,

        {

            method: "GET"

        }

    );

}

/* Criar playlist */

export async function criarPlaylist(playlist) {

    return requisicao(API_URL, {

        method: "POST",

        body: JSON.stringify(playlist)

    });

}

/* Atualizar playlist */

export async function atualizarPlaylist(id, playlist) {

    return requisicao(

        `${API_URL}/${encodeURIComponent(id)}`,

        {

            method: "PUT",

            body: JSON.stringify(playlist)

        }

    );

}

/* Excluir playlist */

export async function excluirPlaylist(id) {

    return requisicao(

        `${API_URL}/${encodeURIComponent(id)}`,

        {

            method: "DELETE"

        }

    );

}

/* =========================================
   AUTENTICAÇÃO E USUÁRIO
========================================= */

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
