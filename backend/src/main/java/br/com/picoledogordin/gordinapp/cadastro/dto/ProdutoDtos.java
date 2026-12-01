package br.com.picoledogordin.gordinapp.cadastro.dto;

import br.com.picoledogordin.gordinapp.cadastro.domain.Produto;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public final class ProdutoDtos {

    private ProdutoDtos() {
    }

    public record ProdutoRequest(
            @NotBlank(message = "informe o sabor") @Size(max = 60) String sabor,
            @Size(max = 40) String categoria,
            @NotNull(message = "informe o preço") @Positive(message = "o preço deve ser maior que zero")
            @Digits(integer = 8, fraction = 2) BigDecimal preco,
            @NotNull(message = "informe a comissão") @PositiveOrZero(message = "a comissão não pode ser negativa")
            @Digits(integer = 8, fraction = 2) BigDecimal comissaoUnitaria,
            Boolean ativo) {
    }

    public record ProdutoResponse(Long id, String sabor, String categoria, BigDecimal preco,
                                  BigDecimal comissaoUnitaria, boolean ativo) {

        public static ProdutoResponse de(Produto p) {
            return new ProdutoResponse(p.getId(), p.getSabor(), p.getCategoria(), p.getPreco(),
                    p.getComissaoUnitaria(), p.isAtivo());
        }
    }
}
