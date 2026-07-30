/*
 * Representa uma operação de depósito.
 */
public class Deposito extends Transacao {
    private Conta conta;

    public Deposito(Conta conta, double valor) {
        super(valor, TipoTransacao.DEPOSITO, "Depósito realizado");
        this.conta = conta;
    }

    @Override
    public boolean executar() throws ValorInvalidoException {
        // Delega a validação e a alteração de saldo para a própria conta.
        // Caso o valor seja inválido, a exceção sobe para quem chamou.
        conta.depositar(valor);
        conta.adicionarTransacao(this);
        return true;
    }
}
