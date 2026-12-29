package br.com.desafio.subsistema;

import br.com.desafio.model.Pedido;

/**
 * Subsistema simulado de notificações por e-mail.
 */
public class NotificacaoService {
    public void enviarConfirmacao(Pedido pedido, double total, String tipoFrete) {
        System.out.printf(
                "[NOTIFICAÇÃO] E-mail enviado para %s (%s): Pedido %s confirmado | Frete: %s | Total: R$ %.2f%n",
                pedido.getCliente(),
                pedido.getEmailCliente(),
                pedido.getId(),
                tipoFrete,
                total
        );
    }

    public void enviarFalha(Pedido pedido, String motivo) {
        System.out.printf(
                "[NOTIFICAÇÃO] E-mail enviado para %s (%s): Pedido %s recusado | Motivo: %s%n",
                pedido.getCliente(),
                pedido.getEmailCliente(),
                pedido.getId(),
                motivo
        );
    }
}
