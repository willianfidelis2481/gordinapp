import { useCallback, useEffect, useRef, useState } from 'react';

/**
 * Busca dados ao abrir a tela e expõe carregando/erro/recarregar.
 * Só a resposta da requisição MAIS RECENTE é aplicada: uma resposta antiga que chegue atrasada
 * é descartada, para não sobrescrever a tela (defeito D06).
 */
export function useCarregar(buscar, dependencias = []) {
  const [dados, setDados] = useState(null);
  const [erro, setErro] = useState(null);
  const [carregando, setCarregando] = useState(true);
  const ultimaRequisicao = useRef(0);

  // eslint-disable-next-line react-hooks/exhaustive-deps
  const recarregar = useCallback(async () => {
    const numero = ++ultimaRequisicao.current;
    setCarregando(true);
    setErro(null);
    try {
      const resultado = await buscar();
      if (numero === ultimaRequisicao.current) setDados(resultado);
    } catch (e) {
      if (numero === ultimaRequisicao.current) setErro(e);
    } finally {
      if (numero === ultimaRequisicao.current) setCarregando(false);
    }
  }, dependencias);

  useEffect(() => {
    recarregar();
    // Ao sair da tela (ou no remonte do modo de desenvolvimento), invalida a requisição em andamento.
    return () => { ultimaRequisicao.current++; };
  }, [recarregar]);

  return { dados, erro, carregando, recarregar };
}
