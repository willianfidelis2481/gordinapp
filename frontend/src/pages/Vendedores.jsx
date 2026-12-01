import CadastroCrud from '../components/CadastroCrud.jsx';

export default function Vendedores() {
  return (
    <CadastroCrud
      titulo="Vendedores" endpoint="/vendedores"
      vazio={{ nome: '', telefone: '', ativo: true }}
      paraFormulario={(v) => ({ nome: v.nome, telefone: v.telefone ?? '', ativo: v.ativo })}
      campos={[
        { nome: 'nome', rotulo: 'Nome', obrigatorio: true },
        { nome: 'telefone', rotulo: 'Telefone' },
        { nome: 'ativo', rotulo: 'Em atividade', tipo: 'ativo' },
      ]}
      resumo={(v) => (
        <>
          <span className={v.ativo ? '' : 'apagado'}><b>{v.nome}</b><br /><small>{v.telefone || 'Sem telefone'}</small></span>
          {!v.ativo && <span className="tag tag-erro">Inativo</span>}
        </>
      )}
    />
  );
}
