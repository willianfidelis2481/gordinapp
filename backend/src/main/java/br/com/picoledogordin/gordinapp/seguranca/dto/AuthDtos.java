package br.com.picoledogordin.gordinapp.seguranca.dto;

import br.com.picoledogordin.gordinapp.seguranca.domain.Perfil;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public final class AuthDtos {

    private AuthDtos() {
    }

    public record LoginRequest(
            @NotBlank(message = "informe o e-mail") @Email(message = "e-mail inválido") @Size(max = 120) String email,
            @NotBlank(message = "informe a senha") @Size(max = 72) String senha) {

        /** Evita que a senha apareça em logs se o objeto for impresso. */
        @Override
        public String toString() {
            return "LoginRequest[email=" + email + ", senha=***]";
        }
    }

    public record LoginResponse(String token, Instant expiraEm, String nome, Perfil perfil) {
    }
}
