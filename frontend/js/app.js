
import {
    listarPlaylists,
    buscarPlaylist,
    criarPlaylist,
    atualizarPlaylist,
    excluirPlaylist,
    consultarUsuario,
    encerrarSessao
} from "./api.js";


let playlists = [];
let usuarioLogado = null;
let paginaAtual = "inicio";
let salvando = false;
let encerrandoSessao = false;
let temporizadorMensagem;



const elementos = {

    listaPlaylists: document.getElementById("listaPlaylists"),
    totalPlaylists: document.getElementById("totalPlaylists"),
    totalMusicas: document.getElementById("totalMusicas"),
    campoPesquisa: document.getElementById("campoPesquisa"),
    mensagem: document.getElementById("mensagem"),

    modalPlaylist: document.getElementById("modalPlaylist"),
    modalDetalhes: document.getElementById("modalDetalhes"),
    formPlaylist: document.getElementById("formPlaylist"),
    tituloModal: document.getElementById("tituloModal"),
    playlistId: document.getElementById("playlistId"),
    nomePlaylist: document.getElementById("nomePlaylist"),
    descricaoPlaylist: document.getElementById("descricaoPlaylist"),
    listaMusicas: document.getElementById("listaMusicas"),
    templateMusica: document.getElementById("templateMusica"),

    nomeDetalhes: document.getElementById("nomeDetalhes"),
    descricaoDetalhes: document.getElementById("descricaoDetalhes"),
    tabelaMusicas: document.getElementById("tabelaMusicas"),

    avatarUsuario: document.getElementById("avatarUsuario"),
    nomeUsuario: document.getElementById("nomeUsuario"),
    statusUsuario: document.getElementById("statusUsuario"),
    saudacaoUsuario: document.getElementById("saudacaoUsuario"),

    tituloPagina: document.getElementById("tituloPagina"),
    subtituloPagina: document.getElementById("subtituloPagina"),

    paginaInicio: document.getElementById("paginaInicio"),
    paginaPlaylists: document.getElementById("paginaPlaylists"),
    paginaConta: document.getElementById("paginaConta"),
    indicadoresDashboard: document.getElementById("indicadoresDashboard"),

    avatarConta: document.getElementById("avatarConta"),
    nomePerfilConta: document.getElementById("nomePerfilConta"),
    contaNome: document.getElementById("contaNome"),
    contaEmail: document.getElementById("contaEmail"),
    contaId: document.getElementById("contaId"),
    contaStatus: document.getElementById("contaStatus"),

    btnSair: document.getElementById("btnSair"),
    btnSairConta: document.getElementById("btnSairConta"),
    btnNovaPlaylist: document.getElementById("btnNovaPlaylist"),

    btnVerPlaylists: document.getElementById("btnVerPlaylists"),
    btnCriarPlaylistInicio: document.getElementById("btnCriarPlaylistInicio"),
    btnMinhaContaInicio: document.getElementById("btnMinhaContaInicio")

};



function exibirMensagem(texto, tipo = "sucesso") {

    clearTimeout(temporizadorMensagem);

    elementos.mensagem.textContent = texto;
    elementos.mensagem.className = `mensagem ${tipo}`;
    elementos.mensagem.hidden = false;

    temporizadorMensagem = setTimeout(() => {

        elementos.mensagem.hidden = true;

    }, 5000);

}


function obterIniciais(nome) {

    const partes = String(nome || "")
        .trim()
        .split(/\s+/)
        .filter(Boolean);

    if (partes.length === 0) {

        return "?";

    }

    if (partes.length === 1) {

        return Array.from(partes[0])[0].toUpperCase();

    }

    return (
        Array.from(partes[0])[0] +
        Array.from(partes[partes.length - 1])[0]
    ).toUpperCase();

}

async function carregarUsuario() {

    try {

        usuarioLogado = await consultarUsuario();

        if (!usuarioLogado || !usuarioLogado.id) {

            throw new Error(
                "Não foi possível identificar o usuário."
            );

        }

        atualizarPerfilUsuario();

        return true;

    } catch (erro) {

        usuarioLogado = null;

        elementos.nomeUsuario.textContent =
            "Usuário não identificado";

        elementos.statusUsuario.textContent =
            "Sessão indisponível";

        elementos.statusUsuario.className =
            "usuario-status desconectado";

        elementos.btnSair.disabled = true;
        elementos.btnSairConta.disabled = true;

        if (erro.status === 401) {

            window.location.replace("/login.html");

        } else {

            exibirMensagem(erro.message, "erro");

        }

        return false;

    }

}

