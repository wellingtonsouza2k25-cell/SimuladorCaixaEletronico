/*
 * Representa uma operação de saque.
 */
public class Saque extends Transacao {
    private Conta conta;

    public Saque(Conta conta, double valor) {
        super(valor, TipoTransacao.SAQUE, "Saque realizado");
        this.conta = conta;
    }

    @Override
    public boolean executar() throws ValorInvalidoException, SaldoInsuficienteException {
        // O saque só acontece se o valor for válido e houver saldo suficiente;
        // caso contrário, a própria conta lança a exceção correspondente.
        conta.sacar(valor);
        conta.adicionarTransacao(this);
        return true;
    }
}
