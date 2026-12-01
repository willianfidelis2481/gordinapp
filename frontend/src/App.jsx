import { Navigate, Route, Routes } from 'react-router-dom';
import { useAuth } from './services/auth.jsx';
import Layout from './components/Layout.jsx';
import Login from './pages/Login.jsx';
import Painel from './pages/Painel.jsx';
import NovaSaida from './pages/NovaSaida.jsx';
import Devolucao from './pages/Devolucao.jsx';
import Acerto from './pages/Acerto.jsx';
import Cadastros from './pages/Cadastros.jsx';
import Produtos from './pages/Produtos.jsx';
import Vendedores from './pages/Vendedores.jsx';
import Carrinhos from './pages/Carrinhos.jsx';

/** Só deixa entrar nas telas internas quem fez login. */
function Protegida({ children }) {
  const { usuario } = useAuth();
  return usuario ? <Layout>{children}</Layout> : <Navigate to="/login" replace />;
}

export default function App() {
  const { usuario } = useAuth();
  return (
    <Routes>
      <Route path="/login" element={usuario ? <Navigate to="/painel" replace /> : <Login />} />
      <Route path="/painel" element={<Protegida><Painel /></Protegida>} />
      <Route path="/saidas/nova" element={<Protegida><NovaSaida /></Protegida>} />
      <Route path="/saidas/:id/devolucao" element={<Protegida><Devolucao /></Protegida>} />
      <Route path="/acertos/:id" element={<Protegida><Acerto /></Protegida>} />
      <Route path="/cadastros" element={<Protegida><Cadastros /></Protegida>} />
      <Route path="/cadastros/produtos" element={<Protegida><Produtos /></Protegida>} />
      <Route path="/cadastros/vendedores" element={<Protegida><Vendedores /></Protegida>} />
      <Route path="/cadastros/carrinhos" element={<Protegida><Carrinhos /></Protegida>} />
      <Route path="*" element={<Navigate to={usuario ? '/painel' : '/login'} replace />} />
    </Routes>
  );
}
