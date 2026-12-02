package school.sptech.exception;

/**
 * Exceção lançada quando os dados de um energético são inválidos.
 */
public class EnergeticoInvalidoException extends RuntimeException {

    public EnergeticoInvalidoException(String mensagem) {
        super(mensagem);
    }
}
