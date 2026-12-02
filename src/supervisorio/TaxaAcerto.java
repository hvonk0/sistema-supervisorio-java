package supervisorio;

public class TaxaAcerto {
    private int acertos = 0;
    private int erros = 0;

    public boolean registrar(ContadorPecas.Cor corReal, ContadorPecas.Cor corSeparada) {
        if (corReal == corSeparada) {
            acertos++;
            return true;
        }
        erros++;
        return false;
    }

    public int getAcertos() {
        return acertos;
    }

    public int getErros() {
        return erros;
    }

    public double getTaxa() {
        int total = acertos + erros;
        if (total == 0) {
            return 0.0;
        }
        return acertos * 100.0 / total;
    }

    public String getTexto() {
        return String.format("%.1f%%", getTaxa());
    }
}
