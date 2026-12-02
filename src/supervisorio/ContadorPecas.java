package supervisorio;

public class ContadorPecas {
    public enum Cor { VERMELHA, VERDE, AZUL, AMARELA }

    private final int[] porCor = new int[Cor.values().length];
    private int total = 0;

    public void registrarPeca(Cor cor) {
        porCor[cor.ordinal()]++;
        total++;
    }

    public int getTotal() {
        return total;
    }

    public int getQuantidade(Cor cor) {
        return porCor[cor.ordinal()];
    }

    public String getTotalFormatado() {
        return String.format("%,d peças", total).replace(',', '.');
    }

    public double getPercentual(Cor cor) {
        if (total == 0) {
            return 0.0;
        }
        return getQuantidade(cor) * 100.0 / total;
    }

    public String desenharPainel() {
        StringBuilder sb = new StringBuilder();
        sb.append("Distribuição de peças por cor:\n");
        for (Cor cor : Cor.values()) {
            double pct = getPercentual(cor);
            int barras = (int) Math.round(pct / 2);
            sb.append(String.format("  %-8s | %-50s | %4d (%5.1f%%)%n",
                    cor, "#".repeat(barras), getQuantidade(cor), pct));
        }
        return sb.toString();
    }
}
