# Cursora API

Backend da aplicação **Cursora**, uma plataforma de gestão acadêmica desenvolvida com Kotlin e Quarkus. A API disponibiliza os recursos para gerenciamento de alunos, cursos e matrículas, além de registrar as operações realizadas no sistema para fins de auditoria.

## Notas do desenvolvedor
Hello, aqui é o Carlos. Vindo para declarar que teve sim utilização da IA. Utilizei o ChatGPT (básico, sem assinatura) com um plugin para auxiliar no desenvolvimento, evitei usar IA diretamente na IDE para evitar que realizasse muitas mudanças fora do escopo que espero que a IA modifique por conta, até porque se trata de um teste.

- Usei IA para ajudar com a cobertura de testes e parte da implementação do 0Auth (nunca havia implementado com java/kotlin). 

- Também utilizei para fazer alguns arcabolços como de alguns controllers e serviços. 

- E por fim, foi necessário para resolver alguns problemas que surgiram na criação do docker compose do projeto empacotado (front e backend), como falhas na build e problemas com a env entre projetos. 

- Apesar do uso da IA teve sim revisão para buscar evitar qualquer desvio nas implementações.

- Escolhi fazer a aplicação como monolito modular, que faz muito mais sentido em cima da proposta do desafio, por ter poucos modulos, poucas operações e poucas lógica de negócio (talvez a parte mais movimentada tenha sido a autenticação), o que deixa a estrutura muito mais enxuta e legivel.

- Optei pelo 0Auth para autenticação pois já tive uma experiencia em uma aplicação web com vue + node. Mesmo nunca tendo feito com Kotlin acho que a curva de aprendizado fica bem menor para execução do teste devido ao fator experiência.

- Escolhi o Redis para fazer o registro de auditorias, pois além de ser dentre as opções o que mais tive experiência, fez sentido para a proposta. Tecnicamente falando o ideal aqui seria entre Cassandra e Mongodb, mas Mongodb na primeira colocação.

- Notei que restou uma validação para impedir que acessos a rotas inexistentes retornassem 500

- Faltou fazer uma integração para utilizar banco e redis de testes na execução de testes e não no próprio banco de dev, o que gera confusão com quantidades de dados massivos gerados no teste.

- Não utilizei o esquema de try e catch para tratar de forma ideal os fluxos de execução

- Não verifiquei o coverage dos testes, então por mais que tenham bastante testes podem ter lógicas que não estão sendo testadas

== Frontend ==

- Para o frontend usei IA para ajudar na estruturação de testes e parte da estilização/design do front. Muito do que precisei foi por necessidade para cumprir com o prazo e buscar entregar o máximo de forma funcional.

- Tive alguns problemas iniciais na versão do Angular que utilizei, a 17, tentei fazer upgrade (já com algumas implementações) e acabei voltando e mantendo a versão 17 devido a alguns conflitos apesar de algumas vulnerabilidades da versão. O correto no caso seria começar na 22 ou alguma versão próxima.

- Não sou a pessoa mais criativa na elaboração de interfaces, então tentei fazer algo muito simples.

- Minha escolha em usar o Css puro ao invés de SCSS ou Sass foi mais pessoal pois gosto e a muito tempo já vinha usando o css utilitário, como o tailwind.


