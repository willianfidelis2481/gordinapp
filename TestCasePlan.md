# Plano e Casos de Teste – GordinApp

**Projeto:** Sistema de Controle de Vendas para o Picolé do Gordin
**Entrega:** Macro Entrega 3 – Desenvolvimento, Integração e Garantia da Qualidade
**Autores:** Willian Fernando Charro Fidelis (2525050022) · Joshe Lucas Morais Soares (2525050006)
**Professor:** Jeremias Dinamerico Serafim de Araujo – UNIFACISA
**Última execução completa:** 30/11/2026 – **59 testes (CT01 a CT58, mais o CT07b), todos aprovados** (evidências em [`docs/evidencias`](docs/evidencias))

---

## 1. Objetivo e escopo

Este plano define como o GordinApp é testado, quais cenários são verificados, o resultado esperado de cada um e os critérios para considerar a entrega validada.

**Dentro do escopo (MVP – itens 1 a 6 do Product Backlog, mais o painel do dia):**

| Funcionalidade | Requisitos / Histórias |
| --- | --- |
| Login com perfis e proteção das rotas | RF01, RN08 |
| Cadastro de produtos, vendedores e carrinhos | RF02–RF04, HU08 |
| Registro de saída do carrinho | RF05, HU01, RN01, RN02, RN06, RN07 |
| Registro de devolução | RF06, HU02, RN03 |
| Cálculo automático do acerto | RF07, HU03, RN04, RN05 |
| Registro de pagamento (total e parcial) | RF08, HU04 |
| Painel do dia | RF10 |

**Fora do escopo desta entrega** (itens das versões 2 e 3 do backlog, ainda não implementados): relatórios de vendas (HU06), histórico do vendedor (HU05), página pública do carrinho via NFC (HU07) e registro de manutenção (RF12). Também não foram feitos testes de carga nem testes em celulares físicos.

## 2. Estratégia: níveis de teste

| Nível | O que verifica | Ferramenta | Onde está | Qtd. |
| --- | --- | --- | --- | --- |
| Unitário (back-end) | Regras de negócio isoladas, sem banco | JUnit 5, AssertJ, Mockito | `backend/src/test/java/.../*Test.java` | 30 |
| Integração (API) | A API inteira rodando contra um PostgreSQL real, chamada por HTTP | Spring Boot Test + PostgreSQL | `backend/src/test/java/.../integracao/FluxoApiIT.java` | 12 |
| Unitário (front-end) | Validação e formatação feitas no navegador | Vitest | `frontend/src/utils/*.test.js` | 7 |
| Ponta a ponta (E2E) | O sistema completo usado no navegador, como um usuário, com prints | Playwright | `e2e/fluxo-e2e.mjs`, `e2e/regressao-d06.mjs` | 10 |
| Integração contínua | Todos os testes automáticos a cada push e pull request | GitHub Actions | `.github/workflows/ci.yml` | — |

A pirâmide foi seguida de propósito: muitos testes unitários rápidos para as regras de negócio (RN01 a RN08), testes de integração para garantir que as camadas funcionam juntas com o banco real, e poucos testes E2E, mais lentos, para o fluxo principal do usuário.

## 3. Ambiente e como executar

| Item | Versão |
| --- | --- |
| Java / Spring Boot | 21 / 4.0.10 |
| PostgreSQL | 16 (local) e 17 (Docker e CI) |
| Node.js / React / Vite | 22 / 19 / 8 |
| Navegador do E2E | Chromium (Playwright), tela de celular 390 × 844 |

```bash
# 1) Testes unitários do back-end (não precisam de banco)
cd backend && ./mvnw test        # no Windows: .\mvnw test

# 2) Unitários + integração (sobe um PostgreSQL descartável antes)
docker compose -f docker-compose.test.yml up -d
cd backend && ./mvnw verify        # relatórios: target/surefire-reports, target/failsafe-reports, target/site/jacoco-it

# 3) Testes do front-end
cd frontend && npm ci && npm test

# 4) E2E: API e front-end rodando, banco vazio, admin criado por ADMIN_EMAIL/ADMIN_SENHA
cd e2e && npm install
E2E_EMAIL=... E2E_SENHA=... node fluxo-e2e.mjs            # prints em docs/evidencias/e2e
E2E_ATRASO_MS=400 E2E_EMAIL=... E2E_SENHA=... node fluxo-e2e.mjs   # mesma bateria simulando rede lenta
```

