package br.com.desafio.strategy;

import br.com.desafio.model.Pedido;

/**
 * Estratégia concreta: frete padrão baseado na distância.
 */
public class FretePadrao implements CalculoFreteStrategy {
    @Override
    public String getNome() {
        return "Frete Padrão";
    }

    @Override
    public double calcular(Pedido pedido) {
        return 10.0 + (pedido.getDistanciaKm() * 0.50);
    }
}
