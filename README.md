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

- `POST /api/v1/users`: criação pública temporária para testes. O corpo contém `email`, `password`, `name`, `status` (`ACTIVE` ou `INACTIVE`) e `accessProfile` (`EMPLOYEE`, `ADMIN` ou `OWNER`). `OWNER` exige `groupId` de um grupo existente; `EMPLOYEE` exige `unitId` de uma unidade existente. `ADMIN` não usa esses campos.
- `POST /api/v1/auth/login`: recebe `email` e `password` e devolve um cookie `namesa_session` HttpOnly válido por 12 horas. Apenas contas ativas podem entrar.
- `GET /api/v1/users/{id}`, `PUT /api/v1/users/{id}` e `DELETE /api/v1/users/{id}`: exigem uma sessão ativa com perfil `ADMIN`. `GET` consulta somente pelo ID.
- Antes de `PUT` ou `DELETE`, faça `GET /api/v1/auth/csrf` e envie o token retornado no cabeçalho `X-XSRF-TOKEN`, junto com os cookies da sessão. O endpoint também define o cookie `XSRF-TOKEN`.

A criação pública permite escolher `ADMIN` apenas nesta fase de testes; ela precisa ser restringida antes de uso real.

No perfil `dev`, a inicialização cria dados fictícios para três restaurantes, sem duplicar registros nem redefinir senhas existentes. Todas as contas abaixo começam com a senha `Teste@123`:

| Grupo | Unidades (CNPJ) | Contas de teste |
| --- | --- | --- |
| Grupo Restaurante Exemplo | Restaurante Demo Centro (`12345678000195`) | `owner.demo@namesa.local`, `employee.demo@namesa.local` |
| Grupo Sabor da Serra | Sabor da Serra Centro (`98765432000198`), Sabor da Serra Norte (`98765432000279`) | `owner.serra@namesa.local`, `employee.serra.centro@namesa.local`, `employee.serra.norte@namesa.local` |
| Bistrô do Porto | Bistrô do Porto (`31415926000171`) | `owner.porto@namesa.local`, `employee.porto@namesa.local` |

O administrador de teste é `admin.demo@namesa.local`. Para consultar os IDs usados em novos cadastros, execute `select id, name from organization_groups` e `select id, name from units` no banco `namesa`.

## Grupos e unidades

- `POST /api/v1/groups` e `POST /api/v1/units`: apenas `ADMIN` cria registros. `PUT` e `DELETE` nessas rotas também são exclusivos de `ADMIN` e exigem o cabeçalho CSRF.
- `GET /api/v1/groups` e `GET /api/v1/groups/{id}`: `ADMIN` vê todos os grupos; `OWNER` vê somente o grupo ligado à sua conta. `EMPLOYEE` não acessa grupos.
- `GET /api/v1/units` e `GET /api/v1/units/{id}`: `ADMIN` vê todas as unidades; `OWNER` vê as do seu grupo; `EMPLOYEE` vê apenas a unidade ligada à sua conta.
- O corpo de unidade contém `groupId`, `slug`, `name`, `cnpj`, `timezone` e `active`. O CNPJ é armazenado sem pontuação, com 14 posições; as 12 primeiras aceitam letras ou números e as duas finais são numéricas. A unidade fictícia usa `12345678000195`.

As entidades e DTOs das demais áreas são o modelo inicial, não contratos REST finais. Regras de transição, migrações completas, isolamento por unidade, Socket.IO e operações de pagamento ainda precisam ser implementados antes de uso real.
