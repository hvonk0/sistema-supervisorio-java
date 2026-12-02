package supervisorio;

import java.util.ArrayList;
import java.util.List;

public class MedidorTempoCiclo {
    private long inicioMs = -1;
    private final List<Double> ciclosSeg = new ArrayList<>();

    public void iniciarCiclo(long instanteMs) {
        if (inicioMs >= 0) {
            throw new IllegalStateException("Já existe um ciclo em andamento.");
        }
        inicioMs = instanteMs;
    }

    public double finalizarCiclo(long instanteMs) {
        if (inicioMs < 0) {
            throw new IllegalStateException("Nenhum ciclo em andamento.");
        }
        double duracaoSeg = (instanteMs - inicioMs) / 1000.0;
        ciclosSeg.add(duracaoSeg);
        inicioMs = -1;
        return duracaoSeg;
    }

    public void abortarCiclo() {
        inicioMs = -1;
    }

    public boolean isCicloEmAndamento() {
        return inicioMs >= 0;
    }

    public int getQuantidadeCiclos() {
        return ciclosSeg.size();
    }

    public double getUltimoCiclo() {
        return ciclosSeg.isEmpty() ? 0.0 : ciclosSeg.get(ciclosSeg.size() - 1);
    }

    public double getTempoMedio() {
        if (ciclosSeg.isEmpty()) {
            return 0.0;
        }
        double soma = 0;
        for (double c : ciclosSeg) {
            soma += c;
        }
        return soma / ciclosSeg.size();
    }

    public double getTempoTotal() {
        double soma = 0;
        for (double c : ciclosSeg) {
            soma += c;
        }
        return soma;
    }

    public String getTexto() {
        return String.format("%.1f seg", getTempoMedio());
    }
}
