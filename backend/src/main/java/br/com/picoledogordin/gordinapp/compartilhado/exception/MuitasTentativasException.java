package br.com.picoledogordin.gordinapp.compartilhado.exception;

/** Login bloqueado temporariamente por excesso de senhas erradas (HTTP 429). */
public class MuitasTentativasException extends RuntimeException {

    public MuitasTentativasException() {
        super("Muitas tentativas de login. Aguarde alguns minutos e tente novamente.");
    }
}
