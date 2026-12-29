package br.com.desafio.strategy;

import br.com.desafio.model.Pedido;

/**
 * Estratégia concreta: retirada gratuita na loja.
 */
public class FreteRetiradaLoja implements CalculoFreteStrategy {
    @Override
    public String getNome() {
        return "Retirada na Loja";
    }

    @Override
    public double calcular(Pedido pedido) {
        return 0.0;
    }
}
