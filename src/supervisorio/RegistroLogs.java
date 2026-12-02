package supervisorio;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class RegistroLogs {
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("HH:mm:ss");

    public static class Evento {
        private final LocalTime horario;
        private final String acao;

        public Evento(LocalTime horario, String acao) {
            this.horario = horario;
            this.acao = acao;
        }

        public LocalTime getHorario() {
            return horario;
        }

        public String getAcao() {
            return acao;
        }

        @Override
        public String toString() {
            return "[" + horario.format(FORMATO) + "] " + acao;
        }
    }

    private final List<Evento> eventos = new ArrayList<>();

    public void registrar(String acao) {
        registrar(LocalTime.now(), acao);
    }

    public void registrar(LocalTime horario, String acao) {
        int posicao = eventos.size();
        while (posicao > 0 && eventos.get(posicao - 1).getHorario().isAfter(horario)) {
            posicao--;
        }
        eventos.add(posicao, new Evento(horario, acao));
    }

    public List<Evento> getEventos() {
        return new ArrayList<>(eventos);
    }

    public int getQuantidade() {
        return eventos.size();
    }

    public String desenharPainel(int ultimos) {
        StringBuilder sb = new StringBuilder("===== LOGS DO ROBÔ =====\n");
        int inicio = Math.max(0, eventos.size() - ultimos);
        for (int i = inicio; i < eventos.size(); i++) {
            sb.append("  ").append(eventos.get(i)).append('\n');
        }
        if (eventos.isEmpty()) {
            sb.append("  (nenhum evento)\n");
        }
        return sb.toString();
    }
}
