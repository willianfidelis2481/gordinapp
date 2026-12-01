import { Link } from 'react-router-dom';
import { api } from '../services/api.js';
import { useAuth } from '../services/auth.jsx';
import { useCarregar } from '../hooks/useCarregar.js';
import { formatarData, formatarDataHora, formatarMoeda } from '../utils/formato.js';
import Topo from '../components/Topo.jsx';
import Aviso from '../components/Aviso.jsx';

const SITUACAO = {
  naRua: ['Na rua', 'tag-azul'],
  ATIVO: ['Disponível', 'tag-ok'],
  MANUTENCAO: ['Manutenção', 'tag-erro'],
};

export default function Painel() {
  const { sair } = useAuth();
  const { dados: p, erro, carregando } = useCarregar(() => api('/relatorios/painel'));

  return (
    <>
      <Topo titulo="Painel do dia" subtitulo={p ? formatarData(p.data) : ''}
            acao={<button type="button" className="sair" onClick={sair}>Sair</button>} />
      <div className="pagina">
        <Aviso erro={erro} />
        {carregando && !p && <p className="vazio">Carregando…</p>}
        {p && (
          <>
            <div className="kpis">
              <div className="kpi"><span>Carrinhos na rua</span><b>{p.carrinhosNaRua} de {p.totalCarrinhos}</b></div>
              <div className="kpi"><span>Vendido hoje</span><b>{formatarMoeda(p.vendidoHoje)}</b></div>
              <div className="kpi"><span>Picolés vendidos</span><b>{p.picolesVendidosHoje}</b></div>
              <div className="kpi"><span>Acertos pendentes</span>
                <b className={p.acertosPendentes.length ? 'alerta' : ''}>{p.acertosPendentes.length}</b></div>
            </div>

            <section className="card">
              <h2>Carrinhos</h2>
              {p.carrinhos.length === 0 && <p className="vazio">Nenhum carrinho cadastrado. <Link to="/cadastros/carrinhos">Cadastrar</Link></p>}
              {p.carrinhos.map((c) => {
                const [rotulo, cor] = c.naRua ? SITUACAO.naRua : SITUACAO[c.status];
                const conteudo = (
                  <>
                    <span><b>{c.codigo}</b> · {c.vendedorNome ?? '—'}</span>
                    <span className={`tag ${cor}`}>{rotulo}</span>
                  </>
                );
                return c.naRua
                  ? <Link key={c.id} className="linha clicavel" to={`/saidas/${c.saidaId}/devolucao`}
                          aria-label={`Registrar devolução do carrinho ${c.codigo}`}>{conteudo}</Link>
                  : <div key={c.id} className="linha">{conteudo}</div>;
              })}
            </section>

            <section className="card">
              <h2>Acertos pendentes</h2>
              {p.acertosPendentes.length === 0 && <p className="vazio">Nenhum acerto pendente.</p>}
              {p.acertosPendentes.map((a) => (
                <Link key={a.id} to={`/acertos/${a.id}`} className="linha clicavel">
                  <span>{a.vendedorNome} · {formatarDataHora(a.dataHoraSaida)}</span>
                  <span><b>{formatarMoeda(a.saldo)}</b>{' '}
                    <span className={`tag ${a.status === 'PARCIAL' ? 'tag-alerta' : 'tag-erro'}`}>
                      {a.status === 'PARCIAL' ? 'Parcial' : 'Pendente'}</span></span>
                </Link>
              ))}
            </section>
          </>
        )}
      </div>
      <Link to="/saidas/nova" className="fab" aria-label="Nova saída">+</Link>
    </>
  );
}
