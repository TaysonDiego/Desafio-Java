package br.com.desafio.singleton;

/**
 * Padrão Singleton (Bill Pugh Holder idiom - lazy e thread-safe).
 * Centraliza as configurações globais da loja em uma única instância.
 */
public final class ConfiguracaoLoja {
    private String nomeLoja;
    private double aliquotaImposto;
    private double valorMinimoPedido;

    private ConfiguracaoLoja() {
        this.nomeLoja = "Java Patterns Store";
        this.aliquotaImposto = 0.08;
        this.valorMinimoPedido = 20.0;
    }

    private static final class Holder {
        private static final ConfiguracaoLoja INSTANCIA = new ConfiguracaoLoja();
    }

    public static ConfiguracaoLoja getInstancia() {
        return Holder.INSTANCIA;
    }

    public String getNomeLoja() {
        return nomeLoja;
    }

    public void setNomeLoja(String nomeLoja) {
        this.nomeLoja = nomeLoja;
    }

    public double getAliquotaImposto() {
        return aliquotaImposto;
    }

    public void setAliquotaImposto(double aliquotaImposto) {
        if (aliquotaImposto < 0 || aliquotaImposto > 1) {
            throw new IllegalArgumentException("Alíquota deve estar entre 0 e 1.");
        }
        this.aliquotaImposto = aliquotaImposto;
    }

    public double getValorMinimoPedido() {
        return valorMinimoPedido;
    }

    public void setValorMinimoPedido(double valorMinimoPedido) {
        this.valorMinimoPedido = valorMinimoPedido;
    }
}
