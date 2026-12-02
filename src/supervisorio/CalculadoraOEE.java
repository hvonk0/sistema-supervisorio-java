package supervisorio;

public class CalculadoraOEE {
    public static double disponibilidade(double tempoPlanejadoSeg, double tempoParadoSeg) {
        if (tempoPlanejadoSeg <= 0) {
            return 0.0;
        }
        double operando = Math.max(0, tempoPlanejadoSeg - tempoParadoSeg);
        return operando / tempoPlanejadoSeg * 100.0;
    }

    public static double performance(double cicloIdealSeg, int pecasProduzidas, double tempoOperandoSeg) {
        if (tempoOperandoSeg <= 0) {
            return 0.0;
        }
        double perf = (cicloIdealSeg * pecasProduzidas) / tempoOperandoSeg * 100.0;
        return Math.min(perf, 100.0);
    }

    public static double qualidade(int pecasBoas, int pecasProduzidas) {
        if (pecasProduzidas == 0) {
            return 0.0;
        }
        return pecasBoas * 100.0 / pecasProduzidas;
    }

    public static double oee(double disponibilidadePct, double performancePct, double qualidadePct) {
        return (disponibilidadePct / 100.0) * (performancePct / 100.0) * (qualidadePct / 100.0) * 100.0;
    }

    public static String classificar(double oeePct) {
        if (oeePct >= 85) return "Classe mundial";
        if (oeePct >= 60) return "Típico / aceitável";
        if (oeePct >= 40) return "Baixo";
        return "Crítico";
    }
}
