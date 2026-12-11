# Cursora - ambiente Docker de desenvolvimento

Este Compose inicia PostgreSQL, Redis, API Quarkus em `quarkusDev` e Angular em `ng serve` com configuração `development`. Não executa build Angular de produção nem usa Nginx.

## Arquivos

Copie `compose.yaml`, `Dockerfile` e `.dockerignore` para a raiz do repositório backend. Copie `frontend/Dockerfile` para `frontend/Dockerfile`. O arquivo `application.properties` deste pacote substitui `src/main/resources/application.properties`.

## Variáveis de ambiente

Mantenha seu `.env` na raiz. Ele precisa conter, no mínimo:

```dotenv
AUTH0_ISSUER=https://SEU_TENANT.auth0.com/
AUTH0_AUDIENCE=https://api.cursora.local
```

Mantenha também as variáveis de banco já usadas pelo seu projeto, se tiver alterado os valores padrão (`DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`). Não compartilhe o `.env`.

## Iniciar

Na raiz do projeto:

```bash
docker compose up --build
```

A aplicação ficará disponível em:

- Frontend Angular: http://localhost:4200
- API Quarkus: http://localhost:8080/api/v1
- PostgreSQL: localhost:5432
- Redis: localhost:6379
- Debug remoto JVM: localhost:5005

O Angular usa `environment.development.ts`, que deve manter `API_URL: 'http://localhost:8080/api/v1'`. Essa URL é acessada pelo navegador do host; por isso `localhost` está correto. O CORS do perfil `%dev` no Quarkus permite `http://localhost:4200`.

## Comandos úteis

```bash
# Iniciar em segundo plano
docker compose up --build -d

# Acompanhar logs
docker compose logs -f backend frontend

# Parar sem apagar os dados
docker compose down

# Reinstalar dependências do frontend
docker compose exec frontend npm install
```

O backend monta a pasta raiz no container, permitindo hot reload do Quarkus. O frontend monta `./frontend`, permitindo atualização automática do Angular. Os volumes `postgres_data` e `redis_data` preservam os dados entre reinicializações. **Não use `docker compose down -v`**, a menos que queira apagar esses dados.

O serviço frontend executa `npm install` ao iniciar e depois `ng serve --configuration development`. O erro anterior da etapa `npm run build -- --configuration production` deixa de ocorrer porque essa etapa não existe mais neste ambiente. Se houver erro de TypeScript ou template, o `ng serve` exibirá o diagnóstico real nos logs do container.
