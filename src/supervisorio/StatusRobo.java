package supervisorio;

public class StatusRobo {
    public enum Estado {
        PRONTO("Verde", "\u001B[32m"),
        EM_EXECUCAO("Azul", "\u001B[34m"),
        PARADO("Vermelho", "\u001B[31m"),
        EMERGENCIA("Vermelho", "\u001B[31m");

        private final String nomeCor;
        private final String codigoAnsi;

        Estado(String nomeCor, String codigoAnsi) {
            this.nomeCor = nomeCor;
            this.codigoAnsi = codigoAnsi;
        }

        public String getNomeCor() {
            return nomeCor;
        }

        public String getCodigoAnsi() {
            return codigoAnsi;
        }
    }

    private Estado estado = Estado.PRONTO;
    private int rampaAtual = 0;

    public void iniciarRampa(int rampa) {
        if (rampa <= 0) {
            throw new IllegalArgumentException("Número da rampa deve ser positivo.");
        }
        rampaAtual = rampa;
        estado = Estado.EM_EXECUCAO;
    }

    public void parar() {
        estado = Estado.PARADO;
    }

    public void entrarEmEmergencia() {
        estado = Estado.EMERGENCIA;
    }

    public void ficarPronto() {
        estado = Estado.PRONTO;
    }

    public Estado getEstado() {
        return estado;
    }

    public String getDescricao() {
        switch (estado) {
            case EM_EXECUCAO:
                return "Rampa " + rampaAtual + " em execução";
            case PARADO:
                return "Robô parado";
            case EMERGENCIA:
                return "PARADA DE EMERGÊNCIA ATIVA";
            default:
                return "Robô pronto";
        }
    }

    public String getIndicador() {
        return estado.getCodigoAnsi() + "●" + BotaoEmergencia.RESET
                + " " + getDescricao() + " (" + estado.getNomeCor() + ")";
    }
}
