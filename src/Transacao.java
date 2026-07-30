import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/*
 * Classe mãe das transações.
 * Ela é abstrata porque cada transação executa uma ação diferente.
 */
public abstract class Transacao {
    protected double valor;
    protected TipoTransacao tipo;
    protected LocalDateTime dataHora;
    protected String descricao;

    public Transacao(double valor, TipoTransacao tipo, String descricao) {
        this.valor = valor;
        this.tipo = tipo;
        this.descricao = descricao;
        this.dataHora = LocalDateTime.now();
    }

    // Cada classe filha deve criar sua própria forma de executar.
    // "throws Exception" permite que cada subclasse declare as exceções
    // específicas que pode lançar (ex.: ValorInvalidoException).
    public abstract boolean executar() throws Exception;

    public double getValor() {
        return valor;
    }

    public TipoTransacao getTipo() {
        return tipo;
    }

    @Override
    public String toString() {
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        return dataHora.format(formato)
                + " | " + tipo
                + " | R$ " + String.format("%.2f", valor)
                + " | " + descricao;
    }
}
