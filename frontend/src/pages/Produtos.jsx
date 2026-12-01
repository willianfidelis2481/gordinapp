import CadastroCrud from '../components/CadastroCrud.jsx';
import { formatarMoeda } from '../utils/formato.js';

export default function Produtos() {
  return (
    <CadastroCrud
      titulo="Produtos" endpoint="/produtos"
      vazio={{ sabor: '', categoria: '', preco: '', comissaoUnitaria: '', ativo: true }}
      paraFormulario={(p) => ({ sabor: p.sabor, categoria: p.categoria ?? '', preco: p.preco, comissaoUnitaria: p.comissaoUnitaria, ativo: p.ativo })}
      campos={[
        { nome: 'sabor', rotulo: 'Sabor', obrigatorio: true },
        { nome: 'categoria', rotulo: 'Categoria (ex.: Fruta, Cremoso)' },
        { nome: 'preco', rotulo: 'Preço de venda (R$)', tipo: 'dinheiro', obrigatorio: true },
        { nome: 'comissaoUnitaria', rotulo: 'Comissão por picolé (R$)', tipo: 'dinheiro', obrigatorio: true },
        { nome: 'ativo', rotulo: 'Disponível para saídas', tipo: 'ativo' },
      ]}
      resumo={(p) => (
        <>
          <span className={p.ativo ? '' : 'apagado'}><b>{p.sabor}</b><br />
            <small>{p.categoria ?? 'Sem categoria'} · comissão {formatarMoeda(p.comissaoUnitaria)}</small></span>
          {p.ativo ? <span>{formatarMoeda(p.preco)}</span> : <span className="tag tag-erro">Inativo</span>}
        </>
      )}
    />
  );
}
