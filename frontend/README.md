# Cursora Frontend

Frontend da aplicação **Cursora**, uma plataforma de gestão acadêmica desenvolvida com Angular. O sistema permite o gerenciamento de alunos, cursos e matrículas, além da consulta de registros de auditoria.

### Notas do Desenvolvedor
Olá, aqui quem fala é o Carlos! Venho declarar o uso de IA para ajudar na estruturação de testes e parte da estilização/design do front. Muito do que precisei foi por necessidade para cumprir com o prazo e buscar entregar tudo de forma funcional. Utilizei o ChatGPT com um plugin para auxiliar no desenvolvimento, evitei usar IA diretamente na IDE para evitar que realizasse muitas mudanças fora do escopo que espero que a IA modifique por conta, até porque se trata de um teste.

Tive alguns problemas iniciais na versão do Angular que utilizei, a 17, tentei fazer upgrade (já com algumas implementações) e acabei voltando e mantendo a versão 17 devido a alguns conflitos apesar de algumas vulnerabilidades da versão. O correto no caso seria começar na 22 ou alguma versão próxima.

## Tecnologias utilizadas

- Angular 17.3.12
- TypeScript
- Auth0 Angular SDK
- RxJS
- HTML5 e CSS3

## Pré-requisitos

Antes de executar o projeto, certifique-se de ter instalado:

- [Node.js 22 LTS](https://nodejs.org/)
- [npm](https://www.npmjs.com/)
- [Angular CLI 17](https://angular.dev/tools/cli)

Verifique as versões instaladas:

```bash
node --version
npm --version
ng version
```

## Instalação

Clone o repositório:

```bash
git clone <URL_DO_REPOSITORIO>
```

Acesse o projeto:

```bash
cd cursora-frontend
```

Instale as dependências:

```bash
npm install
```

## Configuração do ambiente

Antes de executar a aplicação, configure as variáveis de ambiente utilizadas pela integração com a API e com o Auth0.

Localize os arquivos de ambiente:

```text
src/
└── environments/
    ├── environment.ts
    └── environment.development.ts
```

Configure os valores necessários conforme o ambiente:

| Variável | Descrição |
|---|---|
| `API_URL` | URL base da API backend |
| `AUTH0_DOMAIN` | Domínio da aplicação Auth0 |
| `AUTH0_CLIENT_ID` | Client ID da aplicação Auth0 |
| `AUTH0_AUDIENCE` | Identificador da API no Auth0 |
| `AUTH0_SCOPE` | Escopos solicitados durante a autenticação |

Exemplo de configuração:

```typescript
export const environment = {
  production: false,
  API_URL: 'http://localhost:8080/api/v1',
  AUTH0_DOMAIN: '<SEU_DOMINIO_AUTH0>',
  AUTH0_CLIENT_ID: '<SEU_CLIENT_ID>',
  AUTH0_AUDIENCE: '<IDENTIFICADOR_DA_API>',
  AUTH0_SCOPE: 'openid profile email'
};
```

### Configuração do Auth0

No painel do Auth0, configure a aplicação SPA com as seguintes URLs para desenvolvimento local:

| Configuração | URL |
|---|---|
| Allowed Callback URLs | `http://localhost:4200` |
| Allowed Logout URLs | `http://localhost:4200` |
| Allowed Web Origins | `http://localhost:4200` |

A aplicação utiliza o Auth0 para autenticação e controle de acesso baseado em permissões (RBAC).

## Executando a aplicação

Certifique-se de que o backend do Cursora esteja em execução e acessível pela URL configurada em `API_URL`.

Inicie o servidor de desenvolvimento:

```bash
npm run start
```

A aplicação estará disponível em:

```text
http://localhost:4200
```

## Executando os testes

Execute os testes unitários:

```bash
npx ng test
```

Para executar os testes uma única vez, sem manter o modo de observação:

```bash
npx ng test --watch=false
```

## Build de produção

Para gerar a versão de produção:

```bash
npx ng build
```

Os arquivos compilados serão gerados no diretório:

```text
dist/cursora-frontend/
```

## Funcionalidades

- **Autenticação:** login e logout utilizando Auth0.
- **Alunos:** cadastro, consulta, atualização e exclusão.
- **Cursos:** cadastro, consulta, atualização e exclusão, conforme as permissões do usuário.
- **Matrículas:** associação de alunos a cursos, consulta e exclusão.
- **Auditoria:** consulta dos registros de operações realizadas no sistema.
- **Controle de acesso:** exibição de funcionalidades conforme as permissões do usuário autenticado.
- **Interface responsiva:** adaptação para diferentes tamanhos de tela.

## Perfis de acesso

O sistema possui dois perfis principais:

| Perfil | Permissões |
|---|---|
| Coordenador | Gerenciamento de alunos, matrículas e consulta de auditoria permitida. |
| Diretor | Todas as funcionalidades do Coordenador, além do gerenciamento de cursos e acesso completo à auditoria. |

As permissões são definidas no Auth0 e validadas também pelo backend.

---

**Cursora** — Plataforma de Gestão Acadêmica.
