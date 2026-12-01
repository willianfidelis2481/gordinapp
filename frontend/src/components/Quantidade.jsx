/** Campo numérico com botões grandes de − e + (pensado para o celular). */
export default function Quantidade({ valor, onChange, rotulo, passo = 5 }) {
  const n = Number(valor) || 0;
  return (
    <div className="qtd">
      <button type="button" aria-label={`Diminuir ${rotulo}`} onClick={() => onChange(Math.max(0, n - passo))}>−</button>
      <input
        type="number" inputMode="numeric" min="0" max="1000" aria-label={rotulo}
        value={valor} onChange={(e) => onChange(e.target.value === '' ? '' : Math.max(0, Math.trunc(Number(e.target.value))))}
      />
      <button type="button" aria-label={`Aumentar ${rotulo}`} onClick={() => onChange(Math.min(1000, n + passo))}>+</button>
    </div>
  );
}
