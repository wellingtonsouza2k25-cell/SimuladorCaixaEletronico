/*
 * Exceção personalizada lançada quando uma busca por conta
 * (por agência e número) não encontra nenhum resultado.
 */
public class ContaNaoEncontradaException extends Exception {

    public ContaNaoEncontradaException(String mensagem) {
        super(mensagem);
    }
}
