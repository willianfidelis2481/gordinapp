import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { api } from '../services/api.js';
import { useCarregar } from '../hooks/useCarregar.js';
import { formatarDataHora, formatarMoeda } from '../utils/formato.js';
import Topo from '../components/Topo.jsx';
import Aviso from '../components/Aviso.jsx';

const FORMAS = [['PIX', 'PIX'], ['DINHEIRO', 'Dinheiro'], ['CARTAO', 'Cartão']];
const STATUS = { PENDENTE: ['Pendente', 'tag-erro'], PARCIAL: ['Parcial', 'tag-alerta'], PAGO: ['Pago', 'tag-ok'] };

export default function Acerto() {
  const { id } = useParams();
  const { dados, erro: erroCarga, carregando } = useCarregar(() => api(`/acertos/${id}`), [id]);
  const [acerto, setAcerto] = useState(null);
  const [forma, setForma] = useState('PIX');
  const [valor, setValor] = useState('');
  const [erro, setErro] = useState(null);
  const [sucesso, setSucesso] = useState(null);
  const [enviando, setEnviando] = useState(false);

  useEffect(() => {
    if (dados) {
      setAcerto(dados);
      setValor(Number(dados.saldo).toFixed(2));
    }
  }, [dados]);

  async function pagar(e) {
    e.preventDefault();
    setErro(null);
    setSucesso(null);
    setEnviando(true);
    try {
      const novo = await api(`/acertos/${id}/pagamentos`, {
        metodo: 'POST', corpo: { valor: Number(String(valor).replace(',', '.')), formaPagamento: forma },
      });
      setAcerto(novo);
      setValor(Number(novo.saldo).toFixed(2));
      setSucesso(novo.status === 'PAGO' ? 'Acerto quitado.' : `Pagamento registrado. Falta ${formatarMoeda(novo.saldo)}.`);
    } catch (err) {
      setErro(err);
    } finally {
      setEnviando(false);
    }
  }

  const a = acerto;
  return (
    <>
      <Topo titulo={`Acerto${a ? ' · ' + a.vendedorNome : ''}`}
            subtitulo={a ? `Carrinho ${a.carrinhoCodigo} · ${formatarDataHora(a.dataHoraSaida)}` : ''} voltar="/painel" />
      <div className="pagina">
        <Aviso erro={erroCarga} />
        {carregando && !a && <p className="vazio" role="status">Carregando…</p>}
        {a && (
          <>
            <section className="card">
              <h2>Vendido por sabor</h2>
              {a.linhas.map((l) => (
                <div key={l.sabor} className="linha"><span>{l.sabor} · {l.qtdVendida} un</span><span>{formatarMoeda(l.valor)}</span></div>
              ))}
            </section>
            <section className="card">
              <div className="linha"><span>Valor bruto</span><span>{formatarMoeda(a.valorBruto)}</span></div>
              <div className="linha"><span>Comissão ({a.totalVendido} un)</span><span className="negativo">− {formatarMoeda(a.valorComissao)}</span></div>
              <div className="linha destaque"><span>A receber</span><span>{formatarMoeda(a.valorLiquido)}</span></div>
              {Number(a.valorPago) > 0 && <div className="linha"><span>Já pago</span><span>{formatarMoeda(a.valorPago)}</span></div>}
              <div className="linha"><span>Situação</span><span className={`tag ${STATUS[a.status][1]}`}>{STATUS[a.status][0]}</span></div>
            </section>

            <Aviso erro={erro} sucesso={sucesso} />

            {a.status !== 'PAGO' ? (
              <form onSubmit={pagar} className="pilha">
                <div>
                  <span className="rotulo">Forma de pagamento</span>
                  <div className="segmentos" role="radiogroup" aria-label="Forma de pagamento">
                    {FORMAS.map(([v, rotulo]) => (
                      <button type="button" key={v} role="radio" aria-checked={forma === v}
                              className={forma === v ? 'ativo' : ''} onClick={() => setForma(v)}>{rotulo}</button>
                    ))}
                  </div>
                </div>
                <label>Valor recebido (R$)
                  <input inputMode="decimal" value={valor} onChange={(e) => setValor(e.target.value)} />
                </label>
                <button className="btn" disabled={enviando}>{enviando ? 'Registrando…' : 'Confirmar pagamento'}</button>
              </form>
            ) : (
              <Link to="/painel" className="btn">Voltar ao painel</Link>
            )}
          </>
        )}
      </div>
    </>
  );
}
