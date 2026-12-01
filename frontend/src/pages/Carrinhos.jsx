import CadastroCrud from '../components/CadastroCrud.jsx';

const STATUS = [['ATIVO', 'Ativo'], ['MANUTENCAO', 'Em manutenção'], ['INATIVO', 'Inativo']];
const COR = { ATIVO: 'tag-ok', MANUTENCAO: 'tag-alerta', INATIVO: 'tag-erro' };

export default function Carrinhos() {
  return (
    <CadastroCrud
      titulo="Carrinhos" endpoint="/carrinhos"
      vazio={{ codigo: '', status: 'ATIVO', nfcUid: '' }}
      paraFormulario={(c) => ({ codigo: c.codigo, status: c.status, nfcUid: c.nfcUid ?? '' })}
      campos={[
        { nome: 'codigo', rotulo: 'Código (ex.: C01)', obrigatorio: true },
        { nome: 'status', rotulo: 'Situação', tipo: 'opcoes', opcoes: STATUS },
        { nome: 'nfcUid', rotulo: 'UID da etiqueta NFC (opcional)' },
      ]}
      resumo={(c) => (
        <>
          <span><b>{c.codigo}</b><br /><small>/c/{c.slugPublico}</small></span>
          <span className={`tag ${COR[c.status]}`}>{STATUS.find(([v]) => v === c.status)[1]}</span>
        </>
      )}
    />
  );
}
