package supervisorio;

import java.time.LocalTime;
import java.util.Random;

public class CelulaRobotica {
    private static final LocalTime INICIO_TURNO = LocalTime.of(8, 0, 0);

    private final BotaoEmergencia botao = new BotaoEmergencia();
    private final StatusRobo statusRobo = new StatusRobo();
    private final StatusPrograma programa = new StatusPrograma();
    private final StatusComunicacao comunicacao = new StatusComunicacao(5000);
    private final ContadorPecas contador = new ContadorPecas();
    private final MedidorTempoCiclo medidor = new MedidorTempoCiclo();
    private final TaxaAcerto taxa = new TaxaAcerto();
    private final Camera camera = new Camera("CAM-01");
    private final RegistroLogs logs = new RegistroLogs();
    private final MenuSidebar menu = new MenuSidebar();

    private final Random aleatorio;
    private double cicloIdealSeg = 4.0;
    private double chanceAcerto = 0.985;

    private long relogioMs = 0;
    private double tempoParadoSeg = 0;

    public CelulaRobotica(long semente) {
        this.aleatorio = new Random(semente);
    }

    private LocalTime horarioAtual() {
        return INICIO_TURNO.plusNanos(relogioMs * 1_000_000L);
    }

    private void log(String acao) {
        logs.registrar(horarioAtual(), acao);
    }

    public void avancarTempo(double segundos) {
        relogioMs += Math.round(segundos * 1000);
        if (!podeProduzir()) {
            tempoParadoSeg += segundos;
        }
    }

    public void ligarSistema() {
        comunicacao.receberSinal(relogioMs);
        programa.habilitar();
        camera.iniciarStreaming();
        camera.iniciarGravacao();
        statusRobo.ficarPronto();
        log("Sistema ligado - comunicação Online, programa Habilitado, CAM-01 transmitindo");
    }

    public boolean podeProduzir() {
        return !botao.isAcionado() && programa.isHabilitado() && comunicacao.isOnline(relogioMs);
    }

    public String motivoBloqueio() {
        if (botao.isAcionado()) return "Parada de emergência acionada";
        if (!programa.isHabilitado()) return "Programa desabilitado";
        if (!comunicacao.isOnline(relogioMs)) return "Comunicação Offline";
        return null;
    }

    public boolean processarPeca() {
        String motivo = motivoBloqueio();
        if (motivo != null) {
            log("Peça recusada: " + motivo);
            return false;
        }

        ContadorPecas.Cor[] cores = ContadorPecas.Cor.values();
        ContadorPecas.Cor corReal = cores[aleatorio.nextInt(cores.length)];

        ContadorPecas.Cor corSeparada = corReal;
        if (aleatorio.nextDouble() > chanceAcerto) {
            corSeparada = cores[(corReal.ordinal() + 1) % cores.length];
        }

        int rampa = corSeparada.ordinal() + 1;
        statusRobo.iniciarRampa(rampa);
        medidor.iniciarCiclo(relogioMs);
        camera.processarImagem();

        double duracaoSeg = 3.5 + aleatorio.nextDouble() * 1.5;
        avancarTempo(duracaoSeg);

        double ciclo = medidor.finalizarCiclo(relogioMs);
        camera.finalizarProcessamento();
        contador.registrarPeca(corSeparada);
        boolean acertou = taxa.registrar(corReal, corSeparada);
        comunicacao.receberSinal(relogioMs);

        log(String.format("Peça %d %s -> Rampa %d (%.1f s)%s",
                contador.getTotal(), corSeparada, rampa, ciclo,
                acertou ? "" : " [ERRO: cor real " + corReal + "]"));
        return true;
    }

    public int produzir(int quantidade) {
        int feitas = 0;
        for (int i = 0; i < quantidade; i++) {
            if (!processarPeca()) {
                break;
            }
            feitas++;
        }
        if (podeProduzir()) {
            statusRobo.ficarPronto();
        }
        return feitas;
    }

    public double acionarEmergencia() {
        double tempoMs = botao.pressionar();
        medidor.abortarCiclo();
        statusRobo.entrarEmEmergencia();
        camera.processarImagem();
        camera.finalizarProcessamento();
        log(String.format("PARADA DE EMERGÊNCIA acionada (comando processado em %.3f ms)", tempoMs));
        return tempoMs;
    }

    public boolean rearmar() {
        if (botao.rearmar()) {
            statusRobo.ficarPronto();
            comunicacao.receberSinal(relogioMs);
            log("Emergência rearmada pelo operador");
            return true;
        }
        return false;
    }

