/*
 * Exceção personalizada lançada ao tentar cadastrar uma conta
 * cuja combinação de agência e número já existe no repositório.
 */
public class ContaDuplicadaException extends Exception {

    public ContaDuplicadaException(String mensagem) {
        super(mensagem);
    }
}
