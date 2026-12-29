package br.com.desafio.chain;

import br.com.desafio.model.Pedido;
import br.com.desafio.singleton.ConfiguracaoLoja;

/**
 * Elo da cadeia: verifica se o pedido atinge o valor mínimo configurado no Singleton.
 */
public class ValidacaoValorMinimoHandler extends ValidacaoPedidoHandler {
    @Override
    protected ResultadoValidacao executarValidacao(Pedido pedido) {
        if (pedido.getItens().isEmpty()) {
            return ResultadoValidacao.erro("O pedido não possui itens.");
        }
        double minimo = ConfiguracaoLoja.getInstancia().getValorMinimoPedido();
        double subtotal = pedido.calcularSubtotal();
        if (subtotal < minimo) {
            return ResultadoValidacao.erro(
                    String.format("Subtotal (R$ %.2f) abaixo do valor mínimo permitido (R$ %.2f).", subtotal, minimo)
            );
        }
        return ResultadoValidacao.ok();
    }
}