function atualizarPerfilUsuario() {

    if (!usuarioLogado) {

        return;

    }

    const nome = usuarioLogado.nome || "Usuário";
    const email = usuarioLogado.email || "Não informado";
    const iniciais = obterIniciais(nome);
    const ativo = usuarioLogado.ativo === true;

    /* Perfil da barra lateral */

    elementos.avatarUsuario.textContent = iniciais;

    elementos.nomeUsuario.textContent = nome;

    elementos.nomeUsuario.title = nome;

    elementos.statusUsuario.textContent = "Conectado";

    elementos.statusUsuario.className =
        "usuario-status conectado";

    /* Saudação */

    elementos.saudacaoUsuario.textContent =
        `Olá, ${nome}!`;

    /* Página Minha conta */

    elementos.avatarConta.textContent = iniciais;

    elementos.nomePerfilConta.textContent = nome;

    elementos.contaNome.textContent = nome;

    elementos.contaEmail.textContent = email;

    elementos.contaId.textContent =
        usuarioLogado.id;

    elementos.contaStatus.textContent =
        ativo ? "Ativo" : "Inativo";

    elementos.contaStatus.className =
        ativo ? "ativo" : "inativo";

    /* Habilitar logout */

    elementos.btnSair.disabled = false;

    elementos.btnSairConta.disabled = false;

}


function navegarPara(pagina) {

    const paginasValidas = [
        "inicio",
        "playlists",
        "conta"
    ];

    if (!paginasValidas.includes(pagina)) {

        pagina = "inicio";

    }

    if (window.location.hash !== `#${pagina}`) {

        window.location.hash = pagina;

    }

    exibirPagina(pagina);

}

function exibirPagina(pagina) {

    const paginasValidas = [
        "inicio",
        "playlists",
        "conta"
    ];

    if (!paginasValidas.includes(pagina)) {

        pagina = "inicio";

    }

    paginaAtual = pagina;

    elementos.paginaInicio.hidden =
        pagina !== "inicio";

    elementos.paginaPlaylists.hidden =
        pagina !== "playlists";

    elementos.paginaConta.hidden =
        pagina !== "conta";

    elementos.indicadoresDashboard.hidden =
        pagina === "conta";

    elementos.btnNovaPlaylist.hidden =
        pagina === "conta";

    /* Atualizar cabeçalho */

    switch (pagina) {

        case "inicio":

            elementos.tituloPagina.textContent =
                "Início";

            elementos.subtituloPagina.textContent =
                "Bem-vindo ao seu espaço musical.";

            break;

        case "playlists":

            elementos.tituloPagina.textContent =
                "Minhas playlists";

            elementos.subtituloPagina.textContent =
                "Organize suas músicas em um só lugar.";

            break;

        case "conta":

            elementos.tituloPagina.textContent =
                "Minha conta";

            elementos.subtituloPagina.textContent =
                "Consulte suas informações pessoais.";

            break;

    }

    /* Atualizar menu selecionado */

    document
        .querySelectorAll(".menu-item[data-pagina]")
        .forEach(item => {

            const selecionado =
                item.dataset.pagina === pagina;

            item.classList.toggle(
                "active",
                selecionado
            );

            if (selecionado) {

                item.setAttribute(
                    "aria-current",
                    "page"
                );

            } else {

                item.removeAttribute("aria-current");

            }

        });

    window.scrollTo({
        top: 0,
        behavior: "instant"
    });

}

