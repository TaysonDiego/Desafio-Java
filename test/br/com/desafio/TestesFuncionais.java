package br.com.desafio;

import br.com.desafio.chain.ResultadoValidacao;
import br.com.desafio.chain.ValidacaoEstoqueHandler;
import br.com.desafio.chain.ValidacaoPagamentoHandler;
import br.com.desafio.chain.ValidacaoPedidoHandler;
import br.com.desafio.chain.ValidacaoValorMinimoHandler;
import br.com.desafio.facade.PedidoFacade;
import br.com.desafio.model.ItemPedido;
import br.com.desafio.model.Pedido;
import br.com.desafio.model.ResumoPedido;
import br.com.desafio.singleton.ConfiguracaoLoja;
import br.com.desafio.strategy.CalculadoraFrete;
import br.com.desafio.strategy.FreteExpresso;
import br.com.desafio.strategy.FretePadrao;
import br.com.desafio.strategy.FreteRetiradaLoja;
import br.com.desafio.subsistema.EstoqueService;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Bateria de testes funcionais em Java puro (sem dependências externas).
 * Valida modelos, Singleton, Strategy, Chain of Responsibility, EstoqueService e PedidoFacade.
 */
public class TestesFuncionais {
    private static int executados = 0;
    private static int aprovados = 0;
    private static final List<String> falhas = new ArrayList<>();

    public static void main(String[] args) {
        System.out.println("=== Executando Testes Funcionais ===\n");

        executar("Model: ItemPedido subtotal e validações", TestesFuncionais::testarItemPedido);
        executar("Model: Pedido subtotal e lista imutável", TestesFuncionais::testarPedido);
        executar("Singleton: instância única e concorrência", TestesFuncionais::testarSingleton);
        executar("Singleton: validação de alíquota", TestesFuncionais::testarSingletonValidacao);
        executar("Strategy: cálculos de frete e troca dinâmica", TestesFuncionais::testarStrategy);
        executar("Strategy: rejeita estratégia nula", TestesFuncionais::testarStrategyNula);
        executar("Subsistema: EstoqueService limites", TestesFuncionais::testarEstoqueService);
        executar("Chain: valor mínimo, vazio e limite exato", TestesFuncionais::testarChainValorMinimo);
        executar("Chain: estoque, quantidade excedente e desconhecido", TestesFuncionais::testarChainEstoque);
        executar("Chain: pagamento recusado", TestesFuncionais::testarChainPagamento);
        executar("Chain: curto-circuito interrompe próximos elos", TestesFuncionais::testarChainCurtoCircuito);
        executar("Facade: pedido válido com Frete Padrão e Expresso", TestesFuncionais::testarFacadePedidoValido);
        executar("Facade: pedidos recusados e notificações", TestesFuncionais::testarFacadePedidosRecusados);

        System.out.println("\n=== Resultado Final ===");
        System.out.printf("Total: %d | Aprovados: %d | Falhas: %d%n", executados, aprovados, falhas.size());
        if (!falhas.isEmpty()) {
            falhas.forEach(f -> System.out.println("  - " + f));
            System.exit(1);
        }
    }

    private static void executar(String nome, Runnable teste) {
        executados++;
        ConfiguracaoLoja cfg = ConfiguracaoLoja.getInstancia();
        String nomeOrig = cfg.getNomeLoja();
        double aliqOrig = cfg.getAliquotaImposto();
        double minOrig = cfg.getValorMinimoPedido();
        try {
            teste.run();
            aprovados++;
            System.out.println("[OK]   " + nome);
        } catch (Throwable t) {
            falhas.add(nome + " -> " + t.getMessage());
            System.out.println("[FAIL] " + nome + " -> " + t.getMessage());
        } finally {
            cfg.setNomeLoja(nomeOrig);
            cfg.setAliquotaImposto(aliqOrig);
            cfg.setValorMinimoPedido(minOrig);
        }
    }

