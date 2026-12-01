package br.com.picoledogordin.gordinapp.compartilhado.exception;

/** Lançada quando um registro buscado pelo identificador não existe (HTTP 404). */
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String recurso, Long id) {
        super(recurso + " não encontrado(a): " + id);
    }
}
