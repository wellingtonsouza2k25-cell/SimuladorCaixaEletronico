/*
 * Representa uma transferência entre duas contas.
 */
public class Transferencia extends Transacao {
    private Conta contaOrigem;
    private Conta contaDestino;

    public Transferencia(Conta contaOrigem, Conta contaDestino, double valor) {
        super(valor, TipoTransacao.TRANSFERENCIA, "Transferência entre contas");
        this.contaOrigem = contaOrigem;
        this.contaDestino = contaDestino;
    }

    @Override
    public boolean executar() throws ValorInvalidoException, SaldoInsuficienteException {
        // Impede transferência para a própria conta.
        if (contaOrigem == contaDestino) {
            throw new ValorInvalidoException("Não é possível transferir para a própria conta.");
        }

        // Primeiro tenta retirar o dinheiro da conta de origem (pode lançar exceção).
        contaOrigem.sacar(valor);

        // Depois adiciona o valor na conta de destino.
        contaDestino.depositar(valor);

        // A operação aparece no extrato das duas contas.
        contaOrigem.adicionarTransacao(this);
        contaDestino.adicionarTransacao(this);
        return true;
    }
}
