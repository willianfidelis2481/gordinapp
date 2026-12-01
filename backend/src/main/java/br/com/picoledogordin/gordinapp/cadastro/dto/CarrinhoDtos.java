package br.com.picoledogordin.gordinapp.cadastro.dto;

import br.com.picoledogordin.gordinapp.cadastro.domain.Carrinho;
import br.com.picoledogordin.gordinapp.cadastro.domain.StatusCarrinho;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class CarrinhoDtos {

    private CarrinhoDtos() {
    }

    public record CarrinhoRequest(
            @NotBlank(message = "informe o código") @Size(max = 20)
            @Pattern(regexp = "^[A-Za-z0-9-]+$", message = "use apenas letras, números e hífen") String codigo,
            StatusCarrinho status,
            @Size(max = 32) @Pattern(regexp = "^[A-Fa-f0-9:]*$", message = "UID NFC inválido") String nfcUid) {
    }

    public record CarrinhoResponse(Long id, String codigo, StatusCarrinho status, String nfcUid, String slugPublico) {

        public static CarrinhoResponse de(Carrinho c) {
            return new CarrinhoResponse(c.getId(), c.getCodigo(), c.getStatus(), c.getNfcUid(), c.getSlugPublico());
        }
    }
}
