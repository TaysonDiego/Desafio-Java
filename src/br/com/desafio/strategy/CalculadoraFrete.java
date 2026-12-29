package br.com.desafio.strategy;

import br.com.desafio.model.Pedido;

import java.util.Objects;

/**
 * Contexto do padrão Strategy: permite trocar a estratégia de frete em tempo de execução.
 */
public class CalculadoraFrete {
    private CalculoFreteStrategy estrategia;

    public CalculadoraFrete(CalculoFreteStrategy estrategiaInicial) {
        this.estrategia = Objects.requireNonNull(estrategiaInicial, "A estratégia de frete não pode ser nula.");
    }

    public void setEstrategia(CalculoFreteStrategy estrategia) {
        this.estrategia = Objects.requireNonNull(estrategia, "A estratégia de frete não pode ser nula.");
    }

    public CalculoFreteStrategy getEstrategia() {
        return estrategia;
    }

    public double calcular(Pedido pedido) {
        return estrategia.calcular(pedido);
    }
}
