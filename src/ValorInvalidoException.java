/*
 * Exceção personalizada lançada quando um valor informado
 * (depósito, saque ou transferência) é inválido, ou seja,
 * menor ou igual a zero.
 */
public class ValorInvalidoException extends Exception {

    public ValorInvalidoException(String mensagem) {
        super(mensagem);
    }
}
