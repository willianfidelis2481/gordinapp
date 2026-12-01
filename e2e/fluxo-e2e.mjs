// Teste ponta a ponta (E2E): usa o navegador como um usuário real, do login ao acerto quitado.
// Pré-requisitos: API e front-end rodando, banco vazio, admin criado por ADMIN_EMAIL/ADMIN_SENHA.
// Uso:  cd e2e && npm install && E2E_EMAIL=... E2E_SENHA=... node fluxo-e2e.mjs
// As credenciais vêm de variáveis de ambiente: nenhuma senha fica no código.
import { chromium } from 'playwright';
import { mkdirSync } from 'node:fs';

const URL = process.env.E2E_URL ?? 'http://localhost:5173';
const EMAIL = process.env.E2E_EMAIL;
const SENHA = process.env.E2E_SENHA;
const PASTA = process.env.E2E_PRINTS ?? '../docs/evidencias/e2e';
if (!EMAIL || !SENHA) throw new Error('Defina E2E_EMAIL e E2E_SENHA.');
mkdirSync(PASTA, { recursive: true });

const resultados = [];
async function caso(id, descricao, passos) {
  try {
    await passos();
    resultados.push({ id, descricao, ok: true });
    console.log(`✔ ${id} ${descricao}`);
  } catch (e) {
    resultados.push({ id, descricao, ok: false, erro: e.message });
    await pagina.screenshot({ path: `${PASTA}/FALHA-${id}.png`, fullPage: true }).catch(() => {});
    console.log(`✘ ${id} ${descricao}\n   ${e.message.split('\n')[0]}`);
  }
}
function esperar(condicao, mensagem) {
  if (!condicao) throw new Error(mensagem);
}

const navegador = await chromium.launch();
const pagina = await navegador.newPage({ viewport: { width: 390, height: 844 }, deviceScaleFactor: 2 });
// Opcional: simula rede lenta atrasando todas as respostas da API (ex.: E2E_ATRASO_MS=400).
const ATRASO = Number(process.env.E2E_ATRASO_MS ?? 0);
if (ATRASO > 0) {
  await pagina.route('**/api/**', async (rota) => { await new Promise((r) => setTimeout(r, ATRASO)); await rota.continue(); });
  console.log(`(rede lenta simulada: ${ATRASO} ms por requisição)`);
}
const print = (nome) => pagina.screenshot({ path: `${PASTA}/${nome}.png`, fullPage: true });
const texto = () => pagina.locator('body').innerText();

async function cadastrar(menu, valores, extras) {
  await pagina.getByRole('link', { name: 'Cadastros' }).click();
  await pagina.getByRole('link', { name: new RegExp(menu) }).click();
  for (const v of valores) {
    await pagina.getByRole('button', { name: '+ Novo' }).click();
    for (const [rotulo, valor] of Object.entries(v)) await pagina.getByLabel(rotulo).fill(valor);
    await pagina.getByRole('button', { name: 'Salvar' }).click();
    await pagina.getByRole('button', { name: '+ Novo' }).waitFor();
  }
  if (extras) await extras();
}

await pagina.goto(URL);

await caso('CT45', 'Login com senha errada mostra mensagem genérica', async () => {
  await pagina.getByLabel('E-mail').fill(EMAIL);
  await pagina.locator('input[autocomplete="current-password"]').fill('senha-errada-123');
  await pagina.getByRole('button', { name: 'Entrar' }).click();
  await pagina.getByRole('alert').waitFor();
  esperar((await texto()).includes('E-mail ou senha inválidos.'), 'mensagem de erro não apareceu');
  await print('01-login-senha-errada');
});

await caso('CT46', 'Login correto abre o painel do dia', async () => {
  await pagina.locator('input[autocomplete="current-password"]').fill(SENHA);
  await pagina.getByRole('button', { name: 'Entrar' }).click();
  await pagina.getByRole('heading', { name: 'Painel do dia' }).waitFor();
  await print('02-painel-vazio');
});

await caso('CT47', 'Cadastro de sabores, vendedores e carrinhos pela interface', async () => {
  await cadastrar('Produtos', [
    { 'Sabor': 'Coco', 'Categoria (ex.: Fruta, Cremoso)': 'Fruta', 'Preço de venda (R$)': '2,50', 'Comissão por picolé (R$)': '0,50' },
    { 'Sabor': 'Chocolate', 'Categoria (ex.: Fruta, Cremoso)': 'Cremoso', 'Preço de venda (R$)': '3,00', 'Comissão por picolé (R$)': '0,50' },
    { 'Sabor': 'Ninho com morango', 'Categoria (ex.: Fruta, Cremoso)': 'Especial', 'Preço de venda (R$)': '4,00', 'Comissão por picolé (R$)': '0,50' },
  ]);
  await print('03-produtos');
  await cadastrar('Vendedores', [{ 'Nome': 'João', 'Telefone': '83 99999-0001' }, { 'Nome': 'Pedro', 'Telefone': '83 99999-0002' }]);
  await cadastrar('Carrinhos', [{ 'Código (ex.: C01)': 'C01' }, { 'Código (ex.: C01)': 'C02' }], async () => {
    await pagina.getByRole('button', { name: /C02/ }).click();
    await pagina.getByLabel('Situação').selectOption('MANUTENCAO');
    await pagina.getByRole('button', { name: 'Salvar' }).click();
    await pagina.getByText('Em manutenção').waitFor();
  });
  await print('04-carrinhos');
  const t = await texto();
  esperar(t.includes('C01') && t.includes('Em manutenção'), 'carrinhos não aparecem como esperado');
});

