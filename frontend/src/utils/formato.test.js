import { describe, expect, it } from 'vitest';
import { formatarDataHora, formatarMoeda } from './formato.js';

describe('formatação', () => {
  it('CT43 – moeda em real com vírgula', () => {
    expect(formatarMoeda(62)).toBe('R$ 62,00');
    expect(formatarMoeda('1234.5')).toBe('R$ 1.234,50');
    expect(formatarMoeda(null)).toBe('R$ 0,00');
  });

  it('CT44 – data e hora curtas', () => {
    expect(formatarDataHora('2026-11-30T08:12:45')).toBe('30/11 08:12');
  });
});
