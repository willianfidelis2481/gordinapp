import { useCallback, useEffect, useState } from 'react';

/** Busca dados ao abrir a tela e expõe carregando/erro/recarregar. */
export function useCarregar(buscar, dependencias = []) {
  const [dados, setDados] = useState(null);
  const [erro, setErro] = useState(null);
  const [carregando, setCarregando] = useState(true);

  // eslint-disable-next-line react-hooks/exhaustive-deps
  const recarregar = useCallback(async () => {
    setCarregando(true);
    setErro(null);
    try {
      setDados(await buscar());
    } catch (e) {
      setErro(e);
    } finally {
      setCarregando(false);
    }
  }, dependencias);

  useEffect(() => { recarregar(); }, [recarregar]);
  return { dados, erro, carregando, recarregar };
}