## 4. Critérios de validação

**Critérios de entrada** (para iniciar a execução): código compilando; banco de teste criado pelas migrações Flyway; nenhum segredo no repositório.

**Critérios de aceitação da entrega** (todos atendidos em 30/11/2026):

| Critério | Meta | Resultado |
| --- | --- | --- |
| Casos de teste aprovados | 100% | 59 de 59 |
| Regras de negócio RN01 a RN08 com ao menos um teste automatizado | todas | todas (ver matriz, seção 5) |
| Defeitos de severidade alta ou média em aberto | nenhum | nenhum |
| Cobertura de instruções do back-end nos testes de integração | ≥ 80% | 85% |
| Fluxo E2E estável | 3 rodadas seguidas sem falha, incluindo rede lenta | 3 de 3 |
| Dependências do front-end com vulnerabilidade alta (`npm audit`) | nenhuma | 0 vulnerabilidades |

**Severidade dos defeitos:** *Alta*: perda de dinheiro ou de dados, ou falha de segurança explorável. *Média*: funcionalidade incorreta ou sistema inutilizável numa situação comum. *Baixa*: problema visual, de formato ou no próprio teste.

## 5. Matriz de rastreabilidade

| Regra / História | Descrição resumida | Casos de teste |
| --- | --- | --- |
| RN01 | Uma saída aberta por carrinho | CT19, CT32, CT35 |
| RN02 | Um carrinho por vendedor | CT20, CT33 |
| RN03 | Devolução ≤ saída | CT07, CT07b, CT38–CT41, CT50 |
| RN04 | Vendido = saída − devolvido − avaria | CT08, CT42 |
| RN05 | Líquido = bruto − comissão | CT12, CT31, CT51 |
| RN06 | Preço congelado na saída | CT01 |
| RN07 | Carrinho em manutenção não sai | CT02, CT36, CT48 |
| RN08 | Só o administrador opera o sistema | CT28, CT29 |
| HU01 / RF05 | Registrar saída | CT03–CT06, CT49 |
| HU02 / RF06 | Registrar devolução | CT09–CT11, CT57 |
| HU03 / RF07 | Calcular acerto | CT12, CT17, CT18, CT51 |
| HU04 / RF08 | Registrar pagamento | CT13–CT16, CT52, CT54 |
| HU08 / RF02–RF04 | Cadastros | CT24–CT26, CT34, CT47 |
| RF01 / RNF03 | Login e segurança | CT21–CT23, CT27, CT30, CT45, CT46, CT55, CT56, CT58 |
| RF10 | Painel do dia | CT31, CT53 |

## 6. Casos de teste

Legenda do tipo: **U** = unitário back-end · **I** = integração (API + PostgreSQL) · **F** = unitário front-end · **E** = ponta a ponta no navegador.

### 6.1 Saída e devolução (domínio)

| ID | Tipo | Cenário | Entrada / passos | Resultado esperado | Resultado |
| --- | --- | --- | --- | --- | --- |
| CT01 | U | RN06 – preço congelado | Saída com Coco a R$ 2,50; depois o preço muda para R$ 3,00 | Item continua com R$ 2,50 e comissão R$ 0,50 | Aprovado |
| CT02 | U | RN07 – carrinho em manutenção | Criar saída com carrinho `MANUTENCAO` | Erro de regra RN07 | Aprovado |
| CT03 | U | Vendedor inativo | Criar saída com vendedor inativo | Erro "inativo" | Aprovado |
| CT04 | U | Produto inativo | Adicionar sabor inativo | Erro "inativo" | Aprovado |
| CT05 | U | Sabor repetido | Adicionar Coco duas vezes | Erro "mais de uma vez" | Aprovado |
| CT06 | U | Quantidade zero | Adicionar Coco com 0 | Erro "maior que zero" | Aprovado |
| CT07 | U | RN03 – devolução maior | Saiu 15, voltou 17 | Erro RN03; saída continua ABERTA | Aprovado |
| CT07b | U | RN03 – devolvido + avaria | Saiu 10, voltou 8 + 3 avarias | Erro RN03 | Aprovado |
| CT08 | U | RN04 – vendido | Coco 20 − 2 − 1; Chocolate 15 − 3 | 17 e 12 vendidos, total 29; saída FECHADA | Aprovado |
| CT09 | U | Devolução incompleta | Informar só um dos dois sabores | Erro citando o sabor faltante | Aprovado |
| CT10 | U | Devolução duplicada | Devolver saída já fechada | Erro "já foi fechada" | Aprovado |
| CT11 | U | Produto de fora | Devolver produto que não saiu | Erro "não faz parte" | Aprovado |

