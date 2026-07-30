import java.util.ArrayList;
import java.util.Scanner;

/*
 * Esta classe controla o funcionamento do caixa eletrônico.
 * Ela faz o login, mostra o menu, chama as operações bancárias
 * e trata as exceções que podem ocorrer durante o atendimento.
 */
public class CaixaEletronico {
    private String identificacao;
    private EstadoCaixa estado;
    private Conta contaAtual;
    private int tentativas;
    private RepositorioContasMemoria repositorio;
    private RepositorioContasArquivo persistencia;
    private Scanner scanner;

    public CaixaEletronico(String identificacao,
                           RepositorioContasMemoria repositorio,
                           Scanner scanner) {
        // Construtor sobrecarregado: usa uma persistência padrão em arquivo
        // quando nenhuma instância específica é informada.
        this(identificacao, repositorio, new RepositorioContasArquivo(), scanner);
    }

    public CaixaEletronico(String identificacao,
                           RepositorioContasMemoria repositorio,
                           RepositorioContasArquivo persistencia,
                           Scanner scanner) {
        this.identificacao = identificacao;
        this.repositorio = repositorio;
        this.persistencia = persistencia;
        this.scanner = scanner;
        this.estado = EstadoCaixa.DESLIGADO;
        this.tentativas = 0;
    }

    // Liga o caixa e deixa o sistema pronto para receber o login.
    public void ligar() {
        estado = EstadoCaixa.AGUARDANDO_AUTENTICACAO;
        System.out.println("Caixa " + identificacao + " ligado.");
    }

    // Mantém o programa funcionando até o caixa ser desligado ou bloqueado.
    public void iniciarAtendimento() {
        while (estado != EstadoCaixa.DESLIGADO
                && estado != EstadoCaixa.BLOQUEADO) {

            if (estado == EstadoCaixa.AGUARDANDO_AUTENTICACAO) {
                realizarLogin();
            }

            if (estado == EstadoCaixa.MENU_PRINCIPAL) {
                mostrarMenu();
                int opcao = lerInteiro();
                processarOpcao(opcao);
            }
        }

        if (estado == EstadoCaixa.BLOQUEADO) {
            System.out.println("Caixa bloqueado após 3 tentativas inválidas.");
        }
    }

    // Solicita os dados do usuário e tenta localizar a conta.
    private void realizarLogin() {
        System.out.println("\n========== LOGIN ==========");

        System.out.print("Agência: ");
        String agencia = scanner.nextLine();

        System.out.print("Conta: ");
        String numero = scanner.nextLine();

        System.out.print("Senha: ");
        String senha = scanner.nextLine();

        autenticar(agencia, numero, senha);
    }

    // Verifica se a conta existe e se a senha está correta.
    public boolean autenticar(String agencia, String numero, String senha) {
        Conta contaEncontrada = repositorio.localizar(agencia, numero);

        if (contaEncontrada != null && contaEncontrada.autenticar(senha)) {
            contaAtual = contaEncontrada;
            tentativas = 0;
            estado = EstadoCaixa.MENU_PRINCIPAL;

            System.out.println("\nLogin realizado com sucesso!");
            System.out.println("Olá, " + contaAtual.getTitular().getNome() + ".");
            return true;
        }

        tentativas++;
        System.out.println("Dados inválidos.");

        if (tentativas >= 3) {
            estado = EstadoCaixa.BLOQUEADO;
        }

        return false;
    }

    // Mostra as opções disponíveis para o usuário.
    private void mostrarMenu() {
        System.out.println("\n========== MENU ==========");
        System.out.println("1 - Consultar saldo");
        System.out.println("2 - Depositar");
        System.out.println("3 - Sacar");
        System.out.println("4 - Transferir");
        System.out.println("5 - Consultar extrato");
        System.out.println("6 - Sair da conta");
        System.out.println("0 - Desligar caixa");
        System.out.print("Escolha uma opção: ");
    }

    // Executa a opção escolhida no menu.
    private void processarOpcao(int opcao) {
        switch (opcao) {
            case 1:
                consultarSaldo();
                break;
            case 2:
                realizarDeposito();
                break;
            case 3:
                realizarSaque();
                break;
            case 4:
                realizarTransferencia();
                break;
            case 5:
                consultarExtrato();
                break;
            case 6:
                sairDaConta();
                break;
            case 0:
                desligar();
                break;
            default:
                System.out.println("Opção inválida.");
        }
    }

