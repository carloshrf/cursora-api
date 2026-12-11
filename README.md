# Cursora API

Backend da aplicação **Cursora**, uma plataforma de gestão acadêmica desenvolvida com Kotlin e Quarkus. A API
disponibiliza os recursos para gerenciamento de alunos, cursos e matrículas, além de registrar as operações realizadas
no sistema para fins de auditoria.

## 🟢 Passos para inicialização do front e backend com Docker + Docker compose

- Primeiramente é importante ter os valores a fornecer para o 0Auth para as chaves no ``./.env``

- ``AUTH0_DOMAIN=``
- ``AUTH0_ISSUER=`` 
- ``AUTH0_AUDIENCE=``

 e no frontend angular, no ``./frontend/src/environments/environment.development.ts``, os valores 
 - ``AUTH0_DOMAIN: ''``
 - ``AUTH0_CLIENT_ID: ''``

As permissões estão logo abaixo, no caso, coordenador recebe:

- create:enrollments
- create:students	
- delete:students	
- read:audit	
- read:courses
- read:enrollments
- read:students 
- update:students 

diretor tem todas as permissões listadas na seção de permissões.

No mais, basta conferir se o docker e o docker compose estão instalados, java configurado e node nas versões descritas nos repositórios.

Executar o

``docker compose up --build``

e esperar que o front e back sejam inicializados completamente.

o front será iniciado no http://localhost:4200
e o backend no http://localhost:8080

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

| Módulo       | Responsabilidade                                         |
|--------------|----------------------------------------------------------|
| `student`    | Gerenciamento de alunos.                                 |
| `course`     | Gerenciamento de cursos.                                 |
| `enrollment` | Gerenciamento das matrículas entre alunos e cursos.      |
| `audit`      | Registro e consulta das operações realizadas no sistema. |
| `shared`     | Componentes e recursos compartilhados.                   |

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

O Quarkus valida os tokens recebidos e utiliza as permissões presentes no access token para controlar o acesso aos
endpoints.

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

| Configuração     | Descrição                                          |
|------------------|----------------------------------------------------|
| PostgreSQL       | URL de conexão, usuário e senha do banco de dados. |
| Redis            | Endereço e porta do servidor Redis.                |
| `AUTH0_ISSUER`   | URL do emissor de tokens do Auth0.                 |
| `AUTH0_AUDIENCE` | Identificador da API cadastrada no Auth0.          |

**Importante:** utilize os valores correspondentes ao seu ambiente. Não versione credenciais, senhas ou outros dados
sensíveis.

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

No PowerShell, configure as variáveis de ambiente equivalentes antes de executar o Gradle Wrapper
(`.\gradlew.bat quarkusDev`).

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

| Tabela        | Descrição                             |
|---------------|---------------------------------------|
| `students`    | Dados dos alunos.                     |
| `courses`     | Dados dos cursos.                     |
| `enrollments` | Relacionamento entre alunos e cursos. |

O Hibernate utiliza validação do schema para verificar a compatibilidade entre as entidades e a estrutura do banco de
dados.

## Endpoints disponíveis

Todos os endpoints estão disponíveis sob o prefixo `/api/v1`.

### Alunos

| Método | Endpoint         | Descrição        |
|--------|------------------|------------------|
| POST   | `/students`      | Cadastrar aluno. |
| GET    | `/students`      | Listar alunos.   |
| GET    | `/students/{id}` | Consultar aluno. |
| PUT    | `/students/{id}` | Atualizar aluno. |
| DELETE | `/students/{id}` | Excluir aluno.   |

### Cursos

| Método | Endpoint                 | Descrição                                                                       |
|--------|--------------------------|---------------------------------------------------------------------------------|
| POST   | `/courses`               | Cadastrar curso.                                                                |
| GET    | `/courses`               | Listar cursos, incluindo a quantidade de alunos matriculados (`studentsCount`). |
| GET    | `/courses/{id}`          | Consultar os dados de um curso.                                                 |
| GET    | `/courses/{id}/students` | Listar todos os alunos matriculados em um curso.                                |
| PUT    | `/courses/{id}`          | Atualizar curso.                                                                |
| DELETE | `/courses/{id}`          | Excluir curso.                                                                  |

### Matrículas

| Método | Endpoint                           | Descrição                      |
|--------|------------------------------------|--------------------------------|
| POST   | `/enrollments`                     | Criar matrícula.               |
| GET    | `/enrollments/course/{courseId}`   | Listar matrículas de um curso. |
| GET    | `/enrollments/student/{studentId}` | Listar matrículas de um aluno. |
| DELETE | `/enrollments/{id}`                | Excluir matrícula.             |

Uma matrícula representa a associação entre um aluno e um curso. Essa associação não possui operação de atualização:
para alterar o relacionamento, é necessário excluir a matrícula existente e criar uma nova.

### Auditoria

| Método | Endpoint | Descrição                         |
|--------|----------|-----------------------------------|
| GET    | `/audit` | Consultar registros de auditoria. |

As operações de criação, atualização e exclusão de alunos, cursos e matrículas geram eventos de auditoria armazenados no
Redis.

### Autenticação

| Método | Endpoint   | Descrição                                                       |
|--------|------------|-----------------------------------------------------------------|
| GET    | `/auth/me` | Consultar informações do usuário autenticado e suas permissões. |

## Permissões

O sistema utiliza permissões configuradas no Auth0.

| Permissão            | Descrição                                  |
|----------------------|--------------------------------------------|
| `read:students`      | Consultar alunos.                          |
| `create:students`    | Cadastrar alunos.                          |
| `update:students`    | Atualizar alunos.                          |
| `delete:students`    | Excluir alunos.                            |
| `read:courses`       | Consultar cursos.                          |
| `create:courses`     | Cadastrar cursos.                          |
| `update:courses`     | Atualizar cursos.                          |
| `delete:courses`     | Excluir cursos.                            |
| `read:enrollments`   | Consultar matrículas.                      |
| `create:enrollments` | Criar matrículas.                          |
| `delete:enrollments` | Excluir matrículas.                        |
| `read:audit`         | Consultar auditoria de forma seletiva.     |
| `read:all-audit`     | Consultar todos os registros de auditoria. |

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

As permissões são verificadas no backend, garantindo que o controle de acesso não dependa exclusivamente da interface
frontend.

## Tratamento de erros

A API possui tratamento global de exceções, utilizando códigos HTTP adequados para representar os resultados das
operações.

| Código HTTP | Significado                                   |
|-------------|-----------------------------------------------|
| 200         | Operação realizada com sucesso.               |
| 201         | Recurso criado com sucesso.                   |
| 400         | Requisição inválida ou erro de validação.     |
| 401         | Usuário não autenticado.                      |
| 403         | Usuário sem permissão para acessar o recurso. |
| 404         | Recurso não encontrado.                       |
| 409         | Conflito de dados ou violação de integridade. |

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