### 6.2 Acerto e pagamentos (domínio)

| ID | Tipo | Cenário | Entrada / passos | Resultado esperado | Resultado |
| --- | --- | --- | --- | --- | --- |
| CT12 | U | RN05 – cálculo | 16 Coco (R$ 2,50) + 12 Chocolate (R$ 3,00), comissão R$ 0,50 | Bruto 76,00; comissão 14,00; líquido 62,00; PENDENTE | Aprovado |
| CT13 | U | Pagamento parcial | Pagar R$ 20,00 | PARCIAL, saldo R$ 42,00 | Aprovado |
| CT14 | U | Quitação | Pagar 20,00 + 42,00 | PAGO, saldo 0 | Aprovado |
| CT15 | U | Pagamento acima do saldo | Pagar R$ 62,01 | Recusado | Aprovado |
| CT16 | U | Acerto já quitado | Novo pagamento após PAGO | Recusado | Aprovado |
| CT17 | U | Nada vendido | Tudo devolvido | Líquido 0 e acerto já PAGO | Aprovado |
| CT18 | U | Acerto de saída aberta | Gerar acerto sem devolução | Recusado | Aprovado |

### 6.3 Serviços e segurança (unitários)

| ID | Tipo | Cenário | Entrada / passos | Resultado esperado | Resultado |
| --- | --- | --- | --- | --- | --- |
| CT19 | U | RN01 no serviço | Carrinho com saída aberta | Erro RN01 e nada é gravado | Aprovado |
| CT20 | U | RN02 no serviço | Vendedor com carrinho na rua | Erro RN02 e nada é gravado | Aprovado |
| CT21 | U | Mensagem genérica no login | E-mail inexistente × senha errada | Mesma mensagem "E-mail ou senha inválidos." | Aprovado |
| CT22 | U | Usuário inativo | Senha correta, usuário inativo | Login recusado | Aprovado |
| CT23 | U | Login correto | E-mail com espaços e senha certa | Token, nome e perfil ADMIN | Aprovado |
| CT24 | U | Código de carrinho duplicado | Criar "c01" com "C01" existente | Recusado, nada gravado | Aprovado |
| CT25 | U | Manutenção com carrinho na rua | Mudar para MANUTENCAO com saída aberta | Recusado | Aprovado |
| CT26 | U | Slug público aleatório | Gerar dois slugs para C01 | Formato `c01-xxxxxxxx` e diferentes | Aprovado |
| CT27 | U | Chave JWT fraca | `JWT_SECRET` com menos de 32 caracteres | Aplicação não inicia | Aprovado |
| CT55 | U | S1 – força bruta | 5 senhas erradas e depois a certa | Bloqueado (`MuitasTentativas`), sem gerar token | Aprovado |
| CT56 | U | S1 – fim do bloqueio | Avançar o relógio 15 min e 1 s | Desbloqueado | Aprovado |

### 6.4 Integração (API real + PostgreSQL)

