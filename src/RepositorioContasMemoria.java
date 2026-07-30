import java.util.ArrayList;

/*
 * Esta classe funciona como um banco de dados simples em memória.
 * As contas ficam guardadas em uma lista enquanto o programa está aberto.
 */
public class RepositorioContasMemoria {
    private ArrayList<Conta> contas;

    public RepositorioContasMemoria() {
        contas = new ArrayList<>();
    }

    // Adiciona uma conta à lista, impedindo cadastro duplicado
    // (mesma agência e mesmo número já cadastrados).
    public void adicionar(Conta conta) throws ContaDuplicadaException {
        if (localizar(conta.getAgencia(), conta.getNumero()) != null) {
            throw new ContaDuplicadaException(
                    "Já existe uma conta cadastrada com a agência " + conta.getAgencia()
                            + " e número " + conta.getNumero() + ".");
        }

        contas.add(conta);
    }

    // Procura uma conta usando agência e número.
    public Conta localizar(String agencia, String numero) {
        for (Conta conta : contas) {
            if (conta.getAgencia().equals(agencia)
                    && conta.getNumero().equals(numero)) {
                return conta;
            }
        }

        return null;
    }

    // Igual ao localizar(), mas lança uma exceção personalizada quando
    // a conta não é encontrada. Útil em operações onde a ausência da
    // conta deve ser tratada como um erro (ex.: transferências).
    public Conta buscarOuFalhar(String agencia, String numero) throws ContaNaoEncontradaException {
        Conta conta = localizar(agencia, numero);

        if (conta == null) {
            throw new ContaNaoEncontradaException(
                    "Nenhuma conta encontrada com agência " + agencia + " e número " + numero + ".");
        }

        return conta;
    }

    public ArrayList<Conta> listar() {
        return contas;
    }
}