## ⚠️ Importante! ⚠️
Para executar o projeto completo, basta acessar a branch ``front+back`` e ler as instruções no [readme.md](https://github.com/carloshrf/cursora-api/blob/front%2Bback/README.md)

## Tecnologias utilizadas

- Kotlin
- Java 21
- Quarkus 4
- Gradle
- PostgreSQL 16
- Redis 7
- Flyway
- Hibernate ORM
- Auth0 (OAuth 2.0 / OpenID Connect)
- Docker e Docker Compose

## Arquitetura

O projeto utiliza uma arquitetura de monólito modular, organizando as responsabilidades em módulos independentes.

Principais módulos:

| Módulo | Responsabilidade |
|---|---|
| `student` | Gerenciamento de alunos. |
| `course` | Gerenciamento de cursos. |
| `enrollment` | Gerenciamento das matrículas entre alunos e cursos. |
| `audit` | Registro e consulta das operações realizadas no sistema. |
| `shared` | Componentes e recursos compartilhados. |

### Persistência de dados

O projeto utiliza dois mecanismos de armazenamento:

**PostgreSQL**
- Armazenamento de alunos.
- Armazenamento de cursos.
- Armazenamento de matrículas.
- Relacionamentos e restrições de integridade referencial.

**Redis**
- Armazenamento dos registros de auditoria.
- Utilização de uma lista Redis para armazenar os eventos.
- Consulta dos registros em ordem cronológica inversa, apresentando os mais recentes primeiro.

### Autenticação e autorização

A autenticação é realizada pelo Auth0, utilizando tokens JWT.

O Quarkus valida os tokens recebidos e utiliza as permissões presentes no access token para controlar o acesso aos endpoints.

A autorização é baseada em RBAC (Role-Based Access Control).

## Pré-requisitos

Antes de executar o projeto, certifique-se de ter instalado:

- Java 21 LTS.
- Docker.
- Docker Compose.
- Git.

Verifique a instalação do Java:

```bash
java --version
```

Verifique o Docker:

```bash
docker --version
docker compose version
```

## Instalação

Clone o repositório:

```bash
git clone <URL_DO_REPOSITORIO>
```

Acesse a pasta do projeto:

```bash
cd cursora-api-gradle
```

## Configuração do ambiente

O backend utiliza variáveis de ambiente para configuração dos serviços e da autenticação.

Configure o arquivo `.env` na raiz do projeto, conforme as propriedades utilizadas em `application.properties`.

As principais configurações necessárias são:

| Configuração | Descrição |
|---|---|
| PostgreSQL | URL de conexão, usuário e senha do banco de dados. |
| Redis | Endereço e porta do servidor Redis. |
| `AUTH0_ISSUER` | URL do emissor de tokens do Auth0. |
| `AUTH0_AUDIENCE` | Identificador da API cadastrada no Auth0. |

**Importante:** utilize os valores correspondentes ao seu ambiente. Não versione credenciais, senhas ou outros dados sensíveis.

## Executando os serviços com Docker

O projeto utiliza Docker Compose para disponibilizar o PostgreSQL e o Redis.

Na raiz do projeto, execute:

```bash
docker compose up -d
```

Para verificar os containers:

```bash
docker compose ps
```

Para acompanhar os logs:

```bash
docker compose logs -f
```

Para interromper os serviços:

```bash
docker compose down
```

Os dados dos bancos são persistidos por meio de volumes Docker.

## Executando a aplicação localmente

O backend utiliza o Gradle Wrapper, portanto não é necessário instalar o Gradle globalmente.

No Windows, utilizando o powershell, carregue as variáveis do arquivo `.env`:

```bash
set -a
source .env
set +a
```

Em seguida, execute a aplicação em modo de desenvolvimento:

```bash
./gradlew quarkusDev
```

No PowerShell, configure as variáveis de ambiente equivalentes antes de executar o Gradle Wrapper (`.\gradlew.bat quarkusDev`).

A aplicação estará disponível na porta padrão do Quarkus:

```text
http://localhost:8080
```

A API utiliza o prefixo (hardcoded):

```text
/api/v1
```

## Banco de dados e migrations

O projeto utiliza Flyway para gerenciamento e versionamento do schema do PostgreSQL.

As migrations são executadas automaticamente durante a inicialização da aplicação, conforme a configuração do projeto.

As principais tabelas são:

| Tabela | Descrição |
|---|---|
| `students` | Dados dos alunos. |
| `courses` | Dados dos cursos. |
| `enrollments` | Relacionamento entre alunos e cursos. |

O Hibernate utiliza validação do schema para verificar a compatibilidade entre as entidades e a estrutura do banco de dados.

## Endpoints disponíveis

Todos os endpoints estão disponíveis sob o prefixo `/api/v1`.

### Alunos

| Método | Endpoint | Descrição |
|---|---|---|
| POST | `/students` | Cadastrar aluno. |
| GET | `/students` | Listar alunos. |
| GET | `/students/{id}` | Consultar aluno. |
| PUT | `/students/{id}` | Atualizar aluno. |
| DELETE | `/students/{id}` | Excluir aluno. |

### Cursos

| Método | Endpoint | Descrição |
|---|---|---|
| POST | `/courses` | Cadastrar curso. |
| GET | `/courses` | Listar cursos, incluindo a quantidade de alunos matriculados (`studentsCount`). |
| GET | `/courses/{id}` | Consultar os dados de um curso. |
| GET | `/courses/{id}/students` | Listar todos os alunos matriculados em um curso. |
| PUT | `/courses/{id}` | Atualizar curso. |
| DELETE | `/courses/{id}` | Excluir curso. |


### Matrículas

| Método | Endpoint | Descrição |
|---|---|---|
| POST | `/enrollments` | Criar matrícula. |
| GET | `/enrollments/course/{courseId}` | Listar matrículas de um curso. |
| GET | `/enrollments/student/{studentId}` | Listar matrículas de um aluno. |
| DELETE | `/enrollments/{id}` | Excluir matrícula. |

Uma matrícula representa a associação entre um aluno e um curso. Essa associação não possui operação de atualização: para alterar o relacionamento, é necessário excluir a matrícula existente e criar uma nova.

### Auditoria

| Método | Endpoint | Descrição |
|---|---|---|
| GET | `/audit` | Consultar registros de auditoria. |

As operações de criação, atualização e exclusão de alunos, cursos e matrículas geram eventos de auditoria armazenados no Redis.

### Autenticação

| Método | Endpoint | Descrição |
|---|---|---|
| GET | `/auth/me` | Consultar informações do usuário autenticado e suas permissões. |

## Permissões

O sistema utiliza permissões configuradas no Auth0.

| Permissão | Descrição |
|---|---|
| `read:students` | Consultar alunos. |
| `create:students` | Cadastrar alunos. |
| `update:students` | Atualizar alunos. |
| `delete:students` | Excluir alunos. |
| `read:courses` | Consultar cursos. |
| `create:courses` | Cadastrar cursos. |
| `update:courses` | Atualizar cursos. |
| `delete:courses` | Excluir cursos. |
| `read:enrollments` | Consultar matrículas. |
| `create:enrollments` | Criar matrículas. |
| `delete:enrollments` | Excluir matrículas. |
| `read:audit` | Consultar auditoria de forma seletiva. |
| `read:all-audit` | Consultar todos os registros de auditoria. |

### Perfis de acesso

**Coordenador**
- Gerenciamento de alunos.
- Consulta de cursos.
- Gerenciamento de matrículas.
- Consulta de auditoria de alunos e matrículas.

**Diretor**
- Todas as permissões do Coordenador.
- Gerenciamento de cursos.
- Consulta de todos os registros de auditoria.

As permissões são verificadas no backend, garantindo que o controle de acesso não dependa exclusivamente da interface frontend.

## Tratamento de erros

A API possui tratamento global de exceções, utilizando códigos HTTP adequados para representar os resultados das operações.

| Código HTTP | Significado |
|---|---|
| 200 | Operação realizada com sucesso. |
| 201 | Recurso criado com sucesso. |
| 400 | Requisição inválida ou erro de validação. |
| 401 | Usuário não autenticado. |
| 403 | Usuário sem permissão para acessar o recurso. |
| 404 | Recurso não encontrado. |
| 409 | Conflito de dados ou violação de integridade. |

## Build da aplicação

Para compilar o projeto:

```bash
./gradlew build
```

No Windows PowerShell:

```powershell
.\gradlew.bat build
```

## Executando os testes

Execute os testes automatizados:

```bash
./gradlew test
```

No Windows PowerShell:

```powershell
.\gradlew.bat test
```

## Estrutura do projeto

A organização dos pacotes segue a separação modular das responsabilidades:

```text
src/
└── main/
    ├── kotlin/
    │   └── .../
    │       ├── student/
    │       ├── course/
    │       ├── enrollment/
    │       ├── audit/
    │       └── shared/
    │
    └── resources/
        ├── application.properties
        └── db/
            └── migration/
```

## Integração com o frontend

O backend fornece os endpoints consumidos pelo frontend Angular do Cursora.

Por padrão, a aplicação frontend utiliza:

```text
http://localhost:4200
```

Essa origem deve estar autorizada na configuração de CORS do backend.

---

**Cursora API** — Backend da Plataforma de Gestão Acadêmica.
