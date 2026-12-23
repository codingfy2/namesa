# namesa API

API Spring Boot do cardápio digital. Este repositório contém somente o back-end.

## Requisitos

- JDK 21
- PostgreSQL local, bases `cardapio_dev` e `cardapio_test`
- Maven Wrapper incluído na raiz

## Desenvolvimento local

Crie as bases e um usuário local no PostgreSQL. Configure `DB_USER` e `DB_PASSWORD` no ambiente. O perfil `dev` usa `cardapio_dev` e o perfil `test` usa `cardapio_test`. Ajuste as URLs por `DB_URL` e `TEST_DB_URL` se necessário.

```bash
SPRING_PROFILES_ACTIVE=dev ./mvnw spring-boot:run
```

O endpoint `GET /api/v1/health` responde sem consultar o banco; os demais endpoints ainda não foram implementados.

As entidades e DTOs são o modelo inicial, não contratos REST finais. Regras de transição, autenticação de usuários, migrações completas, isolamento por unidade, Socket.IO e operações de pagamento ainda precisam ser implementados antes de uso real.
