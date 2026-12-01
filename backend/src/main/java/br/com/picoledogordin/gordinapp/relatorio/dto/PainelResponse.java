package br.com.picoledogordin.gordinapp.relatorio.dto;

import br.com.picoledogordin.gordinapp.cadastro.domain.StatusCarrinho;
import br.com.picoledogordin.gordinapp.financeiro.dto.AcertoDtos.AcertoResponse;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record PainelResponse(LocalDate data, int carrinhosNaRua, int totalCarrinhos, BigDecimal vendidoHoje,
                             int picolesVendidosHoje, List<CarrinhoNoPainel> carrinhos,
                             List<AcertoResponse> acertosPendentes) {

    public record CarrinhoNoPainel(Long id, String codigo, StatusCarrinho status, boolean naRua,
                                   Long saidaId, String vendedorNome) {
    }
}
