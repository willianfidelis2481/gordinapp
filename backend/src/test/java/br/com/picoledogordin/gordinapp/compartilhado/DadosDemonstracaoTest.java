package br.com.picoledogordin.gordinapp.compartilhado;

import br.com.picoledogordin.gordinapp.cadastro.repository.CarrinhoRepository;
import br.com.picoledogordin.gordinapp.cadastro.repository.ProdutoRepository;
import br.com.picoledogordin.gordinapp.cadastro.repository.VendedorRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class DadosDemonstracaoTest {

    private final ProdutoRepository produtos = mock(ProdutoRepository.class);
    private final VendedorRepository vendedores = mock(VendedorRepository.class);
    private final CarrinhoRepository carrinhos = mock(CarrinhoRepository.class);

    @Test
    @DisplayName("CT62 – dados de demonstração só entram se ativados E com o banco vazio")
    void soComBancoVazioEAtivado() {
        new DadosDemonstracao(false, produtos, vendedores, carrinhos).run(null);
        verify(produtos, never()).save(any());

        when(produtos.count()).thenReturn(4L);
        new DadosDemonstracao(true, produtos, vendedores, carrinhos).run(null);
        verify(produtos, never()).save(any());

        when(produtos.count()).thenReturn(0L);
        new DadosDemonstracao(true, produtos, vendedores, carrinhos).run(null);
        verify(produtos, times(5)).save(any());
        verify(vendedores, times(3)).save(any());
        verify(carrinhos, times(3)).save(any());
    }
}