await caso('CT48', 'RN07 na tela: carrinho em manutenção não aparece para saída', async () => {
  await pagina.getByRole('link', { name: 'Nova saída' }).first().click();
  await pagina.getByRole('heading', { name: 'Nova saída' }).waitFor();
  // D07: esperar os dados chegarem antes de ler as opções
  await pagina.getByLabel('Carrinho').locator('option', { hasText: 'C01' }).waitFor({ state: 'attached' });
  const opcoes = await pagina.getByLabel('Carrinho').locator('option').allInnerTexts();
  esperar(opcoes.some((o) => o.includes('C01')), 'C01 deveria aparecer');
  esperar(!opcoes.some((o) => o.includes('C02')), 'C02 (manutenção) não deveria aparecer');
});

await caso('CT49', 'Registrar saída do C01 com João (20 coco, 15 chocolate)', async () => {
  await pagina.getByLabel('Carrinho').selectOption({ label: 'C01 · Disponível' });
  await pagina.getByLabel('Vendedor').selectOption({ label: 'João' });
  await pagina.getByLabel('Coco', { exact: true }).fill('20');
  await pagina.getByRole('button', { name: 'Aumentar Chocolate' }).click();
  await pagina.getByRole('button', { name: 'Aumentar Chocolate' }).click();
  await pagina.getByRole('button', { name: 'Aumentar Chocolate' }).click();
  esperar((await pagina.locator('.total b').innerText()) === '35', 'total de picolés deveria ser 35');
  await print('05-nova-saida');
  await pagina.getByRole('button', { name: 'Registrar saída' }).click();
  await pagina.getByRole('heading', { name: 'Painel do dia' }).waitFor();
  // D03: getByText('Na rua') também casava com "Carrinhos na rua"; buscar só a etiqueta.
  await pagina.locator('.tag', { hasText: /^Na rua$/ }).waitFor();
  await print('06-painel-carrinho-na-rua');
});

await caso('CT50', 'RN03 na tela: devolução maior que a saída bloqueia o botão', async () => {
  await pagina.getByRole('link', { name: 'Registrar devolução do carrinho C01' }).click();
  await pagina.getByLabel('Coco devolvido').fill('4');
  await pagina.getByLabel('Chocolate devolvido').fill('17');
  await pagina.getByText('devolução maior que a saída (15)').waitFor();
  esperar(await pagina.getByRole('button', { name: 'Calcular acerto' }).isDisabled(), 'botão deveria estar desabilitado');
  await print('07-devolucao-invalida');
});

await caso('CT51', 'Devolução correta gera o acerto: bruto R$ 76,00, comissão R$ 14,00, líquido R$ 62,00', async () => {
  await pagina.getByLabel('Chocolate devolvido').fill('3');
  await pagina.getByRole('button', { name: 'Calcular acerto' }).click();
  await pagina.getByRole('heading', { name: /Acerto/ }).waitFor();
  await pagina.getByText('A receber').waitFor(); // D07: esperar o acerto carregar antes de conferir
  const t = await texto();
  esperar(t.includes('R$ 76,00') && t.includes('R$ 14,00') && t.includes('R$ 62,00'), 'valores do acerto incorretos');
  await print('08-acerto-calculado');
});

await caso('CT52', 'Pagamento parcial (R$ 20) e depois o restante quita o acerto', async () => {
  await pagina.getByLabel('Valor recebido (R$)').fill('20');
  await pagina.getByRole('button', { name: 'Confirmar pagamento' }).click();
  await pagina.getByText('Falta R$ 42,00').waitFor();
  await print('09-pagamento-parcial');
  await pagina.getByRole('radio', { name: 'Dinheiro' }).click();
  await pagina.getByRole('button', { name: 'Confirmar pagamento' }).click();
  await pagina.getByText('Acerto quitado.').waitFor();
  await print('10-acerto-quitado');
});

await caso('CT53', 'Painel atualizado: vendido R$ 76,00, 28 picolés e nenhum pendente', async () => {
  await pagina.getByRole('link', { name: 'Voltar ao painel' }).click();
  await pagina.getByRole('heading', { name: 'Painel do dia' }).waitFor();
  await pagina.getByText('Nenhum acerto pendente.').waitFor();
  await pagina.getByText('R$ 76,00').waitFor(); // D07: esperar o indicador atualizar
  const t = await texto();
  esperar(t.includes('R$ 76,00') && t.includes('28'), 'indicadores do painel incorretos');
  await print('11-painel-final');
});

await navegador.close();
const falhas = resultados.filter((r) => !r.ok).length;
console.log(`\n${resultados.length - falhas} de ${resultados.length} casos E2E passaram.`);
process.exit(falhas ? 1 : 0);
