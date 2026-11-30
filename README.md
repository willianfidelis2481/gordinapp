# GordinApp

Sistema web para controle de saída, devolução e acerto dos carrinhos do **Picolé do Gordin**.
Projeto acadêmico do curso de Análise e Desenvolvimento de Sistemas – UNIFACISA.

**Autores:** Willian Fernando Charro Fidelis · Joshe Lucas Morais Soares
**Professor:** Jeremias Dinamerico Serafim de Araujo

## Arquitetura

Monólito modular em camadas: SPA em React → API REST em Spring Boot → PostgreSQL,
publicados com Docker Compose em um servidor VPS. Diagramas em `docs/diagramas`.

```
gordinapp/
├── backend/                  API REST (Java 21 + Spring Boot 4)
│   ├── src/main/java/br/com/picoledogordin/gordinapp/
│   │   ├── cadastro/         produtos, vendedores, carrinhos
│   │   ├── operacao/         saídas e devoluções
│   │   ├── financeiro/       acertos e pagamentos
│   │   ├── relatorio/        painel do dia e relatórios
│   │   ├── publico/          página pública do carrinho (NFC)
│   │   ├── seguranca/        autenticação JWT e perfis
│   │   └── compartilhado/    exceções e utilitários
│   └── src/main/resources/
│       ├── application.yml
│       └── db/migration/     scripts Flyway (V1__esquema_inicial.sql)
├── frontend/                 SPA (React + Vite)
│   └── src/ pages · components · services · styles
├── docs/                     diagramas e protótipos
├── docker-compose.yml
└── .env.example
```

Cada módulo do back-end segue a mesma divisão: `controller` → `service` → `repository`,
com `domain` (entidades JPA) e `dto` (dados de entrada e saída da API).

## Como executar

Pré-requisitos: Docker e Docker Compose.

```bash
cp .env.example .env      # preencha com valores reais
docker compose up -d --build
```

Front-end em `http://localhost`, API em `http://localhost/api`.

Desenvolvimento local sem Docker: `cd backend && mvn spring-boot:run` e `cd frontend && npm install && npm run dev`.

## Padrões de desenvolvimento

- **Branches:** `main` (estável), `develop` (integração) e `feature/<descricao-curta>` para cada história de usuário.
- **Commits:** Conventional Commits em português, ex.: `feat(operacao): registrar devolução`, `fix(financeiro): arredondamento do acerto`.
- **Pull requests:** toda alteração entra por PR revisado pelo outro integrante, com build e testes passando.
- **Código Java:** nomes em português alinhados ao domínio; classes em PascalCase, métodos e variáveis em camelCase; regras de negócio só na camada `service`.
- **API REST:** recursos no plural (`/api/saidas`, `/api/acertos`), JSON, códigos HTTP corretos (201, 400, 404, 409).
- **Banco:** tabelas e colunas em snake_case; toda mudança de esquema por nova migração Flyway (`V2__...sql`), nunca editando uma já aplicada.
- **Segurança:** nenhum segredo no código; tudo por variável de ambiente (`.env`, fora do Git).
- **Testes:** JUnit 5 para as regras de negócio (RN01 a RN08) antes de cada entrega.
