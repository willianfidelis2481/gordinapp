import { useNavigate } from 'react-router-dom';

/** Barra laranja do topo, com botão de voltar opcional. */
export default function Topo({ titulo, subtitulo, voltar, acao }) {
  const navigate = useNavigate();
  return (
    <header className="topo">
      {voltar && (
        <button type="button" className="voltar" onClick={() => navigate(voltar)} aria-label="Voltar">←</button>
      )}
      <div className="topo-titulo">
        <h1>{titulo}</h1>
        {subtitulo && <small>{subtitulo}</small>}
      </div>
      {acao}
    </header>
  );
}
