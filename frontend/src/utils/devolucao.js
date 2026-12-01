/**
 * Validação da devolução no navegador (mesma regra RN03 da API).
 * Serve para avisar o usuário antes de enviar; a API continua validando.
 * @param {{sabor:string, qtdSaida:number, devolvida:string|number, avaria:string|number}[]} itens
 * @returns {Record<number,string>} erros por índice do item
 */
export function validarDevolucao(itens) {
  const erros = {};
  itens.forEach((item, i) => {
    const devolvida = Number(item.devolvida);
    const avaria = Number(item.avaria);
    if (item.devolvida === '' || item.avaria === '') {
      erros[i] = `${item.sabor}: preencha devolvido e avaria (use 0).`;
    } else if (!Number.isInteger(devolvida) || !Number.isInteger(avaria) || devolvida < 0 || avaria < 0) {
      erros[i] = `${item.sabor}: use números inteiros a partir de 0.`;
    } else if (devolvida + avaria > item.qtdSaida) {
      erros[i] = `${item.sabor}: devolução maior que a saída (${item.qtdSaida}).`;
    }
  });
  return erros;
}

/** Quantidade vendida de um item (RN04). */
export function qtdVendida(item) {
  return item.qtdSaida - Number(item.devolvida || 0) - Number(item.avaria || 0);
}
