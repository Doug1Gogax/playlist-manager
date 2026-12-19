# 🎵 Playlist Manager

## 📌 Sobre o projeto

## 📌 Sobre o projeto

O Playlist Manager é uma aplicação desenvolvida como parte de um desafio técnico para uma vaga de Desenvolvedor Full Stack Júnior, com o objetivo de demonstrar e fortalecer meus conhecimentos em desenvolvimento de software.

O projeto contou com o auxílio de ferramentas de Inteligência Artificial (IA) e teve como referência o livro **Clean Code**, de Robert C. Martin, buscando aplicar boas práticas de programação, organização, legibilidade e qualidade de código.

Os testes e as validações de software foram realizados aplicando conhecimentos adquiridos na mentoria de testes de software do Júlio de Lima.

Este projeto representa minha evolução profissional, integrando conhecimentos de desenvolvimento Full Stack e Quality Assurance (QA).

## 🚀 Tecnologias utilizadas

### Backend

- Java 25
- Spring Boot
- Spring Security
- Spring Data JPA
- Hibernate
- Maven
- API REST
- BCrypt

### Frontend

- HTML5
- CSS3
- JavaScript

### Banco de dados

- H2 Database
- Banco persistente para desenvolvimento
- Banco em memória para testes automatizados

### Ferramentas

- Git e GitHub
- GitHub Codespaces
- Docker
- Mailpit
- JUnit
- Visual Studio Code

## ⚙️ Funcionalidades

- Cadastro de usuários.
- Autenticação e login.
- Logout e gerenciamento de sessões.
- Criação, edição, listagem e exclusão de playlists.
- Adição e remoção de músicas.
- Isolamento de playlists por usuário.
- Validação de playlists duplicadas.
- Recuperação de senha por e-mail em ambiente de desenvolvimento.
- Tokens de recuperação com validade de 15 minutos e utilização única.
- Invalidação de sessões anteriores após a redefinição de senha.
- Proteção contra requisições CSRF.

## 📂 Estrutura do projeto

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

## 💻 Como executar o projeto

### 1. Pré-requisitos

Certifique-se de possuir as seguintes ferramentas:

- Java 25
- Git
- Docker
- Navegador web

O projeto também pode ser executado utilizando o GitHub Codespaces.

O Maven Wrapper já está disponível no projeto.

### 2. Clonar o repositório

```bash
git clone https://github.com/Doug1Gogax/playlist-manager.git

cd playlist-manager
```

### 3. Configurar o Mailpit

O Mailpit é utilizado para simular o recebimento de e-mails de recuperação de senha durante o desenvolvimento.

```bash
docker run -d \
  --name playlist-mailpit \
  --restart unless-stopped \
  -p 127.0.0.1:1025:1025 \
  -p 127.0.0.1:8025:8025 \
  axllent/mailpit:latest
```

Caso o container já exista, execute:

```bash
docker start playlist-mailpit
```

A interface do Mailpit estará disponível em:

http://localhost:8025

### 4. Executar o backend

```bash
cd backend

./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

### 5. Acessar a aplicação

Abra o navegador e acesse:

http://localhost:8080

O frontend é disponibilizado pelo próprio Spring Boot, não sendo necessário iniciar um servidor frontend separado.

### 6. Executar no GitHub Codespaces

Antes de iniciar o Spring Boot, configure a URL utilizada nos links de recuperação de senha:

```bash
export APP_URL_BASE="https://${CODESPACE_NAME}-8080.${GITHUB_CODESPACES_PORT_FORWARDING_DOMAIN}"
```

Execute o backend utilizando o perfil de desenvolvimento:

```bash
cd /workspaces/playlist-manager/backend

./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

Na aba Ports do Codespaces, acesse as seguintes portas:

| Porta | Serviço |
|---|---|
| 8080 | Playlist Manager |
| 8025 | Mailpit |

Mantenha as portas privadas. A porta SMTP 1025 não precisa ser encaminhada.

## 🔐 Recuperação de senha

Para testar a recuperação de senha:

1. Acesse a tela de login.
2. Clique em Esqueci minha senha.
3. Informe o e-mail de um usuário cadastrado.
4. Acesse a interface do Mailpit.
5. Abra o e-mail de recuperação.
6. Acesse o link recebido.
7. Cadastre e confirme a nova senha.
8. Realize o login com a nova senha.

O Mailpit simula o recebimento de e-mails e não realiza entregas para caixas de e-mail reais.

A funcionalidade de recuperação está configurada exclusivamente para o ambiente de desenvolvimento.

## 🧪 Testes e qualidade de software

Para compilar, executar os testes automatizados e empacotar o projeto:

```bash
cd backend

./mvnw clean verify
```

Para verificar a sintaxe dos arquivos JavaScript, execute na raiz do projeto:

```bash
for arquivo in frontend/js/*.js
do
    node --check "$arquivo"
done
```

A verificação do JavaScript requer o Node.js instalado.

### Resultados das validações

| Categoria | Resultado |
|---|---|
| Testes funcionais e segurança | 15/15 |
| Testes de integração | 6/6 |
| Testes E2E | 13/13 |
| Testes de regressão | 23/23 |
| Validação de sintaxe JavaScript | 4/4 |
| Teste automatizado JUnit | 1/1 |
| Build Maven | BUILD SUCCESS |

**Total: 62 verificações aprovadas.**

Os resultados representam verificações acumuladas, incluindo cenários sobrepostos, testes manuais e automatizados.

O teste JUnit atual valida a inicialização do contexto do Spring Boot utilizando um banco H2 em memória, isolado do banco de desenvolvimento.

## 📚 Conhecimentos aplicados

Durante o desenvolvimento deste projeto, foram praticados os seguintes conceitos:

- Programação Orientada a Objetos.
- Arquitetura em camadas.
- Desenvolvimento de APIs REST.
- Integração entre frontend e backend.
- Persistência de dados.
- Autenticação e autorização.
- Segurança de aplicações web.
- Validação de regras de negócio.
- Tratamento de exceções.
- Testes funcionais e automatizados.
- Versionamento com Git.
- Gerenciamento de branches e Pull Requests.

## 🔮 Próximas melhorias

- Documentação da API com Swagger.
- Testes de API utilizando Postman.
- Ampliação dos testes automatizados com JUnit.
- Automação E2E.
- Testes de performance.
- Pipeline de integração contínua com GitHub Actions.
- Integração com um serviço real de envio de e-mails.
- Melhorias de segurança e preparação para produção.
- Implantação da aplicação.

## 👨‍💻 Autor

**Douglas Willian**

Projeto desenvolvido para aprendizado, prática e evolução dos conhecimentos em desenvolvimento Full Stack e qualidade de software.

GitHub: https://github.com/Doug1Gogax

---

Projeto educacional em constante evolução.