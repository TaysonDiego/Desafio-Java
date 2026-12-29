package br.com.desafio.model;

import java.util.Collections;
import java.util.List;

/**
 * Entidade principal do domínio de pedidos.
 */
public class Pedido {
    private final String id;
    private final String cliente;
    private final String emailCliente;
    private final List<ItemPedido> itens;
    private final double distanciaKm;
    private final boolean pagamentoAprovado;

    public Pedido(
            String id,
            String cliente,
            String emailCliente,
            List<ItemPedido> itens,
            double distanciaKm,
            boolean pagamentoAprovado
    ) {
        this.id = id;
        this.cliente = cliente;
        this.emailCliente = emailCliente;
        this.itens = Collections.unmodifiableList(itens);
        this.distanciaKm = distanciaKm;
        this.pagamentoAprovado = pagamentoAprovado;
    }

    public String getId() {
        return id;
    }

    public String getCliente() {
        return cliente;
    }

    public String getEmailCliente() {
        return emailCliente;
    }

    public List<ItemPedido> getItens() {
        return itens;
    }

    public double getDistanciaKm() {
        return distanciaKm;
    }

    public boolean isPagamentoAprovado() {
        return pagamentoAprovado;
    }

    public double calcularSubtotal() {
        return itens.stream()
                .mapToDouble(ItemPedido::subtotal)
                .sum();
    }
}
