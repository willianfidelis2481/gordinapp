import { useState } from 'react';
import { useAuth } from '../services/auth.jsx';
import Aviso from '../components/Aviso.jsx';

export default function Login() {
  const { entrar } = useAuth();
  const [email, setEmail] = useState('');
  const [senha, setSenha] = useState('');
  const [mostrar, setMostrar] = useState(false);
  const [erro, setErro] = useState(null);
  const [enviando, setEnviando] = useState(false);

  async function enviar(e) {
    e.preventDefault();
    setErro(null);
    setEnviando(true);
    try {
      await entrar(email, senha);
    } catch (err) {
      setErro(err);
      setSenha('');
    } finally {
      setEnviando(false);
    }
  }

  return (
    <div className="login">
      <form onSubmit={enviar} className="login-form">
        <div className="marca">
          <div className="logo" aria-hidden>G</div>
          <h1>GordinApp</h1>
          <p>Controle de carrinhos e acertos</p>
        </div>
        <label>E-mail
          <input type="email" autoComplete="username" required value={email} onChange={(e) => setEmail(e.target.value)} />
        </label>
        <label>Senha
          <div className="senha">
            <input type={mostrar ? 'text' : 'password'} autoComplete="current-password" required
                   value={senha} onChange={(e) => setSenha(e.target.value)} />
            <button type="button" className="link" onClick={() => setMostrar(!mostrar)}>{mostrar ? 'ocultar' : 'mostrar'}</button>
          </div>
        </label>
        <Aviso erro={erro} />
        <button className="btn" disabled={enviando}>{enviando ? 'Entrando…' : 'Entrar'}</button>
      </form>
    </div>
  );
}