    private void consultarSaldo() {
        System.out.printf("Saldo atual: R$ %.2f%n", contaAtual.consultarSaldo());
    }

    private void realizarDeposito() {
        System.out.print("Valor do depósito: R$ ");
        double valor = lerDouble();

        Deposito deposito = new Deposito(contaAtual, valor);

        try {
            deposito.executar();
            System.out.println("Depósito realizado com sucesso.");
            registrarTransacaoEmArquivo(deposito);
        } catch (ValorInvalidoException erro) {
            // Situação prevista: entrada de dados inválida.
            System.out.println("Depósito não realizado: " + erro.getMessage());
        }
    }

    private void realizarSaque() {
        System.out.print("Valor do saque: R$ ");
        double valor = lerDouble();

        Saque saque = new Saque(contaAtual, valor);

        try {
            saque.executar();
            System.out.println("Saque realizado com sucesso.");
            registrarTransacaoEmArquivo(saque);
        } catch (ValorInvalidoException | SaldoInsuficienteException erro) {
            // Cobre tanto valor inválido quanto operação com valor além do saldo.
            System.out.println("Saque não realizado: " + erro.getMessage());
        }
    }

    private void realizarTransferencia() {
        System.out.print("Agência da conta de destino: ");
        String agencia = scanner.nextLine();

        System.out.print("Número da conta de destino: ");
        String numero = scanner.nextLine();

        try {
            // buscarOuFalhar lança uma exceção personalizada quando a
            // conta de destino não existe (busca de informação inexistente).
            Conta contaDestino = repositorio.buscarOuFalhar(agencia, numero);

            System.out.print("Valor da transferência: R$ ");
            double valor = lerDouble();

            Transferencia transferencia = new Transferencia(contaAtual, contaDestino, valor);

            transferencia.executar();
            System.out.println("Transferência realizada com sucesso.");
            registrarTransacaoEmArquivo(transferencia);
        } catch (ContaNaoEncontradaException erro) {
            System.out.println(erro.getMessage());
        } catch (ValorInvalidoException | SaldoInsuficienteException erro) {
            System.out.println("Transferência não realizada: " + erro.getMessage());
        } catch (Exception erro) {
            System.out.println("Transferência não realizada: " + erro.getMessage());
        }
    }

    // Grava a transação no arquivo de log; se algo der errado na escrita,
    // o atendimento continua, mas o usuário é avisado do problema.
    private void registrarTransacaoEmArquivo(Transacao transacao) {
        try {
            persistencia.registrarTransacao(contaAtual, transacao);
        } catch (ArquivoContasException erro) {
            System.out.println("Aviso: não foi possível registrar a transação em arquivo.");
        }
    }

    private void consultarExtrato() {
        ArrayList<Transacao> historico = contaAtual.consultarExtrato();

        System.out.println("\n========== EXTRATO ==========");
        System.out.println(contaAtual);

        if (historico.isEmpty()) {
            System.out.println("Nenhuma transação realizada.");
        } else {
            for (Transacao transacao : historico) {
                System.out.println(transacao);
            }
        }

        consultarSaldo();
    }

    // Encerra a sessão atual e volta para a tela de login.
    private void sairDaConta() {
        contaAtual = null;
        estado = EstadoCaixa.AGUARDANDO_AUTENTICACAO;
        System.out.println("Sessão encerrada.");
    }

    public void desligar() {
        // Antes de desligar, salva o estado atual de todas as contas no arquivo,
        // garantindo que saldos e cadastros não sejam perdidos.
        try {
            persistencia.salvarContas(repositorio.listar());
        } catch (ArquivoContasException erro) {
            System.out.println("Aviso: não foi possível salvar as contas em arquivo: " + erro.getMessage());
        }

        contaAtual = null;
        estado = EstadoCaixa.DESLIGADO;
        System.out.println("Caixa desligado.");
    }

    // Lê uma opção inteira. Caso o usuário digite letras, retorna -1.
    private int lerInteiro() {
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException erro) {
            return -1;
        }
    }

    // Lê valores com ponto ou vírgula.
    private double lerDouble() {
        try {
            String entrada = scanner.nextLine().replace(",", ".");
            return Double.parseDouble(entrada);
        } catch (NumberFormatException erro) {
            return -1;
        }
    }

    public EstadoCaixa getEstado() {
        return estado;
    }
}
