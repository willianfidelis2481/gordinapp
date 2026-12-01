const moeda = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' });

/** 62 → "R$ 62,00". Aceita número ou texto vindo da API. */
export function formatarMoeda(valor) {
  const n = Number(valor ?? 0);
  return moeda.format(Number.isFinite(n) ? n : 0).replace(/ /g, ' ');
}

/** "2026-11-30T08:12:00" → "30/11 08:12" */
export function formatarDataHora(iso) {
  if (!iso) return '';
  const [data, hora = ''] = iso.split('T');
  const [, mes, dia] = data.split('-');
  return `${dia}/${mes} ${hora.slice(0, 5)}`;
}

/** "2026-11-30" → "30/11/2026" */
export function formatarData(iso) {
  if (!iso) return '';
  const [ano, mes, dia] = iso.split('-');
  return `${dia}/${mes}/${ano}`;
}
