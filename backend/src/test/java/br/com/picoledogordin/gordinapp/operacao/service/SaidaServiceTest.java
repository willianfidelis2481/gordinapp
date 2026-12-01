package br.com.picoledogordin.gordinapp.operacao.service;

import br.com.picoledogordin.gordinapp.cadastro.service.CarrinhoService;
import br.com.picoledogordin.gordinapp.cadastro.service.ProdutoService;
import br.com.picoledogordin.gordinapp.cadastro.service.VendedorService;
import br.com.picoledogordin.gordinapp.compartilhado.exception.RegraNegocioException;
import br.com.picoledogordin.gordinapp.financeiro.service.AcertoService;
import br.com.picoledogordin.gordinapp.operacao.domain.StatusSaida;
import br.com.picoledogordin.gordinapp.operacao.dto.SaidaDtos.ItemSaidaRequest;
import br.com.picoledogordin.gordinapp.operacao.dto.SaidaDtos.NovaSaidaRequest;
import br.com.picoledogordin.gordinapp.operacao.repository.SaidaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;

import static br.com.picoledogordin.gordinapp.Fabrica.*;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SaidaServiceTest {

    @Mock SaidaRepository repository;
    @Mock CarrinhoService carrinhoService;
    @Mock VendedorService vendedorService;
    @Mock ProdutoService produtoService;
    @Mock AcertoService acertoService;

    SaidaService service;

    private final NovaSaidaRequest pedido =
            new NovaSaidaRequest(1L, 1L, List.of(new ItemSaidaRequest(1L, 10)));

    @BeforeEach
    void preparar() {
        var relogio = Clock.fixed(Instant.parse("2026-11-30T11:00:00Z"), ZoneId.of("America/Sao_Paulo"));
        service = new SaidaService(repository, carrinhoService, vendedorService, produtoService, acertoService, relogio);
        when(carrinhoService.buscar(1L)).thenReturn(carrinho(1, "C01"));
        when(vendedorService.buscar(1L)).thenReturn(vendedor(1, "João"));
    }

    @Test
    @DisplayName("CT19 – RN01: carrinho com saída aberta não sai de novo e nada é gravado")
    void carrinhoJaNaRua() {
        when(repository.existsByCarrinhoIdAndStatus(1L, StatusSaida.ABERTA)).thenReturn(true);

        assertThatThrownBy(() -> service.registrar(pedido))
                .isInstanceOf(RegraNegocioException.class)
                .hasFieldOrPropertyWithValue("regra", "RN01");
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("CT20 – RN02: vendedor que já está com um carrinho não pega outro")
    void vendedorJaComCarrinho() {
        when(repository.existsByCarrinhoIdAndStatus(1L, StatusSaida.ABERTA)).thenReturn(false);
        when(repository.existsByVendedorIdAndStatus(1L, StatusSaida.ABERTA)).thenReturn(true);

        assertThatThrownBy(() -> service.registrar(pedido))
                .hasFieldOrPropertyWithValue("regra", "RN02");
        verify(repository, never()).saveAndFlush(any());
    }
}
