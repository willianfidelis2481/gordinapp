import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import { api, definirToken, quandoSessaoExpirar } from './api.js';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [usuario, setUsuario] = useState(null);

  const sair = useCallback(() => {
    definirToken(null);
    setUsuario(null);
  }, []);

  useEffect(() => quandoSessaoExpirar(sair), [sair]);

  const entrar = useCallback(async (email, senha) => {
    const resp = await api('/auth/login', { metodo: 'POST', corpo: { email, senha } });
    definirToken(resp.token);
    setUsuario({ nome: resp.nome, perfil: resp.perfil });
  }, []);

  const valor = useMemo(() => ({ usuario, entrar, sair }), [usuario, entrar, sair]);
  return <AuthContext.Provider value={valor}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  return useContext(AuthContext);
}
