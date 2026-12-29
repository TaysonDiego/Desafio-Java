package br.com.desafio.strategy;

import br.com.desafio.model.Pedido;

/**
 * Estratégia concreta: entrega expressa com tarifa fixa maior e custo por km.
 */
public class FreteExpresso implements CalculoFreteStrategy {
    @Override
    public String getNome() {
        return "Frete Expresso";
    }

    @Override
    public double calcular(Pedido pedido) {
        return 25.0 + (pedido.getDistanciaKm() * 1.20);
    }
}
