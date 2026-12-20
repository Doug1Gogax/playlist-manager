# 🎵 Playlist Manager

## Sobre o projeto

O Playlist Manager foi desenvolvido como parte de um desafio técnico
para uma vaga de Desenvolvedor Full Stack Júnior.

O objetivo do projeto é colocar em prática meus conhecimentos em
desenvolvimento de software, criando uma aplicação que permite
gerenciar playlists e músicas.

Durante o desenvolvimento, utilizei ferramentas de Inteligência
Artificial como apoio nos estudos e na resolução de dúvidas.
Também utilizei como referência o livro Clean Code, de Robert C. Martin,
buscando melhorar a organização e a leitura do código.

Para os testes, apliquei conhecimentos adquiridos na mentoria
de testes de software do Júlio de Lima.

Como desenvolvedor em formação, este projeto foi uma oportunidade
de aprender novos conceitos e melhorar meus conhecimentos na prática.

## Tecnologias utilizadas

### Backend

- Java 25
- Spring Boot
- Spring Security
- Spring Data JPA
- Hibernate
- Maven
- BCrypt

### Frontend

- HTML
- CSS
- JavaScript

### Banco de dados

- H2 Database

### Ferramentas

- Git e GitHub
- GitHub Codespaces
- Docker
- Mailpit
- JUnit
- Visual Studio Code

## Funcionalidades

- Cadastro de usuários.
- Login e logout.
- Criação, edição e exclusão de playlists.
- Listagem de playlists.
- Adição e remoção de músicas.
- Cada usuário possui suas próprias playlists.
- Validação de playlists duplicadas.
- Recuperação de senha por e-mail.
- Link de recuperação de senha válido por 15 minutos.
- Encerramento das sessões anteriores após a alteração da senha.
- Proteção contra requisições CSRF.

## Estrutura do projeto

O projeto foi dividido em duas partes: backend e frontend,
buscando manter uma organização que facilite a manutenção do código.

```text
playlist-manager/
├── backend/
│   ├── src/
│   │   ├── main/
│   │   └── test/
│   ├── data/
│   ├── mvnw
│   └── pom.xml
├── frontend/
│   ├── css/
│   ├── js/
│   ├── index.html
│   ├── login.html
│   ├── cadastro.html
│   ├── esqueci-senha.html
│   └── redefinir-senha.html
├── .gitignore
└── README.md
```

## Como executar o projeto

### 1. Pré-requisitos

- Java 25
- Git
- Docker
- Navegador web

Também é possível executar o projeto pelo GitHub Codespaces.

Não é necessário instalar o Maven separadamente, pois o projeto
já possui o Maven Wrapper.

### 2. Clonar o repositório

```bash
git clone https://github.com/Doug1Gogax/playlist-manager.git

cd playlist-manager
```

### 3. Iniciar o Mailpit

O Mailpit foi utilizado para simular o recebimento de e-mails
na funcionalidade de recuperação de senha.

```bash
docker run -d \
  --name playlist-mailpit \
  --restart unless-stopped \
  -p 127.0.0.1:1025:1025 \
  -p 127.0.0.1:8025:8025 \
  axllent/mailpit:latest
```

Caso o container já tenha sido criado:

```bash
docker start playlist-mailpit
```

Para acessar os e-mails:

http://localhost:8025

### 4. Executar a aplicação

```bash
cd backend

./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

Após iniciar a aplicação, acesse:

http://localhost:8080

Não é necessário iniciar o frontend separadamente.

### 5. Executar pelo GitHub Codespaces

Configure a URL para que os links de recuperação de senha
funcionem corretamente:

```bash
export APP_URL_BASE="https://${CODESPACE_NAME}-8080.${GITHUB_CODESPACES_PORT_FORWARDING_DOMAIN}"
```

Inicie o Mailpit conforme o passo 3 e execute a aplicação:

```bash
cd /workspaces/playlist-manager/backend

./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

Na aba Ports, estarão disponíveis os seguintes serviços:

| Porta | Serviço |
|---|---|
| 8080 | Playlist Manager |
| 8025 | Mailpit |

Mantenha as portas privadas.

## Recuperação de senha

Para testar essa funcionalidade:

1. Acesse a tela de login.
2. Clique em "Esqueci minha senha".
3. Informe o e-mail cadastrado.
4. Acesse o Mailpit.
5. Abra o e-mail de recuperação.
6. Clique no link recebido.
7. Cadastre uma nova senha.
8. Realize o login novamente.

O envio de e-mails é simulado pelo Mailpit e funciona apenas
no ambiente de desenvolvimento.

## Testes realizados

Durante o desenvolvimento, realizei testes para verificar
o funcionamento da aplicação, identificar possíveis erros
e validar as regras de negócio.

### Executar os testes automatizados

```bash
cd backend

./mvnw clean verify
```

### Verificar os arquivos JavaScript

Na raiz do projeto, execute:

```bash
for arquivo in frontend/js/*.js
do
    node --check "$arquivo"
done
```

Para essa verificação, é necessário ter o Node.js instalado.

### Resultados

| Validação | Resultado |
|---|---|
| Testes funcionais e segurança | 15/15 |
| Testes de integração | 6/6 |
| Testes E2E | 13/13 |
| Testes de regressão | 23/23 |
| Validação JavaScript | 4/4 |
| Teste automatizado JUnit | 1/1 |
| Build Maven | Sucesso |

**Total: 62 verificações aprovadas.**

Esse total considera as verificações realizadas durante
o desenvolvimento, incluindo testes manuais, automatizados
e cenários testados novamente.

O teste automatizado com JUnit verifica a inicialização
da aplicação utilizando um banco de dados H2 em memória,
sem alterar os dados do ambiente de desenvolvimento.

## O que aprendi com o projeto

Durante o desenvolvimento, pude praticar e melhorar
meus conhecimentos nos seguintes assuntos:

- Programação Orientada a Objetos.
- Organização de código.
- Desenvolvimento de APIs.
- Comunicação entre frontend e backend.
- Banco de dados.
- Autenticação e segurança.
- Validação de regras de negócio.
- Tratamento de erros.
- Testes de software.
- Versionamento com Git e GitHub.

## Próximas melhorias

Algumas melhorias que pretendo desenvolver futuramente:

- Documentar a API com Swagger.
- Realizar testes de API com Postman.
- Aumentar a cobertura de testes com JUnit.
- Automatizar os testes E2E.
- Realizar testes de performance.
- Configurar o GitHub Actions.
- Integrar um serviço real de envio de e-mails.
- Publicar a aplicação.

## Referências e apoio

- Livro Clean Code — Robert C. Martin.
- Mentoria de testes de software — Júlio de Lima.
- Ferramentas de Inteligência Artificial como apoio ao aprendizado.

## Autor

**Douglas Willian**

Desenvolvedor Full Stack Júnior em formação, com conhecimentos
em testes de software e interesse em desenvolvimento e qualidade
de software.

GitHub: https://github.com/Doug1Gogax

---

Projeto desenvolvido como parte de um desafio técnico
e em constante evolução.