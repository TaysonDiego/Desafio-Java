package br.com.desafio.model;

/**
 * Resumo imutável retornado após a tentativa de finalização de um pedido.
 */
public record ResumoPedido(
        String pedidoId,
        boolean aprovado,
        String mensagem,
        double subtotal,
        double imposto,
        double frete,
        double total
) {
}
