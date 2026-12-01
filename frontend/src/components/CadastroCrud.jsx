import { useState } from 'react';
import { api } from '../services/api.js';
import { useCarregar } from '../hooks/useCarregar.js';
import Topo from './Topo.jsx';
import Aviso from './Aviso.jsx';

/**
 * Tela genérica de cadastro: lista + formulário de inclusão/edição.
 * campos: [{ nome, rotulo, tipo: 'texto'|'dinheiro'|'opcoes'|'ativo', opcoes?, obrigatorio? }]
 */
export default function CadastroCrud({ titulo, endpoint, campos, vazio, resumo, paraFormulario }) {
  const { dados: itens, erro: erroCarga, recarregar } = useCarregar(() => api(endpoint), [endpoint]);
  const [form, setForm] = useState(null); // null = fechado; {id?, ...valores}
  const [erro, setErro] = useState(null);
  const [salvando, setSalvando] = useState(false);

  function abrir(item) {
    setErro(null);
    setForm(item ? { id: item.id, ...paraFormulario(item) } : { ...vazio });
  }

  async function salvar(e) {
    e.preventDefault();
    setErro(null);
    setSalvando(true);
    const { id, ...valores } = form;
    const corpo = Object.fromEntries(Object.entries(valores).map(([k, v]) => {
      const campo = campos.find((c) => c.nome === k);
      if (campo?.tipo === 'dinheiro') return [k, v === '' ? null : Number(String(v).replace(',', '.'))];
      return [k, v === '' ? null : v];
    }));
    try {
      await api(id ? `${endpoint}/${id}` : endpoint, { metodo: id ? 'PUT' : 'POST', corpo });
      setForm(null);
      await recarregar();
    } catch (err) {
      setErro(err);
    } finally {
      setSalvando(false);
    }
  }

  return (
    <>
      <Topo titulo={titulo} voltar="/cadastros"
            acao={!form && <button type="button" className="sair" onClick={() => abrir(null)}>+ Novo</button>} />
      <div className="pagina">
        <Aviso erro={erroCarga} />
        {form && (
          <form className="card pilha" onSubmit={salvar}>
            <h2>{form.id ? 'Editar' : 'Novo cadastro'}</h2>
            {campos.map((c) => (
              c.tipo === 'ativo' ? (
                <label key={c.nome} className="check">
                  <input type="checkbox" checked={form[c.nome]} onChange={(e) => setForm({ ...form, [c.nome]: e.target.checked })} />
                  {c.rotulo}
                </label>
              ) : c.tipo === 'opcoes' ? (
                <label key={c.nome}>{c.rotulo}
                  <select value={form[c.nome]} onChange={(e) => setForm({ ...form, [c.nome]: e.target.value })}>
                    {c.opcoes.map(([v, r]) => <option key={v} value={v}>{r}</option>)}
                  </select>
                </label>
              ) : (
                <label key={c.nome}>{c.rotulo}
                  <input value={form[c.nome] ?? ''} required={c.obrigatorio}
                         inputMode={c.tipo === 'dinheiro' ? 'decimal' : 'text'}
                         onChange={(e) => setForm({ ...form, [c.nome]: e.target.value })} />
                </label>
              )
            ))}
            <Aviso erro={erro} />
            <div className="botoes">
              <button type="button" className="btn btn2" onClick={() => setForm(null)}>Cancelar</button>
              <button className="btn" disabled={salvando}>{salvando ? 'Salvando…' : 'Salvar'}</button>
            </div>
          </form>
        )}
        <section className="card">
          {itens?.length === 0 && <p className="vazio">Nenhum cadastro ainda. Toque em “+ Novo”.</p>}
          {itens?.map((item) => (
            <button type="button" key={item.id} className="linha clicavel" onClick={() => abrir(item)}>
              {resumo(item)}
            </button>
          ))}
        </section>
      </div>
    </>
  );
}
