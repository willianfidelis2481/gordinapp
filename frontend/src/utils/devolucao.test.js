import { describe, expect, it } from 'vitest';
import { qtdVendida, validarDevolucao } from './devolucao.js';

const item = (devolvida, avaria, qtdSaida = 15) => ({ sabor: 'Chocolate', qtdSaida, devolvida, avaria });

describe('validarDevolucao (RN03 no navegador)', () => {
  it('CT38 – aceita devolução dentro do limite', () => {
    expect(validarDevolucao([item(3, 0), item(15, 0)])).toEqual({});
  });

  it('CT39 – acusa devolução maior que a saída no item certo', () => {
    const erros = validarDevolucao([item(3, 0), item(17, 0)]);
    expect(Object.keys(erros)).toEqual(['1']);
    expect(erros[1]).toContain('maior que a saída (15)');
  });

  it('CT40 – soma devolvido + avaria', () => {
    expect(validarDevolucao([item(10, 6)])[0]).toContain('maior que a saída');
  });

  it('CT41 – recusa campo vazio, negativo ou decimal', () => {
    expect(validarDevolucao([item('', 0)])[0]).toContain('preencha');
    expect(validarDevolucao([item(-1, 0)])[0]).toContain('inteiros');
    expect(validarDevolucao([item(1.5, 0)])[0]).toContain('inteiros');
  });
});

describe('qtdVendida (RN04)', () => {
  it('CT42 – vendido = saída − devolvido − avaria', () => {
    expect(qtdVendida(item(2, 1, 20))).toBe(17);
  });
});
