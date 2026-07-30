import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

/*
 * Classe responsável por persistir os dados do caixa eletrônico em arquivos
 * de texto, atendendo ao requisito de leitura/escrita de arquivos.
 * Todos os erros de entrada/saída (IOException) são capturados aqui e
 * relançados como ArquivoContasException, a exceção personalizada do
 * sistema para problemas de persistência.
 */
public class RepositorioContasArquivo {

    private static final String SEPARADOR = ";";
    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private String caminhoContas;
    private String caminhoTransacoes;

    public RepositorioContasArquivo() {
        this("contas.csv", "transacoes.csv");
    }

    // Construtor sobrecarregado: permite informar caminhos de arquivo
    // diferentes dos valores padrão (útil, por exemplo, em testes).
    public RepositorioContasArquivo(String caminhoContas, String caminhoTransacoes) {
        this.caminhoContas = caminhoContas;
        this.caminhoTransacoes = caminhoTransacoes;
    }

    // Lê o arquivo de contas e devolve a lista já reconstruída em objetos.
    // Se o arquivo ainda não existir (primeira execução do sistema),
    // devolve uma lista vazia em vez de gerar erro.
    public ArrayList<Conta> carregarContas() throws ArquivoContasException {
        ArrayList<Conta> contas = new ArrayList<>();
        File arquivo = new File(caminhoContas);

        if (!arquivo.exists()) {
            return contas;
        }

        try (BufferedReader leitor = new BufferedReader(new FileReader(arquivo))) {
            String linha;

            while ((linha = leitor.readLine()) != null) {
                if (linha.isBlank()) {
                    continue;
                }

                try {
                    String[] campos = linha.split(SEPARADOR);

                    String agencia = campos[0];
                    String numero = campos[1];
                    String senha = campos[2];
                    double saldo = Double.parseDouble(campos[3]);
                    String nome = campos[4];
                    String cpf = campos[5];
                    String telefone = campos.length > 6 ? campos[6] : "não informado";

                    Cliente titular = new Cliente(nome, cpf, telefone);
                    Conta conta = new Conta(agencia, numero, senha, titular, saldo);

                    contas.add(conta);
                } catch (NumberFormatException | ArrayIndexOutOfBoundsException erroLinha) {
                    // Uma linha corrompida não deve derrubar o carregamento das demais;
                    // apenas avisamos e seguimos para a próxima linha do arquivo.
                    System.out.println("Aviso: linha inválida ignorada em " + caminhoContas + ": " + linha);
                }
            }
        } catch (IOException erro) {
            throw new ArquivoContasException(
                    "Não foi possível ler o arquivo de contas (" + caminhoContas + ").", erro);
        }

        return contas;
    }

    // Grava (sobrescreve) o arquivo de contas com os dados atuais.
    // É chamado, por exemplo, ao desligar o caixa eletrônico.
    public void salvarContas(ArrayList<Conta> contas) throws ArquivoContasException {
        try (BufferedWriter escritor = new BufferedWriter(new FileWriter(caminhoContas))) {
            for (Conta conta : contas) {
                Cliente titular = conta.getTitular();

                String linha = conta.getAgencia() + SEPARADOR
                        + conta.getNumero() + SEPARADOR
                        + conta.getSenha() + SEPARADOR
                        + conta.consultarSaldo() + SEPARADOR
                        + titular.getNome() + SEPARADOR
                        + titular.getCpf() + SEPARADOR
                        + titular.getTelefone();

                escritor.write(linha);
                escritor.newLine();
            }
        } catch (IOException erro) {
            throw new ArquivoContasException(
                    "Não foi possível salvar o arquivo de contas (" + caminhoContas + ").", erro);
        }
    }

    // Acrescenta uma linha ao arquivo de transações (log geral do caixa),
    // sem apagar o que já foi gravado anteriormente.
    public void registrarTransacao(Conta conta, Transacao transacao) throws ArquivoContasException {
        try (BufferedWriter escritor = new BufferedWriter(new FileWriter(caminhoTransacoes, true))) {
            String linha = LocalDateTime.now().format(FORMATO_DATA) + SEPARADOR
                    + conta.getAgencia() + SEPARADOR
                    + conta.getNumero() + SEPARADOR
                    + transacao.getTipo() + SEPARADOR
                    + String.format("%.2f", transacao.getValor());

            escritor.write(linha);
            escritor.newLine();
        } catch (IOException erro) {
            throw new ArquivoContasException(
                    "Não foi possível registrar a transação no arquivo (" + caminhoTransacoes + ").", erro);
        }
    }
}
