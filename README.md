# GordinApp
![CI](https://github.com/willianfidelis2481/gordinapp/actions/workflows/ci.yml/badge.svg)

Sistema web para controle de saída, devolução e acerto dos carrinhos do **Picolé do Gordin**.
Projeto acadêmico do curso de Análise e Desenvolvimento de Sistemas – UNIFACISA.

**Autores:** Willian Fernando Charro Fidelis · Joshe Lucas Morais Soares
**Professor:** Jeremias Dinamerico Serafim de Araujo

## Acesso para avaliação

| | |
| --- | --- |
| Aplicação no ar | **https://gordinapp.onrender.com** |
| Login | e-mail e senha de administrador enviados ao professor separadamente (nunca ficam no repositório) |
| Primeiro acesso | o plano gratuito do Render "dorme" após 15 min sem uso: a primeira visita pode levar **até 1 minuto** para abrir |
| Dados de exemplo | 5 sabores, 3 vendedores e 3 carrinhos já cadastrados (C03 em manutenção, para mostrar a regra RN07) |

## Documentos

| Documento | Onde |
| --- | --- |
| Manual do usuário | [`Manual_do_Usuário.pdf`](Manual_do_Usuário.pdf) |
| Relatório de utilização de IA (projeto inteiro) | [`Relatório_de_Utilização_de_IA.pdf`](Relatório_de_Utilização_de_IA.pdf) |
| Plano e casos de teste | [`TestCasePlan.md`](TestCasePlan.md) |
| Registro de utilização da IA (Macro Entrega 3) | [`Registro_de_Utilização_da_IA.pdf`](Registro_de_Utilização_da_IA.pdf) |
| Evidências de testes (logs e prints) | [`docs/evidencias`](docs/evidencias) |
| Diagramas e protótipos (Macro Entrega 2) | [`docs/diagramas`](docs/diagramas), [`docs/prototipos`](docs/prototipos) |

## Funcionalidades

- Login com token JWT, senha com BCrypt e bloqueio de 15 minutos após 5 senhas erradas
- Cadastro de produtos (sabor, preço, comissão), vendedores e carrinhos
- Registro de saída do carrinho, com as regras RN01, RN02, RN06 e RN07
- Registro de devolução com validação RN03 e cálculo automático do acerto (RN04, RN05)
- Pagamento total ou parcial do acerto
- Painel do dia: carrinhos na rua, vendido hoje e acertos pendentes

Ainda não implementado (versões 2 e 3 do backlog): relatórios de vendas, histórico do vendedor, página pública do carrinho via NFC, registro de manutenção e controle de estoque central.

## Arquitetura

Monólito modular em camadas: SPA em React → API REST em Spring Boot → PostgreSQL. O mesmo código roda de duas formas:

| Forma | Para quê | Como fica |
| --- | --- | --- |
| **Render** (produção/avaliação) | sistema no ar, com HTTPS | 1 serviço web (`Dockerfile.render`: a API serve também as telas) + 1 banco PostgreSQL gerenciado |
| **Docker Compose** (local) | rodar no próprio computador | 3 containers: `db` (PostgreSQL), `api` (Spring Boot) e `web` (Nginx com as telas) |

```
gordinapp/
├── backend/                  API REST (Java 21 + Spring Boot 4)
│   ├── src/main/java/br/com/picoledogordin/gordinapp/
│   │   ├── cadastro/         produtos, vendedores, carrinhos
│   │   ├── operacao/         saídas e devoluções
│   │   ├── financeiro/       acertos e pagamentos
│   │   ├── relatorio/        painel do dia
│   │   ├── seguranca/        login JWT, perfis, limite de tentativas, rotas das telas
│   │   ├── publico/          verificação de saúde (/api/public/saude)
│   │   └── compartilhado/    erros, relógio, dados de demonstração
│   ├── src/main/resources/db/migration/   scripts Flyway do banco
│   └── mvnw, mvnw.cmd        Maven Wrapper (não precisa instalar o Maven)
├── frontend/                 SPA (React 19 + Vite)
├── e2e/                      testes no navegador (Playwright)
├── docs/                     diagramas, protótipos e evidências
├── Dockerfile.render         imagem única usada no Render
├── render.yaml               blueprint do Render (serviço + banco)
├── docker-compose.yml        ambiente local completo
├── docker-compose.test.yml   banco descartável para os testes
└── .github/                  CI (GitHub Actions) e Dependabot
```

Cada módulo do back-end segue a mesma divisão: `controller` (recebe a requisição) → `service` (orquestra) → `domain` (entidades com as regras de negócio) → `repository` (banco).

## Instalação

**Pré-requisitos:** [Git](https://git-scm.com) e [Docker Desktop](https://www.docker.com/products/docker-desktop). Para rodar os testes, também [Java 21 (Temurin)](https://adoptium.net) e [Node.js LTS](https://nodejs.org).

```bash
git clone https://github.com/willianfidelis2481/gordinapp.git
cd gordinapp
```

## Configuração

Todas as configurações vêm de **variáveis de ambiente**. Nenhuma senha fica no código. Localmente, elas ficam no arquivo `.env`, que o Git ignora:

```bash
cp .env.example .env        # no Windows (CMD): copy .env.example .env
```

| Variável | Obrigatória | Para que serve |
| --- | --- | --- |
| `DB_URL` | local | Endereço JDBC completo do banco (ex.: `jdbc:postgresql://db:5432/gordinapp`) |
| `DB_HOST`, `DB_PORT`, `DB_NAME` | Render | Partes do endereço do banco, usadas quando `DB_URL` não é informado |
| `DB_USER`, `DB_PASSWORD` | sim | Usuário e senha do banco |
| `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD` | local | Criação do banco no Docker Compose. **`POSTGRES_PASSWORD` deve ser igual a `DB_PASSWORD`** |
| `JWT_SECRET` | sim | Chave que assina os tokens de login; **mínimo de 32 caracteres** (a API não inicia com menos). Gere com `openssl rand -base64 48` |
| `JWT_EXPIRACAO_MINUTOS` | não | Validade do login (padrão: 480 = 8 horas) |
| `ADMIN_EMAIL`, `ADMIN_SENHA` | sim (1ª vez) | Primeiro administrador, criado só quando o banco está vazio. Senha com **10 ou mais caracteres** |
| `APP_DADOS_DEMO` | não | `true` cadastra sabores, vendedores e carrinhos de exemplo se o banco estiver vazio |
| `PORT` | não | Porta da API (padrão 8080; o Render define sozinho) |
| `CORS_ORIGENS` | não | Origens liberadas para chamar a API em desenvolvimento (padrão `http://localhost:5173`) |

## Execução

### A) Localmente, com Docker (tudo junto)

```bash
docker compose up -d --build     # 1ª vez: 5 a 10 minutos
docker compose ps                # api, db e web devem estar "running"
```

Acesse **http://localhost** e entre com o `ADMIN_EMAIL` e a `ADMIN_SENHA` do `.env`.

| Ação | Comando |
| --- | --- |
| Ver o diário (logs) da API | `docker compose logs -f api` |
| Desligar mantendo os dados | `docker compose down` |
| Desligar **apagando** todos os dados | `docker compose down -v` |

### B) Em desenvolvimento (sem Docker para a API e as telas)

```bash
docker compose -f docker-compose.test.yml up -d                  # banco
cd backend && ./mvnw spring-boot:run                              # API, com as variáveis exportadas e DB_URL=jdbc:postgresql://localhost:5432/gordinapp_test
cd frontend && npm ci && npm run dev                              # telas em http://localhost:5173 (/api vai para a 8080)
```

### C) Implantação no Render (como o sistema de avaliação foi publicado)

1. Crie uma conta em [render.com](https://render.com) com o login do GitHub.
2. **New + → Blueprint →** escolha este repositório. O Render lê o [`render.yaml`](render.yaml) e cria o serviço **gordinapp** e o banco **gordinapp-db**, ambos no plano gratuito.
3. Informe `ADMIN_EMAIL` e `ADMIN_SENHA` quando ele pedir. O `JWT_SECRET` é gerado pelo próprio Render, e os dados do banco são ligados automaticamente.
4. Clique em **Apply**. A primeira publicação leva cerca de 10 minutos. O endereço aparece no topo da página do serviço (`https://….onrender.com`).
5. Confira: `https://…onrender.com/api/public/saude` deve responder `{"status":"ok"}`.

A cada merge no branch `main`, o Render publica a nova versão sozinho.

## Testes

```bash
docker compose -f docker-compose.test.yml up -d
cd backend && ./mvnw verify      # 31 unitários + 15 de integração (no Windows: .\mvnw verify)
cd frontend && npm test          # 7 testes
cd e2e && npm install && npx playwright install chromium
E2E_EMAIL=... E2E_SENHA=... node fluxo-e2e.mjs                               # 9 casos, banco vazio
E2E_URL=https://….onrender.com E2E_EMAIL=... E2E_SENHA=... node smoke-implantacao.mjs   # sistema no ar
```

O GitHub Actions roda os testes a cada envio e também constrói a imagem do Render. Detalhes, rastreabilidade e defeitos estão em [`TestCasePlan.md`](TestCasePlan.md).

## Manutenção

| Tarefa | Como fazer |
| --- | --- |
| **Atualizar dependências** | O Dependabot abre pull requests semanais. Só aprove (merge) quando o CI estiver verde. Atualizações grandes (ex.: nova versão do Spring Boot) devem ser testadas localmente antes. |
| **Mudar o banco de dados** | Crie um novo script em `backend/src/main/resources/db/migration/` com o próximo número (`V2__descricao.sql`). **Nunca edite um script já aplicado**: o Flyway recusa a inicialização se ele mudar. |
| **Publicar uma nova versão** | Branch `feature/…` → pull request para `develop` → pull request de `develop` para `main`. O Render publica a partir do `main`. |
| **Ver erros no ar** | Render → serviço **gordinapp** → aba **Logs**. Procure linhas com `ERROR`. Localmente: `docker compose logs api`. |
| **Backup do banco (local)** | `docker compose exec db pg_dump -U gordinapp gordinapp > backup.sql` |
| **Restaurar backup (local)** | `docker compose exec -T db psql -U gordinapp gordinapp < backup.sql` |
| **Backup do banco (Render)** | Render → **gordinapp-db** → **Connect** → copie o *External Database URL* e rode `pg_dump "URL" > backup.sql` |
| **Trocar a senha do administrador** | Ainda não há tela para isso. No banco: `CREATE EXTENSION IF NOT EXISTS pgcrypto;` e depois `UPDATE usuario SET senha_hash = crypt('NovaSenhaForte', gen_salt('bf', 10)) WHERE email = 'admin@…';` |
| **Login bloqueado (5 senhas erradas)** | Aguarde 15 minutos ou reinicie o serviço (Render: **Manual Deploy → Restart service**; local: `docker compose restart api`). |
| **Banco gratuito do Render expirou (30 dias)** | O Render avisa por e-mail; há 14 dias para fazer backup ou migrar para um plano pago. Depois disso, crie um banco novo e restaure o backup. |

## Limitações conhecidas

- Plano gratuito do Render: o serviço "dorme" após 15 minutos sem uso (cerca de 1 minuto para acordar), e o banco gratuito expira 30 dias após a criação.
- Sem tela de troca de senha nem de cadastro de outros usuários. Só existe o perfil administrador em uso.
- O bloqueio de login fica na memória da API: reiniciar o serviço o libera, e com mais de uma instância ele precisaria ir para o banco.
- Sem modo offline: o celular precisa de internet no momento do registro.

## Padrões de desenvolvimento

- **Branches:** `main` (estável e publicado), `develop` (integração), `feature/…`, `fix/…` e `docs/…`, integrados por merge `--no-ff` ou pull request.
- **Commits:** Conventional Commits em português, citando requisito, caso de teste ou defeito: `feat(operacao): registrar saída (HU01)`, `fix(financeiro): … (D04)`.
- **Código Java:** nomes em português alinhados ao domínio; regras de negócio nas entidades (`domain`) e nos serviços; controllers sem lógica.
- **API REST:** recursos no plural, JSON, códigos HTTP corretos (201, 400, 401, 404, 409, 422, 429).
- **Segurança:** nenhum segredo no código; senhas com BCrypt; cabeçalhos CSP, X-Frame-Options e nosniff; revisão de segurança antes de cada entrega.
- **IA:** código gerado por IA só entra após revisão, testes passando e revisão de segurança (ver relatórios em PDF).
