package br.com.picoledogordin.gordinapp.operacao.dto;

import br.com.picoledogordin.gordinapp.operacao.domain.ItemSaida;
import br.com.picoledogordin.gordinapp.operacao.domain.Saida;
import br.com.picoledogordin.gordinapp.operacao.domain.StatusSaida;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public final class SaidaDtos {

    private SaidaDtos() {
    }

    public record ItemSaidaRequest(
            @NotNull(message = "informe o produto") Long produtoId,
            @NotNull @Positive(message = "a quantidade deve ser maior que zero")
            @Max(value = 1000, message = "quantidade acima do limite") Integer quantidade) {
    }

    public record NovaSaidaRequest(
            @NotNull(message = "informe o carrinho") Long carrinhoId,
            @NotNull(message = "informe o vendedor") Long vendedorId,
            @NotEmpty(message = "informe ao menos um sabor") @Size(max = 50) List<@Valid ItemSaidaRequest> itens) {
    }

    public record ItemDevolucaoRequest(
            @NotNull(message = "informe o produto") Long produtoId,
            @NotNull @PositiveOrZero(message = "não pode ser negativo") Integer devolvida,
            @NotNull @PositiveOrZero(message = "não pode ser negativo") Integer avaria) {
    }

    public record DevolucaoRequest(
            @NotEmpty(message = "informe a devolução dos sabores") @Size(max = 50)
            List<@Valid ItemDevolucaoRequest> itens) {
    }

    public record ItemSaidaResponse(Long produtoId, String sabor, int qtdSaida, int qtdDevolvida,
                                    int qtdAvaria, int qtdVendida, BigDecimal precoUnitario) {

        static ItemSaidaResponse de(ItemSaida i) {
            return new ItemSaidaResponse(i.getProduto().getId(), i.getProduto().getSabor(), i.getQtdSaida(),
                    i.getQtdDevolvida(), i.getQtdAvaria(), i.qtdVendida(), i.getPrecoUnitario());
        }
    }

    public record SaidaResponse(Long id, Long carrinhoId, String carrinhoCodigo, Long vendedorId,
                                String vendedorNome, LocalDateTime dataHoraSaida,
                                LocalDateTime dataHoraDevolucao, StatusSaida status, int totalSaida,
                                List<ItemSaidaResponse> itens) {

        public static SaidaResponse de(Saida s) {
            return new SaidaResponse(s.getId(), s.getCarrinho().getId(), s.getCarrinho().getCodigo(),
                    s.getVendedor().getId(), s.getVendedor().getNome(), s.getDataHoraSaida(),
                    s.getDataHoraDevolucao(), s.getStatus(), s.totalSaida(),
                    s.getItens().stream().map(ItemSaidaResponse::de).toList());
        }
    }
}
