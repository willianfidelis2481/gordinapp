import { useEffect, useRef, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { api } from '../services/api.js';
import { useCarregar } from '../hooks/useCarregar.js';
import { qtdVendida, validarDevolucao } from '../utils/devolucao.js';
import { formatarDataHora } from '../utils/formato.js';
import Topo from '../components/Topo.jsx';
import Aviso from '../components/Aviso.jsx';

export default function Devolucao() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { dados: saida, erro: erroCarga, carregando } = useCarregar(() => api(`/saidas/${id}`), [id]);
  const [itens, setItens] = useState([]);
  const [erro, setErro] = useState(null);
  const [enviando, setEnviando] = useState(false);

  // Preenche os campos uma única vez por saída: nunca apaga o que o usuário já digitou (D06).
  const saidaPreenchida = useRef(null);
  useEffect(() => {
    if (saida && saidaPreenchida.current !== saida.id) {
      saidaPreenchida.current = saida.id;
      setItens(saida.itens.map((i) => ({ ...i, devolvida: 0, avaria: 0 })));
    }
  }, [saida]);

  const errosItens = validarDevolucao(itens);
  const temErro = Object.keys(errosItens).length > 0;

  function alterar(indice, campo, valor) {
    const texto = valor === '' ? '' : String(Math.trunc(Number(valor)));
    setItens(itens.map((it, i) => (i === indice ? { ...it, [campo]: texto } : it)));
  }

  async function calcular(e) {
    e.preventDefault();
    if (temErro) return;
    setErro(null);
    setEnviando(true);
    try {
      const corpo = { itens: itens.map((i) => ({ produtoId: i.produtoId, devolvida: Number(i.devolvida), avaria: Number(i.avaria) })) };
      const acerto = await api(`/saidas/${id}/devolucao`, { metodo: 'POST', corpo });
      navigate(`/acertos/${acerto.id}`);
    } catch (err) {
      setErro(err);
    } finally {
      setEnviando(false);
    }
  }

  const fechada = saida?.status === 'FECHADA';

  return (
    <>
      <Topo titulo={`Devolução${saida ? ' · ' + saida.carrinhoCodigo : ''}`}
            subtitulo={saida ? `${saida.vendedorNome} · saiu ${formatarDataHora(saida.dataHoraSaida)}` : ''}
            voltar="/painel" />
      <form className="pagina" onSubmit={calcular}>
        <Aviso erro={erroCarga} />
        {carregando && !saida && <p className="vazio" role="status">Carregando…</p>}
        {fechada && <Aviso erro={new Error('Esta saída já foi fechada.')} />}
        {saida && !fechada && (
          <>
            <section className="card">
              <div className="grade cabecalho"><span>Sabor</span><span>Saiu</span><span>Voltou</span><span>Avaria</span></div>
              {itens.map((it, i) => (
                <div key={it.produtoId}>
                  <div className="grade">
                    <span>{it.sabor}<br /><small>vendido: {errosItens[i] ? '—' : qtdVendida(it)}</small></span>
                    <span>{it.qtdSaida}</span>
                    <input type="number" inputMode="numeric" min="0" aria-label={`${it.sabor} devolvido`}
                           className={errosItens[i] ? 'invalido' : ''} value={it.devolvida}
                           onChange={(e) => alterar(i, 'devolvida', e.target.value)} />
                    <input type="number" inputMode="numeric" min="0" aria-label={`${it.sabor} avaria`}
                           className={errosItens[i] ? 'invalido' : ''} value={it.avaria}
                           onChange={(e) => alterar(i, 'avaria', e.target.value)} />
                  </div>
                  {errosItens[i] && <p className="erro-campo">{errosItens[i]}</p>}
                </div>
              ))}
            </section>
            <Aviso erro={erro} />
            <button className="btn" disabled={temErro || enviando}>{enviando ? 'Calculando…' : 'Calcular acerto'}</button>
            {temErro && <p className="dica">Corrija os campos destacados para continuar.</p>}
          </>
        )}
      </form>
    </>
  );
}
