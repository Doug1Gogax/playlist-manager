# 🎵 Playlist Manager

![Java](https://img.shields.io/badge/Java-25-orange)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-Backend-green)
![JavaScript](https://img.shields.io/badge/JavaScript-Frontend-yellow)
![H2](https://img.shields.io/badge/Database-H2-blue)

## Sobre o projeto

O Playlist Manager foi desenvolvido como parte de um desafio técnico para uma vaga de Desenvolvedor Full Stack Júnior.

A aplicação permite o gerenciamento de playlists e músicas, integrando uma API REST desenvolvida em Java com uma interface web, banco de dados e mecanismos de autenticação e segurança.

Durante o desenvolvimento, utilizei ferramentas de Inteligência Artificial como apoio ao aprendizado, à implementação e à resolução de problemas, além do livro Clean Code, de Robert C. Martin, como referência para organização, legibilidade e manutenção do código.

Na etapa de testes, apliquei conhecimentos adquiridos na mentoria de testes de software do Júlio de Lima.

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

- HTML5
- CSS3
- JavaScript

### Banco de dados

- H2 Database

### Testes de software

- JUnit
- Mockito
- Postman
- Newman
- Testes funcionais manuais

### Ferramentas de desenvolvimento

- Git e GitHub
- GitHub Codespaces
- Docker
- Mailpit
- Visual Studio Code

## Arquitetura

O projeto utiliza uma arquitetura em camadas, buscando separar responsabilidades e facilitar a manutenção e a testabilidade do código.

| Camada | Responsabilidade |
|---|---|
| Controller | Recebimento das requisições HTTP |
| Service | Regras de negócio |
| Repository | Comunicação com o banco de dados |
| Model | Representação das entidades |
| DTO | Transferência de dados |
| Security | Autenticação e autorização |
| Exception | Tratamento de erros |

O frontend foi desenvolvido utilizando HTML, CSS e JavaScript puro, priorizando os fundamentos do desenvolvimento web, a manipulação do DOM e a comunicação com APIs REST por meio da Fetch API.

## Funcionalidades

- Cadastro de usuários.
- Login e logout.
- Criação, consulta, edição e exclusão de playlists.
- Pesquisa de playlists.
- Adição e remoção de músicas.
- Alteração do nome e da descrição das playlists.
- Validação de playlists duplicadas.
- Gerenciamento individual das playlists por usuário.
- Consulta dos dados da conta.
- Recuperação de senha por e-mail.

## Segurança

A aplicação possui os seguintes mecanismos de segurança:

- Autenticação baseada em sessão.
- Autorização de acesso aos recursos.
- Hash de senhas utilizando BCrypt.
- Proteção contra requisições CSRF.
- Isolamento das playlists por usuário.
- Validação dos dados recebidos.
- Token de recuperação de senha com validade de 15 minutos.
- Invalidação do token após sua utilização.
- Encerramento das sessões anteriores após a redefinição da senha.

## Documentação da API REST

### Playlists

| Método | Endpoint | Descrição | HTTP |
|---|---|---|---|
| POST | `/lists` | Criar playlist | 201 |
| GET | `/lists` | Listar playlists do usuário | 200 |
| GET | `/lists/{listName}` | Consultar playlist pelo nome | 200 |
| PUT | `/lists/{listName}` | Atualizar playlist pelo nome | 200 |
| DELETE | `/lists/{listName}` | Excluir playlist pelo nome | 204 |

O endpoint PUT foi implementado como funcionalidade complementar ao desafio técnico.

Os endpoints de playlists exigem autenticação.

### Exemplo de requisição

POST `/lists`

```json
{
  "nome": "Rock Nacional",
  "descrição": "Minhas músicas favoritas",
  "músicas": [
    {
      "titulo": "Tempo Perdido",
      "artista": "Legião Urbana",
      "album": "Dois",
      "ano": "1986",
      "genero": "Rock"
    }
  ]
}
```

Ao criar uma playlist com sucesso, a API retorna o status HTTP 201 Created, o conteúdo da playlist e o cabeçalho Location com a referência ao recurso criado.

### Autenticação

| Método | Endpoint | Descrição |
|---|---|---|
| GET | `/auth/csrf` | Obter token CSRF |
| POST | `/auth/cadastro` | Cadastrar usuário |
| POST | `/auth/login` | Autenticar usuário |
| GET | `/auth/me` | Consultar usuário autenticado |
| POST | `/auth/logout` | Encerrar sessão |
| POST | `/auth/esqueci-senha` | Solicitar recuperação de senha |
| POST | `/auth/redefinir-senha` | Redefinir senha |

### Tratamento de respostas HTTP

| Código | Descrição |
|---|---|
| 200 | Requisição realizada com sucesso |
| 201 | Recurso criado |
| 204 | Operação concluída sem conteúdo |
| 400 | Dados inválidos |
| 401 | Usuário não autenticado |
| 403 | Acesso proibido |
| 404 | Recurso não encontrado |
| 409 | Conflito de dados |

## Estrutura do projeto

```text
playlist-manager/
├── backend/
│   ├── src/
│   │   ├── main/
│   │   └── test/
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
├── postman/
│   ├── collections/
│   └── environments/
├── .gitignore
└── README.md
```

O banco de dados do ambiente de desenvolvimento é criado localmente e não é versionado no Git.

## Como executar o projeto

### 1. Pré-requisitos

- Java 25
- Git
- Navegador web
- Docker — para testar a recuperação de senha
- Node.js e npm — para executar os testes Newman

Também é possível executar o projeto pelo GitHub Codespaces.

Não é necessário instalar o Maven separadamente, pois o projeto utiliza o Maven Wrapper.

### 2. Clonar o repositório

```bash
git clone https://github.com/Doug1Gogax/playlist-manager.git

cd playlist-manager
```

### 3. Executar a aplicação

```bash
cd backend

./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

Acesse:

http://localhost:8080

O frontend é disponibilizado pelo próprio Spring Boot, não sendo necessário iniciar um servidor separado.

No primeiro acesso, realize o cadastro de um usuário.

### 4. Configurar o Mailpit (opcional)

O Mailpit permite testar o fluxo de recuperação de senha sem utilizar um serviço real de envio de e-mails.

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

Interface de e-mails:

http://localhost:8025

### 5. Executar pelo GitHub Codespaces

Configure a URL utilizada nos links de recuperação de senha:

```bash
export APP_URL_BASE="https://${CODESPACE_NAME}-8080.${GITHUB_CODESPACES_PORT_FORWARDING_DOMAIN}"
```

Execute a aplicação:

```bash
cd /workspaces/playlist-manager/backend

./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

Na aba Ports, acesse os serviços:

| Porta | Serviço |
|---|---|
| 8080 | Playlist Manager |
| 8025 | Mailpit, quando iniciado |

Mantenha as portas privadas.

## Recuperação de senha

Com o Mailpit em execução:

1. Acesse a tela de login.
2. Clique em "Esqueci minha senha".
3. Informe o e-mail cadastrado.
4. Acesse a interface do Mailpit.
5. Abra o e-mail de recuperação.
6. Acesse o link recebido.
7. Cadastre uma nova senha.
8. Realize o login novamente.

O envio de e-mails é simulado e destinado exclusivamente ao ambiente de desenvolvimento.

## Testes de software

A estratégia de testes contempla testes unitários, inicialização do contexto Spring, testes automatizados de API e validações funcionais manuais.

### Testes unitários — JUnit e Mockito

Foram implementados testes para validar:

- Criação de playlists.
- Validação de nomes inválidos.
- Prevenção de playlists duplicadas.
- Consulta de playlists.
- Atualização e exclusão de playlists.
- Cadastro de usuários.
- Validação de senhas.
- Normalização de textos e e-mails.
- Regras de acesso de usuários ativos.

Para executar os testes:

```bash
cd backend

./mvnw clean verify
```

O teste de inicialização do Spring Boot utiliza um banco H2 em memória, sem alterar os dados do ambiente de desenvolvimento.

### Testes de API — Postman

A coleção e o ambiente estão disponíveis no repositório:

```text
postman/collections/PlaylistManager.postman_collection.json

postman/environments/PlaylistManager.postman_environment.json
```

Para executar pelo Postman:

1. Importe a coleção.
2. Importe o ambiente.
3. Selecione o ambiente importado.
4. Configure a variável baseUrl.
5. Mantenha os cookies habilitados.
6. Execute a coleção na ordem apresentada.

A coleção utiliza dados fictícios e gera um novo e-mail de teste a cada execução completa.

### Execução automatizada — Newman

Com o backend em execução, utilize outro terminal na raiz do projeto:

```bash
npx --yes newman run \
postman/collections/PlaylistManager.postman_collection.json \
-e postman/environments/PlaylistManager.postman_environment.json \
--env-var "baseUrl=http://localhost:8080"
```

Os testes validam os códigos HTTP, autenticação, contrato JSON, criação, consulta, atualização, renomeação e exclusão de playlists.

### Validação dos arquivos JavaScript

Na raiz do projeto:

```bash
for arquivo in frontend/js/*.js
do
    node --check "$arquivo"
done
```

### Resultados dos testes

| Categoria | Executados | Aprovados | Falhas |
|---|---:|---:|---:|
| Testes unitários | 30 | 30 | 0 |
| Inicialização do Spring Boot | 1 | 1 | 0 |
| Testes funcionais manuais | 14 | 14 | 0 |
| Requisições Postman/Newman | 18 | 18 | 0 |
| Asserções Postman/Newman | 27 | 27 | 0 |

**Build Maven: concluído com sucesso.**

Os resultados representam as execuções realizadas durante a validação do projeto. A taxa de aprovação não representa uma medição de cobertura de código.

## Aprendizados

Durante o desenvolvimento, foram aplicados e aprimorados conhecimentos em:

- Programação Orientada a Objetos.
- Arquitetura em camadas.
- Desenvolvimento de APIs REST.
- Integração entre frontend e backend.
- Persistência de dados com JPA.
- Autenticação e autorização.
- Tratamento de exceções.
- Organização e legibilidade do código.
- Testes unitários e automatizados de API.
- Versionamento de código.

## Limitações e próximas melhorias

O projeto foi desenvolvido para fins de avaliação técnica e aprendizado, não sendo destinado ao uso em produção.

O frontend utiliza JavaScript puro, sem frameworks como Angular ou Vue. Como os endpoints identificam playlists pelo nome na URL, determinados caracteres especiais podem apresentar restrições de roteamento.

Melhorias planejadas:

- Documentação da API com Swagger/OpenAPI.
- Ampliação e medição da cobertura de testes.
- Automação de testes E2E.
- Testes de carga e desempenho.
- Integração contínua com GitHub Actions.
- Integração com um serviço real de envio de e-mails.
- Preparação e publicação em ambiente de produção.

## Referências e apoio

- Clean Code — Robert C. Martin.
- Mentoria de testes de software — Júlio de Lima.
- Documentação oficial do Java e Spring.
- Ferramentas de Inteligência Artificial como apoio ao desenvolvimento e aprendizado.

## Autor

**Douglas Willian**

Desenvolvedor Full Stack Júnior em formação, com conhecimentos em testes de software e interesse em desenvolvimento e qualidade de software.

GitHub: https://github.com/Doug1Gogax

---

Projeto desenvolvido como parte de um desafio técnico para uma oportunidade de Desenvolvimento Full Stack Júnior.