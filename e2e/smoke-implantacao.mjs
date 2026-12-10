// Teste de fumaça do ambiente implantado (Render): confere, no navegador, que o sistema no ar funciona
// do login ao acerto quitado, usando os dados de demonstração (APP_DADOS_DEMO=true).
// Pode ser repetido: no fim, o carrinho volta e o acerto fica pago.
// Uso: E2E_URL=https://...onrender.com E2E_EMAIL=... E2E_SENHA=... node smoke-implantacao.mjs
import { chromium } from 'playwright';
import { mkdirSync } from 'node:fs';

const URL = process.env.E2E_URL;
const EMAIL = process.env.E2E_EMAIL;
const SENHA = process.env.E2E_SENHA;
const PASTA = process.env.E2E_PRINTS ?? '../docs/evidencias/implantacao';
if (!URL || !EMAIL || !SENHA) throw new Error('Defina E2E_URL, E2E_EMAIL e E2E_SENHA.');
mkdirSync(PASTA, { recursive: true });

const navegador = await chromium.launch();
const pagina = await navegador.newPage({ viewport: { width: 390, height: 844 }, deviceScaleFactor: 2 });
const errosConsole = [];
pagina.on('console', (m) => { if (m.type() === 'error') errosConsole.push(m.text()); });
pagina.on('pageerror', (e) => errosConsole.push(e.message));
const print = (nome) => pagina.screenshot({ path: `${PASTA}/${nome}.png`, fullPage: true });
let passo = 0;
const ok = (msg) => console.log(`✔ ${++passo}. ${msg}`);

try {
  // O plano gratuito "dorme": a primeira visita pode levar até ~1 minuto.
  const inicio = Date.now();
  await pagina.goto(URL, { timeout: 180_000 });
  await pagina.getByLabel('E-mail').waitFor({ timeout: 180_000 });
  ok(`Tela de login abriu em ${Math.round((Date.now() - inicio) / 1000)} s (HTTPS: ${pagina.url().startsWith('https')})`);
  await print('01-login');

  await pagina.getByLabel('E-mail').fill(EMAIL);
  await pagina.locator('input[autocomplete="current-password"]').fill(SENHA);
  await pagina.getByRole('button', { name: 'Entrar' }).click();
  await pagina.getByRole('heading', { name: 'Painel do dia' }).waitFor();
  await pagina.getByText('C01').first().waitFor();
  ok('Login e painel com os carrinhos de demonstração');
  await print('02-painel');

  await pagina.getByRole('link', { name: 'Nova saída' }).first().click();
  await pagina.getByLabel('Carrinho').locator('option', { hasText: 'C01' }).waitFor({ state: 'attached' });
  const opcoes = await pagina.getByLabel('Carrinho').locator('option').allInnerTexts();
  if (opcoes.some((o) => o.includes('C03'))) throw new Error('C03 (manutenção) não deveria aparecer');
  ok('Nova saída: C03 em manutenção não aparece (RN07)');
  await pagina.getByLabel('Carrinho').selectOption({ label: 'C01 · Disponível' });
  await pagina.getByLabel('Vendedor').selectOption({ label: 'João' });
  await pagina.getByLabel('Coco', { exact: true }).fill('20');
  await pagina.getByLabel('Chocolate', { exact: true }).fill('15');
  await print('03-nova-saida');
  await pagina.getByRole('button', { name: 'Registrar saída' }).click();
  await pagina.locator('.tag', { hasText: /^Na rua$/ }).waitFor();
  ok('Saída registrada: C01 na rua');

  await pagina.getByRole('link', { name: 'Registrar devolução do carrinho C01' }).click();
  await pagina.getByLabel('Chocolate devolvido').fill('17');
  await pagina.getByText('devolução maior que a saída (15)').waitFor();
  ok('Devolução impossível bloqueada (RN03)');
  await print('04-devolucao-invalida');
  await pagina.getByLabel('Coco devolvido').fill('4');
  await pagina.getByLabel('Chocolate devolvido').fill('3');
  await pagina.getByRole('button', { name: 'Calcular acerto' }).click();
  await pagina.getByText('A receber').waitFor();
  const t = await pagina.locator('body').innerText();
  if (!(t.includes('R$ 76,00') && t.includes('R$ 14,00') && t.includes('R$ 62,00'))) throw new Error('valores do acerto incorretos');
  ok('Acerto calculado: R$ 76,00 − R$ 14,00 = R$ 62,00');
  await print('05-acerto');

  await pagina.getByRole('button', { name: 'Confirmar pagamento' }).click();
  await pagina.getByText('Acerto quitado.').waitFor();
  ok('Pagamento registrado: acerto quitado');
  await print('06-quitado');

  if (errosConsole.length) throw new Error('Erros no console do navegador: ' + errosConsole.join(' | '));
  ok('Nenhum erro no console do navegador (CSP compatível)');
  console.log(`\nAmbiente implantado OK: ${passo} verificações.`);
} catch (e) {
  await print('FALHA').catch(() => {});
  console.log(`✘ ${e.message}`);
  process.exitCode = 1;
} finally {
  await navegador.close();
}