| ID | Tipo | Cenário | Entrada / passos | Resultado esperado | Resultado |
| --- | --- | --- | --- | --- | --- |
| CT28 | I | Sem token | GET /api/produtos e POST /api/saidas | 401 | Aprovado |
| CT29 | I | Token adulterado | Alterar a assinatura do token | 401 | Aprovado |
| CT30 | I | Login | Senha errada / senha certa | 401 genérico / 200 com token, sem senha na resposta | Aprovado |
| CT31 | I | Fluxo completo | Cadastros → saída → devolução → 2 pagamentos | Líquido 62,00 → PARCIAL → PAGO; painel com R$ 76,00 e 0 pendentes | Aprovado |
| CT32 | I | RN01 | 2ª saída do C01 | 422, regra RN01 | Aprovado |
| CT33 | I | RN02 | João pega o C02 estando com o C01 | 422, regra RN02 | Aprovado |
| CT34 | I | Validação de entrada | Produto com sabor vazio, preço −1, sem comissão | 400 listando os três campos | Aprovado |
| CT35 | I | Concorrência na saída | 2 saídas do C01 ao mesmo tempo | Só uma gravada (uma 201, outra 409/422) | Aprovado |
| CT36 | I | RN07 | Saída do C02 em manutenção | 422, regra RN07 | Aprovado |
| CT37 | I | Registro inexistente | GET /api/acertos/999 | 404 sem stack trace | Aprovado |
| CT54 | I | Concorrência no pagamento (D04) | 10 pagamentos de R$ 5,00 ao mesmo tempo | Todos 200 e valor pago = R$ 50,00 | Aprovado após correção |
| CT58 | I | S1 pela API | 6 senhas erradas seguidas | 5 × 401 e a 6ª 429 | Aprovado |

### 6.5 Front-end (unitários)

| ID | Tipo | Cenário | Entrada | Resultado esperado | Resultado |
| --- | --- | --- | --- | --- | --- |
| CT38 | F | Devolução válida | 3 de 15 e 15 de 15 | Sem erros | Aprovado |
| CT39 | F | Devolução maior | 17 de 15 no 2º item | Erro só no item 2 | Aprovado |
| CT40 | F | Devolvido + avaria | 10 + 6 de 15 | Erro | Aprovado |
| CT41 | F | Campos inválidos | Vazio, −1 e 1,5 | Mensagens de erro | Aprovado |
| CT42 | F | RN04 no navegador | 20 − 2 − 1 | 17 | Aprovado |
| CT43 | F | Formato de moeda | 62; "1234.5"; null | R$ 62,00; R$ 1.234,50; R$ 0,00 | Aprovado |
| CT44 | F | Formato de data | 2026-11-30T08:12:45 | 30/11 08:12 | Aprovado |

### 6.6 Ponta a ponta no navegador (E2E)

| ID | Cenário | Passos | Resultado esperado | Resultado | Print |
| --- | --- | --- | --- | --- | --- |
| CT45 | Login inválido | Senha errada | Mensagem genérica | Aprovado | `01-login-senha-errada.png` |
| CT46 | Login válido | Senha correta | Painel do dia | Aprovado | `02-painel-vazio.png` |
| CT47 | Cadastros pela tela | 3 sabores, 2 vendedores, 2 carrinhos (C02 em manutenção) | Listas corretas | Aprovado | `03-produtos.png`, `04-carrinhos.png` |
| CT48 | RN07 na tela | Abrir Nova saída | C01 aparece; C02 não | Aprovado | — |
| CT49 | Registrar saída | C01, João, 20 Coco + 15 Chocolate | Total 35; painel mostra C01 "Na rua" | Aprovado | `05-nova-saida.png`, `06-painel-carrinho-na-rua.png` |
| CT50 | RN03 na tela | Chocolate devolvido = 17 | Mensagem de erro e botão desabilitado | Aprovado | `07-devolucao-invalida.png` |
| CT51 | Acerto | Devolver 4 Coco e 3 Chocolate | R$ 76,00 / R$ 14,00 / R$ 62,00 | Aprovado | `08-acerto-calculado.png` |
| CT52 | Pagamentos | R$ 20 por PIX e depois o restante em dinheiro | "Falta R$ 42,00" → "Acerto quitado." | Aprovado | `09-pagamento-parcial.png`, `10-acerto-quitado.png` |
| CT53 | Painel final | Voltar ao painel | R$ 76,00, 28 picolés, nenhum pendente | Aprovado | `11-painel-final.png` |
| CT57 | Regressão D06 | Digitar devolução com a 2ª resposta da API atrasada 2,5 s | O valor digitado permanece | Aprovado | — |

## 7. Registro de defeitos

Todos os defeitos abaixo foram encontrados durante esta entrega, registrados no histórico do Git (`git log --grep D04`, por exemplo) e cobertos por teste após a correção.

