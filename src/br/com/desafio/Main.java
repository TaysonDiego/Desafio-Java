package br.com.desafio;

import br.com.desafio.facade.PedidoFacade;
import br.com.desafio.model.ItemPedido;
import br.com.desafio.model.Pedido;
import br.com.desafio.model.ResumoPedido;
import br.com.desafio.singleton.ConfiguracaoLoja;
import br.com.desafio.strategy.CalculadoraFrete;
import br.com.desafio.strategy.FreteExpresso;
import br.com.desafio.strategy.FretePadrao;
import br.com.desafio.strategy.FreteRetiradaLoja;

import java.util.List;

/**
 * Demonstração prática dos padrões Singleton, Strategy, Chain of Responsibility e Facade
 * em Java Puro.
 */
public class Main {
    public static void main(String[] args) {
        // 1. Singleton: instância única de configuração global
        ConfiguracaoLoja configA = ConfiguracaoLoja.getInstancia();
        ConfiguracaoLoja configB = ConfiguracaoLoja.getInstancia();
        configA.setNomeLoja("Tech Patterns Store");
        configA.setAliquotaImposto(0.10);

        System.out.println("=== " + configB.getNomeLoja() + " ===");
        System.out.println("Singleton confirmado (mesma instância)? " + (configA == configB));
        System.out.println("Alíquota configurada: " + (configB.getAliquotaImposto() * 100) + "%");
        System.out.println();

        // 2. Facade orquestrando Chain of Responsibility + Strategy + Singleton + Subsistemas
        PedidoFacade facade = new PedidoFacade();

        Pedido pedidoValido = new Pedido(
                "PED-001",
                "Ana Silva",
                "ana@email.com",
                List.of(
                        new ItemPedido("Teclado Mecânico", 1, 250.00),
                        new ItemPedido("Mouse Gamer", 1, 150.00)
                ),
                12.0,
                true
        );

        System.out.println("--- Cenário 1: Pedido válido com Frete Padrão ---");
        imprimirResumo(facade.finalizarPedido(pedidoValido, new FretePadrao()));

        System.out.println("--- Cenário 2: Mesmo pedido trocando Strategy para Frete Expresso ---");
        imprimirResumo(facade.finalizarPedido(pedidoValido, new FreteExpresso()));

        System.out.println("--- Cenário 3: Troca dinâmica de Strategy em uma mesma CalculadoraFrete ---");
        CalculadoraFrete calculadora = new CalculadoraFrete(new FretePadrao());
        System.out.printf("%s: R$ %.2f%n", calculadora.getEstrategia().getNome(), calculadora.calcular(pedidoValido));
        calculadora.setEstrategia(new FreteExpresso());
        System.out.printf("%s: R$ %.2f%n", calculadora.getEstrategia().getNome(), calculadora.calcular(pedidoValido));
        calculadora.setEstrategia(new FreteRetiradaLoja());
        System.out.printf("%s: R$ %.2f%n%n", calculadora.getEstrategia().getNome(), calculadora.calcular(pedidoValido));

        Pedido pedidoValorBaixo = new Pedido(
                "PED-002",
                "Bruno Souza",
                "bruno@email.com",
                List.of(new ItemPedido("Cabo USB-C", 1, 15.00)),
                5.0,
                true
        );

        System.out.println("--- Cenário 4: Chain of Responsibility barra valor mínimo ---");
        imprimirResumo(facade.finalizarPedido(pedidoValorBaixo, new FretePadrao()));

        Pedido pedidoSemEstoque = new Pedido(
                "PED-003",
                "Carla Lima",
                "carla@email.com",
                List.of(new ItemPedido("Headset", 1, 300.00)),
                8.0,
                true
        );

        System.out.println("--- Cenário 5: Chain of Responsibility barra falta de estoque ---");
        imprimirResumo(facade.finalizarPedido(pedidoSemEstoque, new FreteExpresso()));

        Pedido pedidoPagamentoRecusado = new Pedido(
                "PED-004",
                "Diego Alves",
                "diego@email.com",
                List.of(new ItemPedido("Monitor 27\"", 1, 1200.00)),
                20.0,
                false
        );

        System.out.println("--- Cenário 6: Chain of Responsibility barra pagamento recusado ---");
        imprimirResumo(facade.finalizarPedido(pedidoPagamentoRecusado, new FreteRetiradaLoja()));
    }

    private static void imprimirResumo(ResumoPedido resumo) {
        System.out.printf("Pedido: %s | Aprovado: %s | Mensagem: %s%n",
                resumo.pedidoId(), resumo.aprovado() ? "SIM" : "NÃO", resumo.mensagem());
        if (resumo.aprovado()) {
            System.out.printf("Subtotal: R$ %.2f | Imposto: R$ %.2f | Frete: R$ %.2f | Total: R$ %.2f%n",
                    resumo.subtotal(), resumo.imposto(), resumo.frete(), resumo.total());
        }
        System.out.println();
    }
}
