package br.com.desafio.chain;

import br.com.desafio.model.Pedido;

/**
 * Padrão Chain of Responsibility: classe base para etapas encadeadas de validação do pedido.
 */
public abstract class ValidacaoPedidoHandler {
    private ValidacaoPedidoHandler proximo;

    public ValidacaoPedidoHandler encadearCom(ValidacaoPedidoHandler proximo) {
        this.proximo = proximo;
        return proximo;
    }

    public ResultadoValidacao validar(Pedido pedido) {
        ResultadoValidacao resultado = executarValidacao(pedido);
        if (!resultado.valido()) {
            return resultado;
        }
        if (proximo == null) {
            return ResultadoValidacao.ok();
        }
        return proximo.validar(pedido);
    }

    protected abstract ResultadoValidacao executarValidacao(Pedido pedido);
}
