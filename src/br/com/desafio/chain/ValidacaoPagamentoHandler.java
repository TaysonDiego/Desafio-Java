package br.com.desafio.chain;

import br.com.desafio.model.Pedido;

/**
 * Elo da cadeia: confirma se o pagamento foi aprovado.
 */
public class ValidacaoPagamentoHandler extends ValidacaoPedidoHandler {
    @Override
    protected ResultadoValidacao executarValidacao(Pedido pedido) {
        if (!pedido.isPagamentoAprovado()) {
            return ResultadoValidacao.erro("Pagamento não aprovado pela operadora.");
        }
        return ResultadoValidacao.ok();
    }
}
