import { useEffect, useMemo, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { api } from '../services/api.js';
import { useCarregar } from '../hooks/useCarregar.js';
import { formatarMoeda } from '../utils/formato.js';
import Topo from '../components/Topo.jsx';
import Aviso from '../components/Aviso.jsx';
import Quantidade from '../components/Quantidade.jsx';

export default function NovaSaida() {
  const navigate = useNavigate();
  const { dados, erro: erroCarga, carregando } = useCarregar(async () => {
    const [carrinhos, vendedores, produtos, abertas] = await Promise.all([
      api('/carrinhos'), api('/vendedores'), api('/produtos'), api('/saidas/abertas'),
    ]);
    return { carrinhos, vendedores, produtos, abertas };
  });

  const [carrinhoId, setCarrinhoId] = useState('');
  const [vendedorId, setVendedorId] = useState('');
  const [qtds, setQtds] = useState({});
  const [erro, setErro] = useState(null);
  const [enviando, setEnviando] = useState(false);

  // RN01, RN02 e RN07: só mostra carrinhos ativos que não estão na rua e vendedores livres.
  const opcoes = useMemo(() => {
    if (!dados) return null;
    const carrinhosNaRua = new Set(dados.abertas.map((s) => s.carrinhoId));
    const vendedoresNaRua = new Set(dados.abertas.map((s) => s.vendedorId));
    return {
      carrinhos: dados.carrinhos.filter((c) => c.status === 'ATIVO' && !carrinhosNaRua.has(c.id)),
      vendedores: dados.vendedores.filter((v) => v.ativo && !vendedoresNaRua.has(v.id)),
      produtos: dados.produtos.filter((p) => p.ativo),
    };
  }, [dados]);

  useEffect(() => {
    if (opcoes) setQtds(Object.fromEntries(opcoes.produtos.map((p) => [p.id, 0])));
  }, [opcoes]);

  const total = Object.values(qtds).reduce((s, q) => s + (Number(q) || 0), 0);

  async function registrar(e) {
    e.preventDefault();
    setErro(null);
    const itens = Object.entries(qtds)
      .filter(([, q]) => Number(q) > 0)
      .map(([produtoId, quantidade]) => ({ produtoId: Number(produtoId), quantidade: Number(quantidade) }));
    if (!carrinhoId || !vendedorId || itens.length === 0) {
      setErro(new Error('Escolha o carrinho, o vendedor e pelo menos um sabor.'));
      return;
    }
    setEnviando(true);
    try {
      await api('/saidas', { metodo: 'POST', corpo: { carrinhoId: Number(carrinhoId), vendedorId: Number(vendedorId), itens } });
      navigate('/painel');
    } catch (err) {
      setErro(err);
    } finally {
      setEnviando(false);
    }
  }

  return (
    <>
      <Topo titulo="Nova saída" voltar="/painel" />
      <form className="pagina" onSubmit={registrar}>
        <Aviso erro={erroCarga} />
        {carregando && !opcoes && <p className="vazio" role="status">Carregando…</p>}
        {opcoes && (
          <>
            <label>Carrinho
              <select value={carrinhoId} onChange={(e) => setCarrinhoId(e.target.value)}>
                <option value="">Selecione…</option>
                {opcoes.carrinhos.map((c) => <option key={c.id} value={c.id}>{c.codigo} · Disponível</option>)}
              </select>
            </label>
            {opcoes.carrinhos.length === 0 && <p className="dica">Nenhum carrinho disponível no momento.</p>}
            <label>Vendedor
              <select value={vendedorId} onChange={(e) => setVendedorId(e.target.value)}>
                <option value="">Selecione…</option>
                {opcoes.vendedores.map((v) => <option key={v.id} value={v.id}>{v.nome}</option>)}
              </select>
            </label>

            <section className="card">
              <h2>Quantidade por sabor</h2>
              {opcoes.produtos.length === 0 && <p className="vazio">Cadastre os sabores primeiro.</p>}
              {opcoes.produtos.map((p) => (
                <div key={p.id} className="linha">
                  <span>{p.sabor}<br /><small>{formatarMoeda(p.preco)}</small></span>
                  <Quantidade rotulo={p.sabor} valor={qtds[p.id] ?? 0}
                              onChange={(v) => setQtds({ ...qtds, [p.id]: v })} />
                </div>
              ))}
            </section>
            <div className="total"><span>Total de picolés</span><b>{total}</b></div>
            <Aviso erro={erro} />
            <button className="btn" disabled={enviando}>{enviando ? 'Registrando…' : 'Registrar saída'}</button>
          </>
        )}
      </form>
    </>
  );
}
