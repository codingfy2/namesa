# namesa API

API Spring Boot do cardápio digital. Este repositório contém somente o back-end.

## Requisitos

- JDK 21
- PostgreSQL local, bases `namesa` e `cardapio_test`
- Maven Wrapper incluído na raiz

## Desenvolvimento local

Crie as bases e um usuário local no PostgreSQL. Configure `DB_USER` e `DB_PASSWORD` no ambiente. O perfil `dev` usa `namesa` e o perfil `test` usa `cardapio_test`. Ajuste as URLs por `DB_URL` e `TEST_DB_URL` se necessário.

```bash
SPRING_PROFILES_ACTIVE=dev ./mvnw spring-boot:run
```

O endpoint `GET /api/v1/health` responde sem consultar o banco.

## Usuários e autenticação

- `POST /api/v1/users`: criação pública temporária para testes. O corpo contém `email`, `password`, `name`, `status` (`ACTIVE` ou `INACTIVE`) e `accessProfile` (`EMPLOYEE`, `ADMIN` ou `OWNER`).
- `POST /api/v1/auth/login`: recebe `email` e `password` e devolve um cookie `namesa_session` HttpOnly válido por 12 horas. Apenas contas ativas podem entrar.
- `GET /api/v1/users/{id}`, `PUT /api/v1/users/{id}` e `DELETE /api/v1/users/{id}`: exigem uma sessão ativa com perfil `ADMIN`. `GET` consulta somente pelo ID.
- Antes de `PUT` ou `DELETE`, faça `GET /api/v1/auth/csrf` e envie o token retornado no cabeçalho `X-XSRF-TOKEN`, junto com os cookies da sessão. O endpoint também define o cookie `XSRF-TOKEN`.

A criação pública permite escolher `ADMIN` apenas nesta fase de testes; ela precisa ser restringida antes de uso real.

As entidades e DTOs das demais áreas são o modelo inicial, não contratos REST finais. Regras de transição, migrações completas, isolamento por unidade, Socket.IO e operações de pagamento ainda precisam ser implementados antes de uso real.
