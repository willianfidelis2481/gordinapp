// Cliente HTTP único para a API. A URL vem de variável de ambiente (VITE_API_URL).
const BASE_URL = import.meta.env.VITE_API_URL ?? '/api';

let token = null; // guardado só em memória, nunca em localStorage
export function definirToken(novoToken) { token = novoToken; }

export async function api(caminho, { metodo = 'GET', corpo } = {}) {
  const resposta = await fetch(`${BASE_URL}${caminho}`, {
    method: metodo,
    headers: {
      'Content-Type': 'application/json',
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
    },
    body: corpo ? JSON.stringify(corpo) : undefined,
  });
  if (!resposta.ok) throw new Error(`Erro ${resposta.status}`);
  return resposta.status === 204 ? null : resposta.json();
}
