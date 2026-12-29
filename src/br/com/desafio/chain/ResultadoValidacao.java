package br.com.desafio.chain;

/**
 * Resultado de uma etapa de validação.
 */
public record ResultadoValidacao(boolean valido, String mensagem) {
    public static ResultadoValidacao ok() {
        return new ResultadoValidacao(true, "Pedido validado com sucesso.");
    }

    public static ResultadoValidacao erro(String mensagem) {
        return new ResultadoValidacao(false, mensagem);
    }
}
