/*
 * Exceção personalizada lançada quando uma conta não possui
 * saldo suficiente para realizar um saque ou uma transferência.
 */
public class SaldoInsuficienteException extends Exception {

    public SaldoInsuficienteException(String mensagem) {
        super(mensagem);
    }
}
