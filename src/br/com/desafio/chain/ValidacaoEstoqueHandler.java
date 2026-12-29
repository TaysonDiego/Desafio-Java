package br.com.desafio.chain;

import br.com.desafio.model.ItemPedido;
import br.com.desafio.model.Pedido;
import br.com.desafio.subsistema.EstoqueService;

/**
 * Elo da cadeia: verifica disponibilidade em estoque de todos os itens do pedido.
 */
public class ValidacaoEstoqueHandler extends ValidacaoPedidoHandler {
    private final EstoqueService estoqueService;

    public ValidacaoEstoqueHandler(EstoqueService estoqueService) {
        this.estoqueService = estoqueService;
    }

    @Override
    protected ResultadoValidacao executarValidacao(Pedido pedido) {
        for (ItemPedido item : pedido.getItens()) {
            if (!estoqueService.possuiEstoque(item.nome(), item.quantidade())) {
                return ResultadoValidacao.erro(
                        String.format("Estoque insuficiente para o item '%s' (qtd: %d).", item.nome(), item.quantidade())
                );
            }
        }
        return ResultadoValidacao.ok();
    }
}
