package br.com.picoledogordin.gordinapp.cadastro.service;

import br.com.picoledogordin.gordinapp.cadastro.domain.StatusCarrinho;
import br.com.picoledogordin.gordinapp.cadastro.dto.CarrinhoDtos.CarrinhoRequest;
import br.com.picoledogordin.gordinapp.cadastro.repository.CarrinhoRepository;
import br.com.picoledogordin.gordinapp.compartilhado.exception.RegraNegocioException;
import br.com.picoledogordin.gordinapp.operacao.domain.StatusSaida;
import br.com.picoledogordin.gordinapp.operacao.repository.SaidaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static br.com.picoledogordin.gordinapp.Fabrica.carrinho;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class CarrinhoServiceTest {

    private final CarrinhoRepository repository = mock(CarrinhoRepository.class);
    private final SaidaRepository saidas = mock(SaidaRepository.class);
    private final CarrinhoService service = new CarrinhoService(repository, saidas);

    @Test
    @DisplayName("CT24 – não permite dois carrinhos com o mesmo código (ignora maiúsculas)")
    void codigoDuplicado() {
        when(repository.existsByCodigoIgnoreCase("C01")).thenReturn(true);

        assertThatThrownBy(() -> service.criar(new CarrinhoRequest("c01", null, null)))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("C01");
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("CT25 – carrinho na rua não pode ir para manutenção antes da devolução")
    void manutencaoComCarrinhoNaRua() {
        when(repository.findById(1L)).thenReturn(Optional.of(carrinho(1, "C01")));
        when(saidas.existsByCarrinhoIdAndStatus(1L, StatusSaida.ABERTA)).thenReturn(true);

        assertThatThrownBy(() -> service.atualizar(1L, new CarrinhoRequest("C01", StatusCarrinho.MANUTENCAO, null)))
                .hasMessageContaining("na rua");
    }

    @Test
    @DisplayName("CT26 – o slug público tem parte aleatória e não se repete")
    void slugAleatorio() {
        String a = CarrinhoService.gerarSlug("C01");
        String b = CarrinhoService.gerarSlug("C01");

        assertThat(a).matches("c01-[0-9a-f]{8}");
        assertThat(a).isNotEqualTo(b);
    }
}
