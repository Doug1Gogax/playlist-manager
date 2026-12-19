
const AUTH_URL = "/auth";


async function obterCsrf() {

    const resposta = await fetch(`${AUTH_URL}/csrf`, {
        method: "GET",
        credentials: "same-origin",
        cache: "no-store"
    });

    if (!resposta.ok) {
        throw new Error(
            "Não foi possível iniciar a sessão."
        );
    }

    return await resposta.json();
}


async function requisicaoAuth(endpoint, dados) {

    const csrf = await obterCsrf();

    const resposta = await fetch(
        `${AUTH_URL}${endpoint}`,
        {
            method: "POST",

            credentials: "same-origin",

            headers: {
                "Content-Type": "application/json",
                "Accept": "application/json",
                [csrf.headerName]: csrf.token
            },

            body: JSON.stringify(dados)
        }
    );

    const conteudo = await resposta.json()
        .catch(() => null);

    if (!resposta.ok) {

        const mensagens = {
            400: "Verifique os dados informados.",
            401: "E-mail ou senha inválidos.",
            403: "Sessão inválida. Tente novamente.",
            409: "Já existe uma conta com esse e-mail.",
            500: "Erro interno. Tente novamente."
        };

        throw new Error(
            conteudo?.mensagem ||
            mensagens[resposta.status] ||
            "Não foi possível concluir a operação."
        );
    }

    return conteudo;
}


function exibirMensagem(texto, tipo = "erro") {

    const mensagem = document.getElementById("mensagem");

    if (!mensagem) {
        return;
    }

    mensagem.textContent = texto;
    mensagem.className = `mensagem ${tipo}`;
    mensagem.hidden = false;
}


function limparMensagem() {

    const mensagem = document.getElementById("mensagem");

    if (mensagem) {
        mensagem.textContent = "";
        mensagem.hidden = true;
    }
}


function controlarBotao(botao, carregando, texto) {

    if (!botao) {
        return;
    }

    botao.disabled = carregando;
    botao.textContent = texto;
}


function configurarVisibilidadeSenha() {

    const botoes = document.querySelectorAll(
        ".toggle-password"
    );

    botoes.forEach(botao => {

        botao.addEventListener("click", () => {

            const campo = document.getElementById(
                botao.dataset.target
            );

            if (!campo) {
                return;
            }

            const mostrar = campo.type === "password";

            campo.type = mostrar
                ? "text"
                : "password";

            botao.textContent = mostrar
                ? "Ocultar"
                : "Mostrar";

            botao.setAttribute(
                "aria-pressed",
                String(mostrar)
            );

            botao.setAttribute(
                "aria-label",
                mostrar ? "Ocultar senha" : "Mostrar senha"
            );
        });
    });
}


function senhaValida(senha) {

    return new TextEncoder()
        .encode(senha).length <= 72;
}

// Configurar formulário de login
function configurarLogin() {

    const formulario = document.getElementById(
        "formLogin"
    );

    if (!formulario) {
        return;
    }

    const botao = document.getElementById("btnEntrar");

    formulario.addEventListener("submit", async evento => {

        evento.preventDefault();

        limparMensagem();

        const email = document.getElementById("email")
            .value.trim().toLowerCase();

        const senha = document.getElementById("senha")
            .value;

        if (!email || !senha) {

            exibirMensagem(
                "Preencha o e-mail e a senha."
            );

            return;
        }

        if (!senhaValida(senha)) {

            exibirMensagem("E-mail ou senha inválidos.");

            return;
        }

        controlarBotao(botao, true, "Entrando...");

        try {

            await requisicaoAuth("/login", {
                email,
                senha
            });

            formulario.reset();

            window.location.replace("/");

        } catch (erro) {

            exibirMensagem(erro.message);

        } finally {

            controlarBotao(botao, false, "Entrar");
        }
    });
}


function configurarCadastro() {

    const formulario = document.getElementById(
        "formCadastro"
    );

    if (!formulario) {
        return;
    }

    const botao = document.getElementById(
        "btnCadastrar"
    );

    formulario.addEventListener("submit", async evento => {

        evento.preventDefault();

        limparMensagem();

        const nome = document.getElementById("nome")
            .value.trim();

        const email = document.getElementById("email")
            .value.trim().toLowerCase();

        const senha = document.getElementById("senha")
            .value;

        const confirmarSenha = document.getElementById(
            "confirmarSenha"
        ).value;

        if (!nome || !email || !senha || !confirmarSenha) {

            exibirMensagem(
                "Preencha todos os campos obrigatórios."
            );

            return;
        }

        if (senha.length < 8) {

            exibirMensagem(
                "A senha deve ter pelo menos 8 caracteres."
            );

            return;
        }

        if (!senhaValida(senha)) {

            exibirMensagem(
                "A senha deve possuir no máximo 72 bytes."
            );

            return;
        }

        if (senha !== confirmarSenha) {

            exibirMensagem(
                "As senhas informadas não coincidem."
            );

            return;
        }

        controlarBotao(botao, true, "Cadastrando...");

        try {

            await requisicaoAuth("/cadastro", {
                nome,
                email,
                senha
            });

            formulario.reset();

            window.location.replace(
                "/login.html?cadastro=sucesso"
            );

        } catch (erro) {

            exibirMensagem(erro.message);

        } finally {

            controlarBotao(botao, false, "Criar conta");
        }
    });
}


async function verificarSessao() {

    try {

        const resposta = await fetch(`${AUTH_URL}/me`, {
            credentials: "same-origin",
            cache: "no-store"
        });

        if (resposta.ok) {
            window.location.replace("/");
        }

    } catch {

        exibirMensagem(
            "Não foi possível conectar ao servidor."
        );
    }
}


function verificarCadastroConcluido() {

    const parametros = new URLSearchParams(
        window.location.search
    );

    if (
        document.getElementById("formLogin") &&
        parametros.get("cadastro") === "sucesso"
    ) {

        exibirMensagem(
            "Conta criada com sucesso! Faça seu login.",
            "sucesso"
        );

        window.history.replaceState(
            {},
            "",
            "/login.html"
        );
    }
}


document.addEventListener("DOMContentLoaded", () => {

    configurarVisibilidadeSenha();

    configurarLogin();

    configurarCadastro();

    verificarCadastroConcluido();

    verificarSessao();
});
