import { NavLink } from 'react-router-dom';

export default function Layout({ children }) {
  return (
    <div className="app">
      <main className="conteudo">{children}</main>
      <nav className="nav-inferior" aria-label="Menu principal">
        <NavLink to="/painel"><span aria-hidden>⌂</span>Início</NavLink>
        <NavLink to="/saidas/nova"><span aria-hidden>⇄</span>Nova saída</NavLink>
        <NavLink to="/cadastros"><span aria-hidden>≡</span>Cadastros</NavLink>
      </nav>
    </div>
  );
}
