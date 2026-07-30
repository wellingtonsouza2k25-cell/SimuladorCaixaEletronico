/*
 * Exceção personalizada que encapsula os erros ocorridos durante
 * a leitura ou escrita dos arquivos usados para persistência
 * (contas.csv e transacoes.csv). Ela "embrulha" a exceção original
 * de E/S (IOException) para que o restante do sistema não precise
 * conhecer detalhes de baixo nível de arquivos.
 */
public class ArquivoContasException extends Exception {

    public ArquivoContasException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
