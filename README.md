# GordinApp
![CI](https://github.com/willianfidelis2481/gordinapp/actions/workflows/ci.yml/badge.svg)

Sistema web para controle de saída, devolução e acerto dos carrinhos do **Picolé do Gordin**.
Projeto acadêmico do curso de Análise e Desenvolvimento de Sistemas – UNIFACISA.

**Autores:** Willian Fernando Charro Fidelis · Joshe Lucas Morais Soares
**Professor:** Jeremias Dinamerico Serafim de Araujo

| Documento | Onde |
| --- | --- |
| Plano e casos de teste | [`TestCasePlan.md`](TestCasePlan.md) |
| Registro de utilização da IA | [`Registro_de_Utilização_da_IA.pdf`](Registro_de_Utilização_da_IA.pdf) |
| Evidências de testes (logs e prints) | [`docs/evidencias`](docs/evidencias) |
| Diagramas e protótipos (Macro Entrega 2) | [`docs/diagramas`](docs/diagramas), [`docs/prototipos`](docs/prototipos) |

## O que já funciona (MVP)

- Login com token JWT, senha com BCrypt e bloqueio após 5 tentativas erradas
- Cadastro de produtos (sabor, preço, comissão), vendedores e carrinhos
- Registro de saída do carrinho, com as regras RN01, RN02, RN06 e RN07
- Registro de devolução com validação RN03 e cálculo automático do acerto (RN04, RN05)
- Pagamento total ou parcial do acerto
- Painel do dia: carrinhos na rua, vendido hoje e acertos pendentes

Ainda não implementado (versões 2 e 3 do backlog): relatórios de vendas, histórico do vendedor, página pública do carrinho via NFC e registro de manutenção.

## Arquitetura

Monólito modular em camadas: SPA em React → API REST em Spring Boot → PostgreSQL, publicados com Docker Compose.

```
gordinapp/
├── backend/                 API REST (Java 21 + Spring Boot 4)
│   └── src/main/java/br/com/picoledogordin/gordinapp/
│       ├── cadastro/        produtos, vendedores, carrinhos
│       ├── operacao/        saídas e devoluções
│       ├── financeiro/      acertos e pagamentos
│       ├── relatorio/       painel do dia
│       ├── seguranca/       login JWT, perfis, limite de tentativas
│       └── compartilhado/   tratamento de erros e relógio
├── frontend/                SPA (React 19 + Vite)
├── e2e/                     testes ponta a ponta no navegador (Playwright)
├── docs/                    diagramas, protótipos e evidências de teste
├── .github/workflows/ci.yml integração contínua
├── docker-compose.yml       banco + API + front-end
└── docker-compose.test.yml  banco descartável para os testes
```

Cada módulo do back-end segue a mesma divisão: `controller` (recebe a requisição) → `service` (orquestra) → `domain` (entidades com as regras de negócio) → `repository` (banco).

## Como executar

### Com Docker (tudo junto)

```bash
cp .env.example .env      # preencha com valores reais (senhas fortes!)
docker compose up -d --build
```

Acesse `http://localhost` e entre com o `ADMIN_EMAIL` e a `ADMIN_SENHA` definidos no `.env`.

### Em desenvolvimento

```bash
# banco
docker compose -f docker-compose.test.yml up -d

# API (em outro terminal) – variáveis do .env exportadas, DB_URL=jdbc:postgresql://localhost:5432/gordinapp_test
cd backend && ./mvnw spring-boot:run

# front-end (em outro terminal) – /api é repassado para localhost:8080
cd frontend && npm ci && npm run dev      # http://localhost:5173
```

## Testes

O projeto traz o **Maven Wrapper** (`mvnw` / `mvnw.cmd`): basta ter o Java 21 instalado, sem instalar o Maven.
No Windows use `.\mvnw`; no Linux, instale também o `unzip`.

```bash
cd backend && ./mvnw verify     # 30 unitários + 12 de integração (precisa do banco de teste)
cd frontend && npm test        # 7 testes
cd e2e && npm install && E2E_EMAIL=... E2E_SENHA=... node fluxo-e2e.mjs   # 9 casos no navegador
```

Detalhes, matriz de rastreabilidade e registro de defeitos em [`TestCasePlan.md`](TestCasePlan.md).

## Padrões de desenvolvimento

- **Branches:** `main` (estável), `develop` (integração), `feature/…`, `fix/…` e `docs/…`, sempre integradas com merge `--no-ff` para o histórico mostrar cada etapa.
- **Commits:** Conventional Commits em português, citando requisito, caso de teste ou defeito: `feat(operacao): registrar saída (HU01)`, `fix(financeiro): … (D04)`.
- **Código Java:** nomes em português alinhados ao domínio; regras de negócio nas entidades (`domain`) e nos serviços; controllers sem lógica.
- **API REST:** recursos no plural, JSON, códigos HTTP corretos (201, 400, 401, 404, 409, 422, 429).
- **Banco:** toda mudança de esquema por nova migração Flyway (`V2__…sql`), nunca editando uma já aplicada.
- **Segurança:** nenhum segredo no código; tudo por variável de ambiente (`.env`, fora do Git).
- **IA:** código gerado por IA só entra após revisão, testes passando e revisão de segurança (ver registro em PDF).