    private static void testarItemPedido() {
        ItemPedido item = new ItemPedido("Teclado Mecânico", 2, 199.90);
        assertEquals(399.80, item.subtotal(), "Subtotal incorreto");
        assertThrows(IllegalArgumentException.class, () -> new ItemPedido(" ", 1, 10.0), "Deveria rejeitar nome em branco");
        assertThrows(IllegalArgumentException.class, () -> new ItemPedido("Mouse", 0, 10.0), "Deveria rejeitar qtd 0");
        assertThrows(IllegalArgumentException.class, () -> new ItemPedido("Mouse", -1, 10.0), "Deveria rejeitar qtd negativa");
        assertThrows(IllegalArgumentException.class, () -> new ItemPedido("Mouse", 1, -0.01), "Deveria rejeitar preço negativo");
    }

    private static void testarPedido() {
        List<ItemPedido> origem = new ArrayList<>();
        origem.add(new ItemPedido("Teclado Mecânico", 1, 250.0));
        origem.add(new ItemPedido("Cabo USB-C", 3, 20.0));
        Pedido pedido = new Pedido("T-1", "Ana", "ana@email.com", origem, 10.0, true);

        assertEquals(310.0, pedido.calcularSubtotal(), "Subtotal do pedido incorreto");
        assertThrows(UnsupportedOperationException.class, () -> pedido.getItens().add(new ItemPedido("Extra", 1, 1.0)),
                "Lista de itens deveria ser imutável");
    }

