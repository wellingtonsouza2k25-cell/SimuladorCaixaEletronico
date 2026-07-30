import java.util.ArrayList;
import java.util.Scanner;

/*
 * Classe principal do programa.
 * Aqui são criados os clientes, as contas e o caixa eletrônico,
 * além de carregar/gravar os dados no arquivo de persistência.
 */
public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        RepositorioContasMemoria repositorio = new RepositorioContasMemoria();
        RepositorioContasArquivo persistencia = new RepositorioContasArquivo();

        try {
            // Tenta carregar as contas já salvas em contas.csv.
            ArrayList<Conta> contasSalvas = persistencia.carregarContas();

            if (contasSalvas.isEmpty()) {
                // Primeira execução: não existe arquivo (ou está vazio),
                // então criamos duas contas de exemplo para teste.
                Cliente cliente1 = new Cliente("Felipe Laranjudo", "111.111.111-11", "(83) 90000-0001");
                Cliente cliente2 = new Cliente("Bruno Lima", "222.222.222-22");

                Conta conta1 = new Conta("0001", "12345-6", "1234", cliente1);
                Conta conta2 = new Conta("0001", "98765-4", "4321", cliente2);

                conta1.depositar(1500);
                conta2.depositar(800);

                repositorio.adicionar(conta1);
                repositorio.adicionar(conta2);

                // Já grava o arquivo para a próxima execução do sistema.
                persistencia.salvarContas(repositorio.listar());
            } else {
                for (Conta conta : contasSalvas) {
                    repositorio.adicionar(conta);
                }
            }
        } catch (ArquivoContasException erro) {
            // Erro durante leitura/escrita de arquivo: o sistema informa e
            // continua funcionando apenas com dados em memória nesta execução.
            System.out.println("Aviso: " + erro.getMessage());
        } catch (ContaDuplicadaException | ValorInvalidoException erro) {
            System.out.println("Erro ao preparar as contas iniciais: " + erro.getMessage());
        }

        // Criação e inicialização do caixa eletrônico.
        CaixaEletronico caixa = new CaixaEletronico("ATM-001", repositorio, persistencia, scanner);

        System.out.println("Contas para teste:");
        System.out.println("Agência 0001 | Conta 12345-6 | Senha 1234");
        System.out.println("Agência 0001 | Conta 98765-4 | Senha 4321");

        caixa.ligar();
        caixa.iniciarAtendimento();

        scanner.close();
    }
}
