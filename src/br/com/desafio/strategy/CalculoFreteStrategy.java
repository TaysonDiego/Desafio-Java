package br.com.desafio.strategy;

import br.com.desafio.model.Pedido;

/**
 * Padrão Strategy: define o contrato para diferentes algoritmos de cálculo de frete.
 */
public interface CalculoFreteStrategy {
    String getNome();

    double calcular(Pedido pedido);
}
