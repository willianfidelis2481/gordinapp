package br.com.picoledogordin.gordinapp.compartilhado.exception;

import java.util.List;

/** Formato padrão de erro devolvido pela API. */
public record ErroResponse(String mensagem, String regra, List<CampoInvalido> campos) {

    public record CampoInvalido(String campo, String mensagem) {
    }

    public static ErroResponse de(String mensagem) {
        return new ErroResponse(mensagem, null, List.of());
    }
}
