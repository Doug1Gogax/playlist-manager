async function obterCsrf() {

    const resposta = await fetch("/auth/csrf", {
        method: "GET",
        credentials: "same-origin",
        cache: "no-store"
    });

    if (!resposta.ok) {
        throw new Error(
            "Não foi possível iniciar a operação."
        );
    }

    return await resposta.json();
}

async function requisicaoRecuperacao(url, dados) {

    const csrf = await obterCsrf();

    const resposta = await fetch(url, {

        method: "POST",

        credentials: "same-origin",

        cache: "no-store",

        headers: {
            "Content-Type": "application/json",
            [csrf.headerName]: csrf.token
        },

        body: JSON.stringify(dados)

    });

    const resultado = await resposta.json().catch(() => ({}));

    if (!resposta.ok) {

        const erro = new Error(
            resultado.mensagem ||
            "Não foi possível concluir a operação."
        );

        erro.status = resposta.status;

        throw erro;
    }

    return resultado;
}

function exibirMensagem(texto, tipo) {

    const mensagem = document.getElementById("mensagem");

    mensagem.textContent = texto;

    mensagem.className = `mensagem ${tipo}`;

    mensagem.hidden = false;
}


function limparMensagem() {

    const mensagem = document.getElementById("mensagem");

    mensagem.textContent = "";

    mensagem.hidden = true;
}

function configurarVisibilidadeSenha() {

    document.querySelectorAll(".toggle-password")
        .forEach(botao => {

            botao.addEventListener("click", () => {

                const campo = document.getElementById(
                    botao.dataset.target
                );

                if (!campo) return;

                const mostrar = campo.type === "password";

                campo.type = mostrar ? "text" : "password";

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

function configurarEsqueciSenha() {

    const formulario = document.getElementById(
        "formEsqueciSenha"
    );

    if (!formulario) return;

    const campoEmail = document.getElementById("email");

    const botao = document.getElementById(
        "btnEnviarRecuperacao"
    );

    formulario.addEventListener("submit", async evento => {

        evento.preventDefault();

        limparMensagem();

        const email = campoEmail.value.trim();

        if (!email || !campoEmail.checkValidity()) {

            exibirMensagem(
                "Informe um e-mail válido.",
                "erro"
            );

            return;
        }

        botao.disabled = true;

        botao.textContent = "Enviando...";

        try {

            const resultado = await requisicaoRecuperacao(
                "/auth/esqueci-senha",
                { email }
            );

            exibirMensagem(
                resultado.mensagem ||
                "Se o e-mail estiver cadastrado, você receberá as instruções de recuperação.",
                "sucesso"
            );

            formulario.reset();

        } catch (erro) {

            exibirMensagem(erro.message, "erro");

        } finally {

            botao.disabled = false;

            botao.textContent =
                "Enviar link de recuperação";
        }

    });

    botao.disabled = false;
}

function validarSenha(senha, confirmacao) {

    if (!senha.trim() || senha.length < 8) {

        return "A senha deve possuir pelo menos 8 caracteres.";
    }

    const tamanhoBytes = new TextEncoder()
        .encode(senha).length;

    if (tamanhoBytes > 72) {

        return "A senha deve possuir no máximo 72 bytes.";
    }

    if (senha !== confirmacao) {

        return "As senhas não coincidem.";
    }

    return null;
}

function configurarRedefinirSenha() {

    const formulario = document.getElementById(
        "formRedefinirSenha"
    );

    if (!formulario) return;

    const botao = document.getElementById(
        "btnRedefinirSenha"
    );

    const campoSenha = document.getElementById(
        "novaSenha"
    );

    const campoConfirmacao = document.getElementById(
        "confirmarSenha"
    );

    const linkInvalido = document.getElementById(
        "linkInvalido"
    );

    const recuperacaoConcluida = document.getElementById(
        "recuperacaoConcluida"
    );

    const introducao = document.getElementById(
        "introducao"
    );

    const informacaoSenha = document.getElementById(
        "informacaoSenha"
    );

    // Obter o token recebido pelo e-mail.

    const parametros = new URLSearchParams(
        window.location.hash.substring(1)
    );

    let token = parametros.get("token");

    // Remover o token da barra de endereço.

    window.history.replaceState(
        null,
        "",
        window.location.pathname
    );

    function apresentarLinkInvalido() {

        token = null;

        formulario.reset();

        formulario.hidden = true;

        informacaoSenha.hidden = true;

        linkInvalido.hidden = false;

        exibirMensagem(
            "Link de recuperação inválido ou expirado.",
            "erro"
        );
    }

    // Verificar o formato do token.

    if (!token || !/^[A-Za-z0-9_-]{43}$/.test(token)) {

        apresentarLinkInvalido();

        return;
    }

    formulario.addEventListener("submit", async evento => {

        evento.preventDefault();

        limparMensagem();

        const novaSenha = campoSenha.value;

        const confirmarSenha = campoConfirmacao.value;

        const erroValidacao = validarSenha(
            novaSenha,
            confirmarSenha
        );

        if (erroValidacao) {

            exibirMensagem(erroValidacao, "erro");

            return;
        }

        botao.disabled = true;

        botao.textContent = "Redefinindo...";

        try {

            await requisicaoRecuperacao(
                "/auth/redefinir-senha",
                {
                    token,
                    novaSenha,
                    confirmarSenha
                }
            );

            token = null;

            formulario.reset();

            formulario.hidden = true;

            introducao.hidden = true;

            informacaoSenha.hidden = true;

            recuperacaoConcluida.hidden = false;

        } catch (erro) {

            if (
                erro.status === 400 &&
                /link de recuperação inválido ou expirado/i
                    .test(erro.message)
            ) {

                apresentarLinkInvalido();

            } else {

                exibirMensagem(erro.message, "erro");

            }

        } finally {

            botao.disabled = !token;

            botao.textContent = "Redefinir senha";
        }

    });

    botao.disabled = false;
}
document.addEventListener("DOMContentLoaded", () => {

    configurarVisibilidadeSenha();

    configurarEsqueciSenha();

    configurarRedefinirSenha();

});