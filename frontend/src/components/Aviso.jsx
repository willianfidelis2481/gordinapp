/** Caixa de erro ou sucesso. Lista também os campos inválidos devolvidos pela API. */
export default function Aviso({ erro, sucesso }) {
  if (sucesso) return <div className="aviso aviso-ok" role="status">{sucesso}</div>;
  if (!erro) return null;
  return (
    <div className="aviso aviso-erro" role="alert">
      {erro.message}
      {erro.campos?.length > 0 && (
        <ul>{erro.campos.map((c) => <li key={c.campo}>{c.campo}: {c.mensagem}</li>)}</ul>
      )}
    </div>
  );
}
