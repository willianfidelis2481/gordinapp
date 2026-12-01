package br.com.picoledogordin.gordinapp.financeiro.dto;

import br.com.picoledogordin.gordinapp.financeiro.domain.Acerto;
import br.com.picoledogordin.gordinapp.financeiro.domain.FormaPagamento;
import br.com.picoledogordin.gordinapp.financeiro.domain.StatusAcerto;
import br.com.picoledogordin.gordinapp.operacao.domain.ItemSaida;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public final class AcertoDtos {

    private AcertoDtos() {
    }

    public record PagamentoRequest(
            @NotNull(message = "informe o valor") @Positive(message = "o valor deve ser maior que zero")
            @Digits(integer = 8, fraction = 2) BigDecimal valor,
            @NotNull(message = "informe a forma de pagamento") FormaPagamento formaPagamento) {
    }

    public record LinhaAcerto(String sabor, int qtdVendida, BigDecimal valor) {

        static LinhaAcerto de(ItemSaida i) {
            return new LinhaAcerto(i.getProduto().getSabor(), i.qtdVendida(), i.valorBruto());
        }
    }

    public record AcertoResponse(Long id, Long saidaId, String vendedorNome, String carrinhoCodigo,
                                 LocalDateTime dataHoraSaida, int totalVendido, List<LinhaAcerto> linhas,
                                 BigDecimal valorBruto, BigDecimal valorComissao, BigDecimal valorLiquido,
                                 BigDecimal valorPago, BigDecimal saldo, StatusAcerto status,
                                 FormaPagamento formaPagamento) {

        public static AcertoResponse de(Acerto a) {
            var s = a.getSaida();
            return new AcertoResponse(a.getId(), s.getId(), s.getVendedor().getNome(), s.getCarrinho().getCodigo(),
                    s.getDataHoraSaida(), s.totalVendido(), s.getItens().stream().map(LinhaAcerto::de).toList(),
                    a.getValorBruto(), a.getValorComissao(), a.getValorLiquido(), a.getValorPago(), a.saldo(),
                    a.getStatus(), a.getFormaPagamento());
        }
    }
}
