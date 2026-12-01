package br.com.picoledogordin.gordinapp.compartilhado.exception;

/** Lançada quando o login falha. A mensagem é sempre genérica (HTTP 401). */
public class CredenciaisInvalidasException extends RuntimeException {

    public CredenciaisInvalidasException() {
        super("E-mail ou senha inválidos.");
    }
}
