package br.com.desafio.subsistema;

import java.util.Map;

/**
 * Subsistema simulado de estoque.
 */
public class EstoqueService {
    private final Map<String, Integer> saldoPorProduto = Map.of(
            "Teclado Mecânico", 10,
            "Mouse Gamer", 5,
            "Monitor 27\"", 3,
            "Cabo USB-C", 25,
            "Headset", 0
    );

    public boolean possuiEstoque(String nomeProduto, int quantidadeSolicitada) {
        int saldo = saldoPorProduto.getOrDefault(nomeProduto, 0);
        return saldo >= quantidadeSolicitada;
    }
}