    public void alternarPrograma() {
        programa.alternar();
        if (!programa.isHabilitado()) {
            statusRobo.parar();
        } else if (!botao.isAcionado()) {
            statusRobo.ficarPronto();
        }
        log("Programa " + programa.getTexto());
    }

    public void alternarComunicacao() {
        if (comunicacao.isOnline(relogioMs)) {
            comunicacao.desconectar();
            statusRobo.parar();
            log("Comunicação perdida - Offline");
        } else {
            comunicacao.receberSinal(relogioMs);
            if (podeProduzir()) {
                statusRobo.ficarPronto();
            }
            log("Comunicação restabelecida - Online");
        }
    }

    public void alternarGravacao() {
        if (camera.isGravando()) {
            camera.pararGravacao();
            log("Gravação da CAM-01 parada");
        } else if (camera.iniciarGravacao()) {
            log("Gravação da CAM-01 iniciada");
        }
    }

    public double getDisponibilidade() {
        return CalculadoraOEE.disponibilidade(relogioMs / 1000.0, tempoParadoSeg);
    }

    public double getPerformance() {
        return CalculadoraOEE.performance(cicloIdealSeg, contador.getTotal(), medidor.getTempoTotal());
    }

    public double getQualidade() {
        return CalculadoraOEE.qualidade(taxa.getAcertos(), contador.getTotal());
    }

    public double getOEE() {
        return CalculadoraOEE.oee(getDisponibilidade(), getPerformance(), getQualidade());
    }

    public String desenharPainelGeral() {
        String sep = "=".repeat(64);
        StringBuilder sb = new StringBuilder();
        sb.append(sep).append('\n');
        sb.append(" SISTEMA DE MONITORAMENTO INTEGRADO          ")
          .append(botao.desenhar()).append('\n');
        sb.append(sep).append('\n');
        sb.append(String.format(" Horário do turno ...........: %s%n", horarioAtual().withNano(0)));
        sb.append(String.format(" [RF-02] Status do robô .....: %s%n", statusRobo.getIndicador()));
        sb.append(String.format(" [RF-03] Programa ...........: %s%n", programa.getTexto()));
        sb.append(String.format(" [RF-04] Comunicação ........: %s%n", comunicacao.getTexto(relogioMs)));
        sb.append(String.format(" [RF-05] Peças processadas ..: %s%n", contador.getTotalFormatado()));
        sb.append(String.format(" [RF-06] Tempo de ciclo .....: %s (último: %.1f seg)%n",
                medidor.getTexto(), medidor.getUltimoCiclo()));
        sb.append(String.format(" [RF-07] Taxa de acerto .....: %s%n", taxa.getTexto()));
        sb.append(String.format(" [RF-12] OEE ................: %.1f%% (%s)%n",
                getOEE(), CalculadoraOEE.classificar(getOEE())));
        sb.append(String.format(" [RF-13] Disponibilidade ....: %.1f%%%n", getDisponibilidade()));
        sb.append(sep).append('\n');
        sb.append(" [RF-08/09/10] Câmera\n").append(camera.desenharQuadro()).append('\n');
        sb.append(" [RF-14] ").append(contador.desenharPainel());
        sb.append(" [RF-11] ").append(logs.desenharPainel(5));
        return sb.toString();
    }

    public BotaoEmergencia getBotao() { return botao; }
    public StatusRobo getStatusRobo() { return statusRobo; }
    public StatusPrograma getPrograma() { return programa; }
    public StatusComunicacao getComunicacao() { return comunicacao; }
    public ContadorPecas getContador() { return contador; }
    public MedidorTempoCiclo getMedidor() { return medidor; }
    public TaxaAcerto getTaxa() { return taxa; }
    public Camera getCamera() { return camera; }
    public RegistroLogs getLogs() { return logs; }
    public MenuSidebar getMenu() { return menu; }
    public long getRelogioMs() { return relogioMs; }

    public double getCicloIdealSeg() { return cicloIdealSeg; }

    public void setCicloIdealSeg(double cicloIdealSeg) {
        if (cicloIdealSeg <= 0) {
            throw new IllegalArgumentException("Ciclo ideal deve ser maior que zero.");
        }
        this.cicloIdealSeg = cicloIdealSeg;
        log(String.format("Configuração: ciclo ideal alterado para %.1f s", cicloIdealSeg));
    }
}
