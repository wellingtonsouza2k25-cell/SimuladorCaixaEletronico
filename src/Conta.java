import java.util.ArrayList;

/*
 * A classe Conta representa uma conta bancária.
 * Ela possui agência, número, senha, saldo, titular e histórico.
 */
public class Conta {
    private String agencia;
    private String numero;
    private String senha;
    private double saldo;
    private Cliente titular;
    private ArrayList<Transacao> historico;

    // Construtor principal: toda conta nova começa com saldo zero.
    public Conta(String agencia, String numero, String senha, Cliente titular) {
        this.agencia = agencia;
        this.numero = numero;
        this.senha = senha;
        this.titular = titular;
        this.saldo = 0;
        this.historico = new ArrayList<>();
    }

    // Construtor sobrecarregado: permite abrir a conta já com um
    // saldo inicial (por exemplo, ao carregar as contas do arquivo).
    public Conta(String agencia, String numero, String senha, Cliente titular, double saldoInicial) {
        this(agencia, numero, senha, titular);
        this.saldo = saldoInicial;
    }

    // Verifica se a senha digitada é igual à senha da conta.
    public boolean autenticar(String senhaDigitada) {
        return senha.equals(senhaDigitada);
    }

    public double consultarSaldo() {
        return saldo;
    }

    // Soma um valor ao saldo. Lança exceção personalizada se o valor for inválido.
    public void depositar(double valor) throws ValorInvalidoException {
        if (valor <= 0) {
            throw new ValorInvalidoException("O valor do depósito deve ser maior que zero.");
        }

        saldo = saldo + valor;
    }

    // Retira um valor do saldo. Lança exceções personalizadas quando o
    // valor é inválido ou quando não há saldo suficiente.
    public void sacar(double valor) throws ValorInvalidoException, SaldoInsuficienteException {
        if (valor <= 0) {
            throw new ValorInvalidoException("O valor do saque deve ser maior que zero.");
        }

        if (valor > saldo) {
            throw new SaldoInsuficienteException("Saldo insuficiente para realizar o saque.");
        }

        saldo = saldo - valor;
    }

    // Sobrecarga: permite depositar/sacar informando o valor em texto,
    // aceitando tanto ponto quanto vírgula como separador decimal.
    public void depositar(String valorTexto) throws ValorInvalidoException {
        depositar(converterTexto(valorTexto));
    }

    public void sacar(String valorTexto) throws ValorInvalidoException, SaldoInsuficienteException {
        sacar(converterTexto(valorTexto));
    }

    private double converterTexto(String valorTexto) throws ValorInvalidoException {
        try {
            return Double.parseDouble(valorTexto.replace(",", "."));
        } catch (NumberFormatException erro) {
            throw new ValorInvalidoException("Valor informado não é um número válido.");
        }
    }

    // Adiciona uma transação ao histórico da conta.
    public void adicionarTransacao(Transacao transacao) {
        historico.add(transacao);
    }

    public ArrayList<Transacao> consultarExtrato() {
        return historico;
    }

    public String getAgencia() {
        return agencia;
    }

    public String getNumero() {
        return numero;
    }

    public Cliente getTitular() {
        return titular;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    @Override
    public String toString() {
        return "Agência: " + agencia
                + " | Conta: " + numero
                + " | Titular: " + titular.getNome();
    }
}
