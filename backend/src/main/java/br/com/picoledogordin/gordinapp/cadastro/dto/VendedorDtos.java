package br.com.picoledogordin.gordinapp.cadastro.dto;

import br.com.picoledogordin.gordinapp.cadastro.domain.Vendedor;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class VendedorDtos {

    private VendedorDtos() {
    }

    public record VendedorRequest(
            @NotBlank(message = "informe o nome") @Size(max = 100) String nome,
            @Pattern(regexp = "^[0-9()+\\- ]{0,20}$", message = "telefone inválido") String telefone,
            Boolean ativo) {
    }

    public record VendedorResponse(Long id, String nome, String telefone, boolean ativo) {

        public static VendedorResponse de(Vendedor v) {
            return new VendedorResponse(v.getId(), v.getNome(), v.getTelefone(), v.isAtivo());
        }
    }
}
