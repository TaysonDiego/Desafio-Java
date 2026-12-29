package br.com.desafio.model;

/**
 * Representa um item dentro de um pedido.
 */
public record ItemPedido(String nome, int quantidade, double precoUnitario) {
    public ItemPedido {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome do item é obrigatório.");
        }
        if (quantidade <= 0) {
            throw new IllegalArgumentException("Quantidade deve ser maior que zero.");
        }
        if (precoUnitario < 0) {
            throw new IllegalArgumentException("Preço unitário não pode ser negativo.");
        }
    }

    public double subtotal() {
        return quantidade * precoUnitario;
    }
}
