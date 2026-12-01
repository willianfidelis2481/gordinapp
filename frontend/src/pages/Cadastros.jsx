import { Link } from 'react-router-dom';
import Topo from '../components/Topo.jsx';

export default function Cadastros() {
  return (
    <>
      <Topo titulo="Cadastros" />
      <div className="pagina">
        <section className="card">
          <Link className="linha clicavel" to="/cadastros/produtos"><span><b>Produtos</b><br /><small>Sabores, preços e comissões</small></span><span>›</span></Link>
          <Link className="linha clicavel" to="/cadastros/vendedores"><span><b>Vendedores</b><br /><small>Quem sai com os carrinhos</small></span><span>›</span></Link>
          <Link className="linha clicavel" to="/cadastros/carrinhos"><span><b>Carrinhos</b><br /><small>Códigos, situação e etiqueta NFC</small></span><span>›</span></Link>
        </section>
      </div>
    </>
  );
}
