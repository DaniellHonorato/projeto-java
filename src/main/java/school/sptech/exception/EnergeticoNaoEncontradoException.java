package school.sptech.exception;

/**
 * Exceção lançada quando nenhum energético é encontrado na consulta.
 */
public class EnergeticoNaoEncontradoException extends RuntimeException {

    public EnergeticoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
