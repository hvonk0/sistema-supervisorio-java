package supervisorio;

public class StatusComunicacao {
    private final long tempoLimiteMs;
    private long ultimoSinalMs = -1;

    public StatusComunicacao(long tempoLimiteMs) {
        this.tempoLimiteMs = tempoLimiteMs;
    }

    public void receberSinal(long instanteMs) {
        ultimoSinalMs = instanteMs;
    }

    public void desconectar() {
        ultimoSinalMs = -1;
    }

    public boolean isOnline(long agoraMs) {
        if (ultimoSinalMs < 0) {
            return false;
        }
        return (agoraMs - ultimoSinalMs) <= tempoLimiteMs;
    }

    public String getTexto(long agoraMs) {
        return isOnline(agoraMs) ? "Online" : "Offline";
    }
}
