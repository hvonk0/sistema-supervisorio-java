package supervisorio;

public class Camera {
    public enum StatusVisao { DESLIGADA, AGUARDANDO, PROCESSANDO, ERRO }

    private final String id;
    private boolean transmitindo = false;
    private boolean gravando = false;
    private StatusVisao statusVisao = StatusVisao.DESLIGADA;
    private int quadroAtual = 0;

    public Camera(String id) {
        this.id = id;
    }

    public void iniciarStreaming() {
        transmitindo = true;
        statusVisao = StatusVisao.AGUARDANDO;
    }

    public void pararStreaming() {
        transmitindo = false;
        gravando = false;
        statusVisao = StatusVisao.DESLIGADA;
    }

    public boolean isTransmitindo() {
        return transmitindo;
    }

    public boolean iniciarGravacao() {
        if (!transmitindo) {
            return false;
        }
        gravando = true;
        return true;
    }

    public void pararGravacao() {
        gravando = false;
    }

    public boolean isGravando() {
        return gravando;
    }

    public void processarImagem() {
        if (transmitindo) {
            statusVisao = StatusVisao.PROCESSANDO;
        }
    }

    public void finalizarProcessamento() {
        if (transmitindo) {
            statusVisao = StatusVisao.AGUARDANDO;
        }
    }

    public void sinalizarErro() {
        statusVisao = StatusVisao.ERRO;
    }

    public StatusVisao getStatusVisao() {
        return statusVisao;
    }

    public String getTextoStatus() {
        switch (statusVisao) {
            case PROCESSANDO: return "Processando";
            case AGUARDANDO:  return "Aguardando peça";
            case ERRO:        return "Erro na visão";
            default:          return "Desligada";
        }
    }

    public String desenharQuadro() {
        String rec = gravando ? "\u001B[31m● REC\u001B[0m" : "     ";
        String conteudo = transmitindo ? "  [ AO VIVO - quadro " + (++quadroAtual) + " ]  " : "  [ SEM SINAL ]        ";
        return  "+------ Esquemático da Célula ------+\n"
              + "| " + id + "                  " + rec + " |\n"
              + "|  " + String.format("%-31s", conteudo) + "|\n"
              + "|  Visão: " + String.format("%-24s", getTextoStatus()) + "|\n"
              + "+----------------------------------+";
    }
}
