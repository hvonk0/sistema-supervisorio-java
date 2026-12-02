package supervisorio;

public class BotaoEmergencia {
    public static final String VERMELHO = "\u001B[1;41;97m";
    public static final String RESET = "\u001B[0m";

    private boolean acionado = false;
    private long instanteAcionamentoNs = 0;

    public double pressionar() {
        long inicio = System.nanoTime();
        acionado = true;
        instanteAcionamentoNs = inicio;
        long fim = System.nanoTime();
        return (fim - inicio) / 1_000_000.0;
    }

    public boolean rearmar() {
        if (!acionado) {
            return false;
        }
        acionado = false;
        return true;
    }

    public boolean isAcionado() {
        return acionado;
    }

    public long getInstanteAcionamentoNs() {
        return instanteAcionamentoNs;
    }

    public String desenhar() {
        return VERMELHO + " [ PARADA EMERGÊNCIA ] " + RESET;
    }
}
