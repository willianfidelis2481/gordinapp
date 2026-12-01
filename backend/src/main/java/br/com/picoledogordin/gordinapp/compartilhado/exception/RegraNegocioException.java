package br.com.picoledogordin.gordinapp.compartilhado.exception;

/**
 * Lançada quando uma regra de negócio (RN01 a RN08) impede a operação.
 * É convertida em resposta HTTP 422 pelo {@link TratadorDeErros}.
 */
public class RegraNegocioException extends RuntimeException {

    private final String regra;

    public RegraNegocioException(String regra, String mensagem) {
        super(mensagem);
        this.regra = regra;
    }

    public String getRegra() {
        return regra;
    }
}
