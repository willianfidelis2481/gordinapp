// CT57 – Regressão do defeito D06: uma resposta atrasada da API não pode apagar o que o usuário digitou.
// Pré-requisitos: API e front-end rodando, com o carrinho C01 na rua (saída aberta).
// Uso: E2E_EMAIL=... E2E_SENHA=... node regressao-d06.mjs
import { chromium } from 'playwright';

const URL = process.env.E2E_URL ?? 'http://localhost:5173';
const navegador = await chromium.launch();
const pagina = await navegador.newPage({ viewport: { width: 390, height: 844 } });

let chamadas = 0;
await pagina.route(/\/api\/saidas\/\d+$/, async (rota) => {
  chamadas++;
  if (chamadas === 2) await new Promise((r) => setTimeout(r, 2500)); // atrasa a 2ª resposta de propósito
  await rota.continue();
});

await pagina.goto(URL);
await pagina.getByLabel('E-mail').fill(process.env.E2E_EMAIL);
await pagina.locator('input[autocomplete="current-password"]').fill(process.env.E2E_SENHA);
await pagina.getByRole('button', { name: 'Entrar' }).click();
await pagina.getByRole('link', { name: 'Registrar devolução do carrinho C01' }).click();
await pagina.getByLabel('Coco devolvido').fill('4');
await pagina.waitForTimeout(3500);
const valor = await pagina.getByLabel('Coco devolvido').inputValue();
await navegador.close();

console.log(`requisições da saída: ${chamadas}; valor digitado após a resposta atrasada: ${valor}`);
if (valor !== '4') {
  console.log('✘ CT57 o valor digitado foi apagado (D06)');
  process.exit(1);
}
console.log('✔ CT57 o valor digitado foi mantido');
