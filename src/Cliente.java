//A classe Cliente guarda os dados básicos do dono da conta.

public class Cliente {
    private String nome;
    private String cpf;
    private String telefone;

    // Construtor principal, usado quando o telefone também é informado.
    public Cliente(String nome, String cpf, String telefone) {
        this.nome = nome;
        this.cpf = cpf;
        this.telefone = telefone;
    }

    // Construtor sobrecarregado: quando o telefone não é informado,
    // reaproveita o construtor principal usando "not informado" como padrão.
    public Cliente(String nome, String cpf) {
        this(nome, cpf, "não informado");
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    @Override
    public String toString() {
        return nome + " - CPF: " + cpf;
    }
}