    private static void testarSingleton() {
        ConfiguracaoLoja a = ConfiguracaoLoja.getInstancia();
        ConfiguracaoLoja b = ConfiguracaoLoja.getInstancia();
        assertTrue(a == b, "Instâncias do Singleton devem ser idênticas");

        a.setNomeLoja("Loja Teste");
        assertTrue("Loja Teste".equals(b.getNomeLoja()), "Alteração via 'a' deveria refletir em 'b'");

        Set<ConfiguracaoLoja> instancias = Collections.newSetFromMap(new ConcurrentHashMap<>());
        int threads = 16;
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threads);
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        try {
            for (int i = 0; i < threads; i++) {
                pool.submit(() -> {
                    try {
                        start.await();
                        instancias.add(ConfiguracaoLoja.getInstancia());
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } finally {
                        done.countDown();
                    }
                });
            }
            start.countDown();
            try {
                assertTrue(done.await(5, TimeUnit.SECONDS), "Timeout no teste concorrente do Singleton");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new AssertionError("Teste interrompido");
            }
        } finally {
            pool.shutdownNow();
        }
        assertTrue(instancias.size() == 1, "Singleton deveria retornar exatamente 1 instância sob concorrência");
    }

    private static void testarSingletonValidacao() {
        ConfiguracaoLoja cfg = ConfiguracaoLoja.getInstancia();
        cfg.setAliquotaImposto(0.0);
        cfg.setAliquotaImposto(1.0);
        assertThrows(IllegalArgumentException.class, () -> cfg.setAliquotaImposto(-0.01), "Deveria rejeitar alíquota < 0");
        assertThrows(IllegalArgumentException.class, () -> cfg.setAliquotaImposto(1.01), "Deveria rejeitar alíquota > 1");
    }

    private static void testarStrategy() {
        Pedido pedido = pedidoSimples("T-FRETE", List.of(new ItemPedido("Teclado Mecânico", 1, 200.0)), 12.0, true);
        CalculadoraFrete calc = new CalculadoraFrete(new FretePadrao());

        assertEquals(16.0, calc.calcular(pedido), "Frete Padrão para 12km deveria ser 16.0");
        calc.setEstrategia(new FreteExpresso());
        assertEquals(39.4, calc.calcular(pedido), "Frete Expresso para 12km deveria ser 39.4");
        calc.setEstrategia(new FreteRetiradaLoja());
        assertEquals(0.0, calc.calcular(pedido), "Retirada na Loja deveria ser 0.0");
    }

    private static void testarStrategyNula() {
        assertThrows(NullPointerException.class, () -> new CalculadoraFrete(null), "Construtor deve rejeitar null");
        CalculadoraFrete calc = new CalculadoraFrete(new FretePadrao());
        assertThrows(NullPointerException.class, () -> calc.setEstrategia(null), "setEstrategia deve rejeitar null");
    }

    private static void testarEstoqueService() {
        EstoqueService estoque = new EstoqueService();
        assertTrue(estoque.possuiEstoque("Mouse Gamer", 5), "Deveria permitir quantidade exata do saldo (5)");
        assertTrue(!estoque.possuiEstoque("Mouse Gamer", 6), "Deveria recusar quantidade acima do saldo (6)");
        assertTrue(!estoque.possuiEstoque("Headset", 1), "Deveria recusar produto zerado");
        assertTrue(!estoque.possuiEstoque("Produto Inexistente", 1), "Deveria recusar produto desconhecido");
    }

    private static void testarChainValorMinimo() {
        ValidacaoValorMinimoHandler handler = new ValidacaoValorMinimoHandler();
        ConfiguracaoLoja.getInstancia().setValorMinimoPedido(20.0);

        Pedido vazio = pedidoSimples("T-VAZIO", List.of(), 5.0, true);
        assertTrue(!handler.validar(vazio).valido(), "Pedido vazio deve falhar");

        Pedido abaixo = pedidoSimples("T-MIN", List.of(new ItemPedido("Cabo USB-C", 1, 19.99)), 5.0, true);
        assertTrue(!handler.validar(abaixo).valido(), "Pedido abaixo do mínimo deve falhar");

        Pedido exato = pedidoSimples("T-EXATO", List.of(new ItemPedido("Cabo USB-C", 1, 20.00)), 5.0, true);
        assertTrue(handler.validar(exato).valido(), "Pedido exatamente no mínimo deve passar");
    }

    private static void testarChainEstoque() {
        ValidacaoEstoqueHandler handler = new ValidacaoEstoqueHandler(new EstoqueService());

        Pedido ok = pedidoSimples("T-E1", List.of(new ItemPedido("Teclado Mecânico", 2, 200.0)), 5.0, true);
        assertTrue(handler.validar(ok).valido(), "Item em estoque deve passar");

        Pedido zerado = pedidoSimples("T-E2", List.of(new ItemPedido("Headset", 1, 300.0)), 5.0, true);
        assertTrue(!handler.validar(zerado).valido(), "Item zerado deve falhar");

        Pedido excesso = pedidoSimples("T-E3", List.of(new ItemPedido("Mouse Gamer", 6, 150.0)), 5.0, true);
        assertTrue(!handler.validar(excesso).valido(), "Quantidade acima do saldo deve falhar");

        Pedido desconhecido = pedidoSimples("T-E4", List.of(new ItemPedido("Webcam", 1, 180.0)), 5.0, true);
        assertTrue(!handler.validar(desconhecido).valido(), "Item desconhecido deve falhar");
    }

    private static void testarChainPagamento() {
        ValidacaoPagamentoHandler handler = new ValidacaoPagamentoHandler();
        assertTrue(!handler.validar(pedidoSimples("T-P1", List.of(new ItemPedido("Teclado Mecânico", 1, 100.0)), 5.0, false)).valido(),
                "Pagamento recusado deve falhar");
        assertTrue(handler.validar(pedidoSimples("T-P2", List.of(new ItemPedido("Teclado Mecânico", 1, 100.0)), 5.0, true)).valido(),
                "Pagamento aprovado deve passar");
    }

    private static void testarChainCurtoCircuito() {
        AtomicBoolean proximoExecutado = new AtomicBoolean(false);
        ValidacaoPedidoHandler primeiro = new ValidacaoValorMinimoHandler();
        ValidacaoPedidoHandler espiao = new ValidacaoPedidoHandler() {
            @Override
            protected ResultadoValidacao executarValidacao(Pedido pedido) {
                proximoExecutado.set(true);
                return ResultadoValidacao.ok();
            }
        };
        primeiro.encadearCom(espiao);

        Pedido invalido = pedidoSimples("T-CC", List.of(new ItemPedido("Cabo USB-C", 1, 5.0)), 1.0, true);
        ResultadoValidacao r = primeiro.validar(invalido);
        assertTrue(!r.valido(), "Deveria falhar no primeiro elo");
        assertTrue(!proximoExecutado.get(), "Segundo elo NÃO deveria ser executado após falha");
    }

    private static void testarFacadePedidoValido() {
        ConfiguracaoLoja.getInstancia().setAliquotaImposto(0.10);
        PedidoFacade facade = new PedidoFacade();
        Pedido pedido = pedidoSimples(
                "PED-OK",
                List.of(new ItemPedido("Teclado Mecânico", 1, 250.0), new ItemPedido("Mouse Gamer", 1, 150.0)),
                12.0,
                true
        );

        String saidaPadrao = capturarSaida(() -> {
            ResumoPedido r = facade.finalizarPedido(pedido, new FretePadrao());
            assertTrue(r.aprovado(), "Pedido deveria ser aprovado");
            assertEquals(400.0, r.subtotal(), "Subtotal incorreto");
            assertEquals(40.0, r.imposto(), "Imposto incorreto");
            assertEquals(16.0, r.frete(), "Frete padrão incorreto");
            assertEquals(456.0, r.total(), "Total com frete padrão incorreto");
        });
        assertTrue(saidaPadrao.contains("confirmado") && saidaPadrao.contains("Frete Padrão"),
                "Notificação de confirmação com Frete Padrão esperada");

        String saidaExpresso = capturarSaida(() -> {
            ResumoPedido r = facade.finalizarPedido(pedido, new FreteExpresso());
            assertTrue(r.aprovado(), "Pedido com expresso deveria ser aprovado");
            assertEquals(39.4, r.frete(), "Frete expresso incorreto");
            assertEquals(479.4, r.total(), "Total com frete expresso incorreto");
        });
        assertTrue(saidaExpresso.contains("confirmado") && saidaExpresso.contains("Frete Expresso"),
                "Notificação de confirmação com Frete Expresso esperada");
    }

    private static void testarFacadePedidosRecusados() {
        PedidoFacade facade = new PedidoFacade();
        Pedido baixo = pedidoSimples("F-1", List.of(new ItemPedido("Cabo USB-C", 1, 10.0)), 5.0, true);
        Pedido semEstoque = pedidoSimples("F-2", List.of(new ItemPedido("Headset", 1, 300.0)), 5.0, true);
        Pedido semPagamento = pedidoSimples("F-3", List.of(new ItemPedido("Monitor 27\"", 1, 1200.0)), 5.0, false);

        for (Pedido p : List.of(baixo, semEstoque, semPagamento)) {
            String saida = capturarSaida(() -> {
                ResumoPedido r = facade.finalizarPedido(p, new FretePadrao());
                assertTrue(!r.aprovado(), "Pedido " + p.getId() + " deveria ser recusado");
                assertEquals(0.0, r.total(), "Total de pedido recusado deveria ser 0.0");
                assertTrue(r.mensagem() != null && !r.mensagem().isBlank(), "Mensagem de erro obrigatória");
            });
            assertTrue(saida.contains("recusado"), "Notificação de recusa esperada para " + p.getId());
        }
    }

    private static Pedido pedidoSimples(String id, List<ItemPedido> itens, double km, boolean pago) {
        return new Pedido(id, "Cliente Teste", "teste@email.com", itens, km, pago);
    }

    private static String capturarSaida(Runnable acao) {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (PrintStream ps = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
            System.setOut(ps);
            acao.run();
        } finally {
            System.setOut(original);
        }
        return buffer.toString(StandardCharsets.UTF_8);
    }

    private static void assertTrue(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
    }

    private static void assertEquals(double esperado, double obtido, String mensagem) {
        if (Math.abs(esperado - obtido) > 0.0001) {
            throw new AssertionError(String.format("%s (esperado=%.4f, obtido=%.4f)", mensagem, esperado, obtido));
        }
    }

    private static void assertThrows(Class<? extends Throwable> tipo, Runnable acao, String mensagem) {
        try {
            acao.run();
        } catch (Throwable t) {
            if (tipo.isInstance(t)) {
                return;
            }
            throw new AssertionError(mensagem + " (lançou " + t.getClass().getSimpleName() + ")");
        }
        throw new AssertionError(mensagem + " (nenhuma exceção lançada)");
    }
}
