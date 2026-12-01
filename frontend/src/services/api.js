// Cliente HTTP único para a API. A URL vem de variável de ambiente (VITE_API_URL).
const BASE_URL = import.meta.env.VITE_API_URL ?? '/api';

let token = null; // guardado só em memória, nunca em localStorage (protege contra XSS)
let aoExpirar = () => {};

export function definirToken(novoToken) { token = novoToken; }
export function quandoSessaoExpirar(callback) { aoExpirar = callback; }

/** Erro com a mensagem amigável devolvida pela API. */
export class ErroApi extends Error {
  constructor(status, corpo) {
    super(corpo?.mensagem ?? `Erro ${status}`);
    this.status = status;
    this.regra = corpo?.regra ?? null;
    this.campos = corpo?.campos ?? [];
  }
}

export async function api(caminho, { metodo = 'GET', corpo } = {}) {
  let resposta;
  try {
    resposta = await fetch(`${BASE_URL}${caminho}`, {
      method: metodo,
      headers: {
        'Content-Type': 'application/json',
        ...(token ? { Authorization: `Bearer ${token}` } : {}),
      },
      body: corpo ? JSON.stringify(corpo) : undefined,
    });
  } catch {
    throw new ErroApi(0, { mensagem: 'Sem conexão com o servidor. Verifique a internet e tente de novo.' });
  }

  const texto = await resposta.text();
  const dados = texto ? JSON.parse(texto) : null;

  if (resposta.status === 401 && token) {
    aoExpirar(); // token vencido ou inválido: volta para o login
  }
  if (!resposta.ok) throw new ErroApi(resposta.status, dados);
  return dados;
}