function obterPaginaAtual() {

    const pagina = window.location.hash
        .replace(/^#/, "");

    return ["inicio", "playlists", "conta"]
        .includes(pagina)
        ? pagina
        : "inicio";

}


async function realizarLogout() {

    if (encerrandoSessao) {

        return;

    }

    const confirmado = confirm(
        "Deseja realmente sair da sua conta?"
    );

    if (!confirmado) {

        return;

    }

    encerrandoSessao = true;

    elementos.btnSair.disabled = true;

    elementos.btnSairConta.disabled = true;

    elementos.btnSair.textContent = "Saindo...";

    elementos.btnSairConta.textContent =
        "Encerrando sessão...";

    try {

        await encerrarSessao();

        usuarioLogado = null;
        playlists = [];

        elementos.listaPlaylists.replaceChildren();

        elementos.nomeUsuario.textContent = "";
        elementos.contaNome.textContent = "";
        elementos.contaEmail.textContent = "";
        elementos.nomePerfilConta.textContent = "";
        elementos.contaId.textContent = "";
        elementos.contaStatus.textContent = "";
        elementos.saudacaoUsuario.textContent = "";
        elementos.avatarUsuario.textContent = "?";
        elementos.avatarConta.textContent = "?";

        atualizarDashboard();

        window.location.replace("/login.html");

    } catch (erro) {

        encerrandoSessao = false;

        elementos.btnSair.disabled = false;

        elementos.btnSairConta.disabled = false;

        elementos.btnSair.textContent = "↪ Sair";

        elementos.btnSairConta.textContent =
            "Encerrar sessão";

        exibirMensagem(erro.message, "erro");

    }

}



async function carregarPlaylists() {

    try {

        playlists = await listarPlaylists();

        atualizarDashboard();

        filtrarPlaylists();

    } catch (erro) {

        exibirMensagem(erro.message, "erro");

        exibirEstadoVazio(
            "Não foi possível carregar as playlists."
        );

    }

}



function atualizarDashboard() {

    elementos.totalPlaylists.textContent =
        playlists.length;

    const quantidadeMusicas = playlists.reduce(
        (total, playlist) => {

            return total +
                (playlist.musicas?.length || 0);

        }, 0
    );

    elementos.totalMusicas.textContent =
        quantidadeMusicas;

}



function exibirEstadoVazio(mensagem) {

    elementos.listaPlaylists.replaceChildren();

    const paragrafo = document.createElement("p");

    paragrafo.className = "empty-state";

    paragrafo.textContent = mensagem;

    elementos.listaPlaylists.appendChild(paragrafo);

}



function criarBotao(texto, classe, acao) {

    const botao = document.createElement("button");

    botao.type = "button";

    botao.className = `btn ${classe}`;

    botao.textContent = texto;

    botao.addEventListener("click", acao);

    return botao;

}



function criarCardPlaylist(playlist) {

    const card = document.createElement("article");

    card.className = "playlist-card";

    const capa = document.createElement("div");

    capa.className = "playlist-cover";

    capa.textContent = "♫";

    capa.setAttribute("aria-hidden", "true");

    const titulo = document.createElement("h3");

    titulo.textContent = playlist.nome;

    const descricao = document.createElement("p");

    descricao.className = "playlist-description";

    descricao.textContent =
        playlist.descricao || "Sem descrição";

    const quantidade = document.createElement("p");

    quantidade.className = "playlist-count";

    const total = playlist.musicas?.length || 0;

    quantidade.textContent =
        `${total} ${total === 1 ? "música" : "músicas"}`;

    const acoes = document.createElement("div");

    acoes.className = "playlist-actions";

    const btnVisualizar = criarBotao(
        "Visualizar",
        "btn-secondary",
        () => visualizarPlaylist(playlist.id)
    );

    const btnEditar = criarBotao(
        "Editar",
        "btn-primary",
        () => editarPlaylist(playlist.id)
    );

    const btnExcluir = criarBotao(
        "Excluir",
        "btn-danger",
        () => removerPlaylist(playlist.id)
    );

    acoes.append(
        btnVisualizar,
        btnEditar,
        btnExcluir
    );

    card.append(
        capa,
        titulo,
        descricao,
        quantidade,
        acoes
    );

    return card;

}

function renderizarPlaylists(lista) {

    elementos.listaPlaylists.replaceChildren();

    if (lista.length === 0) {

        exibirEstadoVazio(
            playlists.length === 0
                ? "Nenhuma playlist cadastrada."
                : "Nenhuma playlist encontrada."
        );

        return;

    }

    lista.forEach(playlist => {

        const card = criarCardPlaylist(playlist);

        elementos.listaPlaylists.appendChild(card);

    });

}


function normalizarTexto(texto) {

    return String(texto || "")
        .normalize("NFD")
        .replace(/[\u0300-\u036f]/g, "")
        .toLowerCase()
        .trim()
        .replace(/\s+/g, " ");

}

function filtrarPlaylists() {

    const pesquisa = normalizarTexto(
        elementos.campoPesquisa.value
    );

    const resultado = playlists.filter(playlist => {

        return normalizarTexto(playlist.nome)
            .includes(pesquisa);

    });

    renderizarPlaylists(resultado);

}



function abrirNovaPlaylist() {

    if (paginaAtual !== "playlists") {

        navegarPara("playlists");

    }

    elementos.formPlaylist.reset();

    elementos.playlistId.value = "";

    elementos.listaMusicas.replaceChildren();

    elementos.tituloModal.textContent =
        "Nova playlist";

    elementos.modalPlaylist.showModal();

    elementos.nomePlaylist.focus();

}

function fecharModal() {

    if (!salvando) {

        elementos.modalPlaylist.close();

    }

}



function adicionarMusica(musica = {}) {

    const fragmento =
        elementos.templateMusica.content.cloneNode(true);

    const item = fragmento.querySelector(".music-item");

    item.querySelector(".musica-titulo").value =
        musica.titulo || "";

    item.querySelector(".musica-artista").value =
        musica.artista || "";

    item.querySelector(".musica-album").value =
        musica.album || "";

    item.querySelector(".musica-ano").value =
        musica.ano || "";

    item.querySelector(".musica-genero").value =
        musica.genero || "";

    const btnRemover = item.querySelector(
        ".btn-remover-musica"
    );

    btnRemover.addEventListener("click", () => {

        item.remove();

    });

    elementos.listaMusicas.appendChild(fragmento);

}

function coletarMusicas() {

    const itens = elementos.listaMusicas
        .querySelectorAll(".music-item");

    return Array.from(itens).map(item => ({

        titulo: item
            .querySelector(".musica-titulo")
            .value.trim(),

        artista: item
            .querySelector(".musica-artista")
            .value.trim(),

        album: item
            .querySelector(".musica-album")
            .value.trim(),

        ano: item
            .querySelector(".musica-ano")
            .value.trim(),

        genero: item
            .querySelector(".musica-genero")
            .value.trim()

    }));

}


async function salvarPlaylist(evento) {

    evento.preventDefault();

    if (salvando) {

        return;

    }

    const id = elementos.playlistId.value;

    const playlist = {

        nome: elementos.nomePlaylist.value.trim(),

        descricao:
            elementos.descricaoPlaylist.value.trim(),

        musicas: coletarMusicas()

    };

    if (!playlist.nome) {

        alert("Informe o nome da playlist.");

        elementos.nomePlaylist.focus();

        return;

    }

    if (playlist.musicas.some(musica => !musica.titulo)) {

        alert("Informe o título de todas as músicas.");

        return;

    }

    const botaoSalvar =
        elementos.formPlaylist.querySelector(
            'button[type="submit"]'
        );

    salvando = true;

    botaoSalvar.disabled = true;

    botaoSalvar.textContent = "Salvando...";

    try {

        if (id) {

            await atualizarPlaylist(id, playlist);

            exibirMensagem(
                "Playlist atualizada com sucesso!"
            );

        } else {

            await criarPlaylist(playlist);

            exibirMensagem(
                "Playlist cadastrada com sucesso!"
            );

        }

        elementos.modalPlaylist.close();

        await carregarPlaylists();

    } catch (erro) {

        alert(erro.message);

    } finally {

        salvando = false;

        botaoSalvar.disabled = false;

        botaoSalvar.textContent = "Salvar playlist";

    }

}



async function editarPlaylist(id) {

    try {

        const playlist = await buscarPlaylist(id);

        elementos.formPlaylist.reset();

        elementos.listaMusicas.replaceChildren();

        elementos.playlistId.value = playlist.id;

        elementos.nomePlaylist.value = playlist.nome;

        elementos.descricaoPlaylist.value =
            playlist.descricao || "";

        elementos.tituloModal.textContent =
            "Editar playlist";

        (playlist.musicas || []).forEach(musica => {

            adicionarMusica(musica);

        });

        elementos.modalPlaylist.showModal();

        elementos.nomePlaylist.focus();

    } catch (erro) {

        exibirMensagem(erro.message, "erro");

    }

}



async function visualizarPlaylist(id) {

    try {

        const playlist = await buscarPlaylist(id);

        elementos.nomeDetalhes.textContent =
            playlist.nome;

        elementos.descricaoDetalhes.textContent =
            playlist.descricao || "Sem descrição";

        elementos.tabelaMusicas.replaceChildren();

        const musicas = playlist.musicas || [];

        if (musicas.length === 0) {

            const linha = document.createElement("tr");

            const coluna = document.createElement("td");

            coluna.colSpan = 5;

            coluna.textContent =
                "Nenhuma música cadastrada.";

            linha.appendChild(coluna);

            elementos.tabelaMusicas.appendChild(linha);

        } else {

            musicas.forEach(musica => {

                const linha =
                    document.createElement("tr");

                const campos = [

                    musica.titulo,
                    musica.artista,
                    musica.album,
                    musica.ano,
                    musica.genero

                ];

                campos.forEach(valor => {

                    const coluna =
                        document.createElement("td");

                    coluna.textContent = valor || "-";

                    linha.appendChild(coluna);

                });

                elementos.tabelaMusicas.appendChild(linha);

            });

        }

        elementos.modalDetalhes.showModal();

    } catch (erro) {

        exibirMensagem(erro.message, "erro");

    }

}



async function removerPlaylist(id) {

    const playlist = playlists.find(
        item => item.id === id
    );

    const nome = playlist?.nome || "esta playlist";

    const confirmado = confirm(
        `Deseja realmente excluir "${nome}"?`
    );

    if (!confirmado) {

        return;

    }

    try {

        await excluirPlaylist(id);

        exibirMensagem(
            "Playlist excluída com sucesso!"
        );

        await carregarPlaylists();

    } catch (erro) {

        exibirMensagem(erro.message, "erro");

    }

}



function configurarEventos() {

    /* CRUD */

    elementos.btnNovaPlaylist.addEventListener(
        "click",
        abrirNovaPlaylist
    );

    document
        .getElementById("btnFecharModal")
        .addEventListener("click", fecharModal);

    document
        .getElementById("btnCancelar")
        .addEventListener("click", fecharModal);

    document
        .getElementById("btnAdicionarMusica")
        .addEventListener("click", () => {

            adicionarMusica();

        });

    document
        .getElementById("btnFecharDetalhes")
        .addEventListener("click", () => {

            elementos.modalDetalhes.close();

        });

    elementos.formPlaylist.addEventListener(
        "submit",
        salvarPlaylist
    );

    elementos.campoPesquisa.addEventListener(
        "input",
        filtrarPlaylists
    );

    elementos.modalPlaylist.addEventListener(
        "cancel",
        evento => {

            if (salvando) {

                evento.preventDefault();

            }

        }
    );

    /* Navegação */

    document
        .querySelectorAll(".menu-item[data-pagina]")
        .forEach(item => {

            item.addEventListener("click", evento => {

                evento.preventDefault();

                navegarPara(item.dataset.pagina);

            });

        });

    window.addEventListener("hashchange", () => {

        exibirPagina(obterPaginaAtual());

    });

    /* Atalhos da página inicial */

    elementos.btnVerPlaylists.addEventListener(
        "click",
        () => navegarPara("playlists")
    );

    elementos.btnCriarPlaylistInicio.addEventListener(
        "click",
        abrirNovaPlaylist
    );

    elementos.btnMinhaContaInicio.addEventListener(
        "click",
        () => navegarPara("conta")
    );

    /* Logout */

    elementos.btnSair.addEventListener(
        "click",
        realizarLogout
    );

    elementos.btnSairConta.addEventListener(
        "click",
        realizarLogout
    );

    /* Revalidar sessão ao restaurar página do cache */

    window.addEventListener("pageshow", evento => {

        if (evento.persisted) {

            window.location.reload();

        }

    });

}




async function iniciarAplicacao() {

    elementos.btnNovaPlaylist.disabled = true;
    elementos.btnCriarPlaylistInicio.disabled = true;
    elementos.btnSair.disabled = true;
    elementos.btnSairConta.disabled = true;

    exibirPagina(obterPaginaAtual());

    const usuarioAutenticado =
        await carregarUsuario();

    if (!usuarioAutenticado) {

        return;

    }

    configurarEventos();

    elementos.btnNovaPlaylist.disabled = false;
    elementos.btnCriarPlaylistInicio.disabled = false;

    await carregarPlaylists();

}

iniciarAplicacao();
