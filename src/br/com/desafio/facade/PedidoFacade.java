package br.com.desafio.facade;

import br.com.desafio.chain.ResultadoValidacao;
import br.com.desafio.chain.ValidacaoEstoqueHandler;
import br.com.desafio.chain.ValidacaoPagamentoHandler;
import br.com.desafio.chain.ValidacaoPedidoHandler;
import br.com.desafio.chain.ValidacaoValorMinimoHandler;
import br.com.desafio.model.Pedido;
import br.com.desafio.model.ResumoPedido;
import br.com.desafio.singleton.ConfiguracaoLoja;
import br.com.desafio.strategy.CalculadoraFrete;
import br.com.desafio.strategy.CalculoFreteStrategy;
import br.com.desafio.subsistema.EstoqueService;
import br.com.desafio.subsistema.NotificacaoService;

/**
 * Padrão Facade: fornece uma interface simples para finalizar pedidos,
 * orquestrando Singleton, Chain of Responsibility, Strategy e subsistemas internos.
 */
public class PedidoFacade {
    private final ConfiguracaoLoja configuracao;
    private final ValidacaoPedidoHandler cadeiaValidacao;
    private final NotificacaoService notificacaoService;

    public PedidoFacade() {
        this.configuracao = ConfiguracaoLoja.getInstancia();
        this.notificacaoService = new NotificacaoService();

        EstoqueService estoqueService = new EstoqueService();

        // Montagem da cadeia de validações (Chain of Responsibility)
        ValidacaoPedidoHandler valorMinimo = new ValidacaoValorMinimoHandler();
        ValidacaoPedidoHandler estoque = new ValidacaoEstoqueHandler(estoqueService);
        ValidacaoPedidoHandler pagamento = new ValidacaoPagamentoHandler();

        valorMinimo.encadearCom(estoque).encadearCom(pagamento);
        this.cadeiaValidacao = valorMinimo;
    }

    public ResumoPedido finalizarPedido(Pedido pedido, CalculoFreteStrategy estrategiaFrete) {
        ResultadoValidacao validacao = cadeiaValidacao.validar(pedido);
        if (!validacao.valido()) {
            notificacaoService.enviarFalha(pedido, validacao.mensagem());
            return new ResumoPedido(pedido.getId(), false, validacao.mensagem(), 0.0, 0.0, 0.0, 0.0);
        }

        double subtotal = pedido.calcularSubtotal();
        double imposto = subtotal * configuracao.getAliquotaImposto();

        CalculadoraFrete calculadoraFrete = new CalculadoraFrete(estrategiaFrete);
        double frete = calculadoraFrete.calcular(pedido);
        double total = subtotal + imposto + frete;

        notificacaoService.enviarConfirmacao(pedido, total, estrategiaFrete.getNome());
        return new ResumoPedido(pedido.getId(), true, "Pedido finalizado com sucesso!", subtotal, imposto, frete, total);
    }
}
