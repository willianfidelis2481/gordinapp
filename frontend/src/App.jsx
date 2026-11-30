import { Routes, Route, Navigate } from 'react-router-dom';

// Telas previstas nos protótipos (T01–T09). Cada uma será criada em src/pages.
function EmConstrucao({ titulo }) {
  return <main style={{ padding: 24 }}><h1>{titulo}</h1><p>Em construção.</p></main>;
}

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<EmConstrucao titulo="Login" />} />
      <Route path="/painel" element={<EmConstrucao titulo="Painel do dia" />} />
      <Route path="/saidas/nova" element={<EmConstrucao titulo="Nova saída" />} />
      <Route path="/saidas/:id/devolucao" element={<EmConstrucao titulo="Devolução" />} />
      <Route path="/acertos/:id" element={<EmConstrucao titulo="Acerto" />} />
      <Route path="/relatorios" element={<EmConstrucao titulo="Relatórios" />} />
      <Route path="/cadastros/produtos" element={<EmConstrucao titulo="Produtos" />} />
      <Route path="/meu-historico" element={<EmConstrucao titulo="Meu histórico" />} />
      <Route path="/c/:slug" element={<EmConstrucao titulo="Página do carrinho" />} />
      <Route path="*" element={<Navigate to="/login" replace />} />
    </Routes>
  );
}