| ID | Severidade | Como foi encontrado | Descrição | Correção | Teste de cobertura | Situação |
| --- | --- | --- | --- | --- | --- | --- |
| D01 | Baixa | Teste manual da API com `curl` | A data da saída devolvida pela API tinha nanossegundos e era diferente da gravada no banco | Relógio da aplicação com precisão de segundos (`Clock.tickSeconds`) | CT31 | Corrigido |
| D02 | Baixa | Teste manual da API com `curl` | `valorPago` aparecia como `0` em vez de `0.00` | Valor inicial com escala 2 | CT12 | Corrigido |
| D03 | Baixa | 1ª execução do E2E (8 de 9) | Defeito **no script de teste**: o localizador "Na rua" também encontrava "Carrinhos na rua" | Localizar só a etiqueta `.tag` com o texto exato | CT49 | Corrigido |
| D04 | **Alta** | Revisão de código, confirmada pelo teste CT54 escrito antes da correção | Pagamentos simultâneos do mesmo acerto se sobrescreviam: 10 pagamentos de R$ 5,00 aceitos, mas só R$ 5,00 gravado | Trava da linha no banco durante o pagamento (`SELECT … FOR UPDATE`) | CT54 (3 execuções seguidas) | Corrigido |
| D05 | Média | Revisão da configuração | `.env.example` não tinha `ADMIN_EMAIL`/`ADMIN_SENHA`; quem seguisse o exemplo não conseguiria entrar no sistema | Variáveis incluídas e documentadas | CT46 | Corrigido |
| D06 | Média | 3ª execução do E2E (5 de 9, intermitente); confirmado com resposta atrasada de propósito | Uma resposta atrasada da API reiniciava a tela de devolução e **apagava o que o usuário digitou** | Só a requisição mais recente é aplicada; os campos são preenchidos uma única vez | CT57 | Corrigido |
| D07 | Baixa | 4ª execução do E2E (7 de 9) | Telas em branco enquanto carregavam (sem aviso) e script E2E conferindo antes de os dados chegarem | Indicador "Carregando…" e esperas no script | CT48, CT51, CT53 | Corrigido |
| S1 | Média (segurança) | Revisão de segurança | O login aceitava tentativas ilimitadas, permitindo descobrir a senha por força bruta | Bloqueio de 15 min após 5 senhas erradas para o mesmo e-mail (HTTP 429) | CT55, CT56, CT58 | Corrigido |

## 8. Resumo da execução final (30/11/2026)

| Nível | Casos | Aprovados | Evidência |
| --- | --- | --- | --- |
| Unitário back-end | 30 | 30 | [`backend-testes-execucao-final.txt`](docs/evidencias/backend-testes-execucao-final.txt) |
| Integração | 12 | 12 | [`backend-testes-execucao-final.txt`](docs/evidencias/backend-testes-execucao-final.txt) |
| Unitário front-end | 7 | 7 | [`frontend-testes-execucao-final.txt`](docs/evidencias/frontend-testes-execucao-final.txt) |
| E2E (3 rodadas, uma com rede lenta) + regressão D06 | 10 | 10 | [`e2e-execucao-5-final.txt`](docs/evidencias/e2e-execucao-5-final.txt) e [`docs/evidencias/e2e`](docs/evidencias/e2e) |
| **Total** | **59** | **59** | |

Histórico das execuções do E2E, na ordem em que aconteceram: [1ª – 8/9 (D03)](docs/evidencias/e2e-execucao-1-falha.txt) → [2ª – 9/9](docs/evidencias/e2e-execucao-2-ok.txt) → [3ª – 5/9 intermitente (D06)](docs/evidencias/e2e-execucao-3-intermitente-D06.txt) → [4ª – 7/9 (D07)](docs/evidencias/e2e-execucao-4-D07.txt) → [5ª – 9/9 em 3 rodadas](docs/evidencias/e2e-execucao-5-final.txt).

## 9. Riscos e próximos passos

- Implementar e testar os itens das versões 2 e 3 do backlog (relatórios, histórico do vendedor, página pública NFC, manutenção).
- Configurar HTTPS no servidor antes do uso real e repetir o E2E no ambiente publicado.
- Testar em celulares reais (Android e iPhone) e com a etiqueta NFC.
- O bloqueio de login (S1) fica em memória: se a API tiver mais de uma instância no futuro, ele precisará ir para o banco ou para um cache compartilhado.
