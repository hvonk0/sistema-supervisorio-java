package supervisorio;

import java.time.LocalTime;

public class TestesRequisitos {
    private static int aprovados = 0;
    private static int reprovados = 0;

    private static void verificar(String descricao, boolean condicao) {
        if (condicao) {
            aprovados++;
            System.out.println("[OK]     " + descricao);
        } else {
            reprovados++;
            System.out.println("[FALHOU] " + descricao);
        }
    }

    private static boolean quase(double a, double b) {
        return Math.abs(a - b) < 0.01;
    }

    public static void main(String[] args) {
        CelulaRobotica c = new CelulaRobotica(1);
        c.ligarSistema();
        c.produzir(3);
        double ms = c.acionarEmergencia();
        verificar("RF-01 emergência fica acionada", c.getBotao().isAcionado());
        verificar("RF-01 nenhuma peça é processada durante emergência", c.produzir(5) == 0);
        c.avancarTempo(10);
        verificar("RF-01 comando processado em menos de 20 ms (RNF-11)", ms < 20);
        verificar("RF-01 rearme libera a produção", c.rearmar() && c.produzir(2) == 2);

        StatusRobo sr = new StatusRobo();
        sr.iniciarRampa(3);
        verificar("RF-02 descrição 'Rampa 3 em execução'", sr.getDescricao().equals("Rampa 3 em execução"));
        verificar("RF-02 execução usa indicador Azul", sr.getEstado().getNomeCor().equals("Azul"));
        sr.entrarEmEmergencia();
        verificar("RF-02 emergência usa indicador Vermelho", sr.getEstado().getNomeCor().equals("Vermelho"));

        StatusPrograma sp = new StatusPrograma();
        verificar("RF-03 começa Desabilitado", sp.getTexto().equals("Desabilitado"));
        sp.habilitar();
        verificar("RF-03 passa a Habilitado", sp.getTexto().equals("Habilitado"));

        StatusComunicacao sc = new StatusComunicacao(5000);
        verificar("RF-04 sem sinal = Offline", sc.getTexto(0).equals("Offline"));
        sc.receberSinal(1000);
        verificar("RF-04 sinal recente = Online", sc.getTexto(3000).equals("Online"));
        verificar("RF-04 sinal antigo = Offline", sc.getTexto(7000).equals("Offline"));

        ContadorPecas cp = new ContadorPecas();
        for (int i = 0; i < 1257; i++) {
            cp.registrarPeca(i % 4 == 0 ? ContadorPecas.Cor.AZUL : ContadorPecas.Cor.VERDE);
        }
        verificar("RF-05 formato '1.257 peças'", cp.getTotalFormatado().equals("1.257 peças"));
        verificar("RF-14 contagem por cor soma o total",
                cp.getQuantidade(ContadorPecas.Cor.AZUL) + cp.getQuantidade(ContadorPecas.Cor.VERDE) == 1257);
        verificar("RF-14 painel desenha as barras", cp.desenharPainel().contains("#"));

        MedidorTempoCiclo mt = new MedidorTempoCiclo();
        mt.iniciarCiclo(0);
        mt.finalizarCiclo(4000);
        mt.iniciarCiclo(4000);
        mt.finalizarCiclo(8400);
        verificar("RF-06 média de 4,0 e 4,4 = 4,2 seg", quase(mt.getTempoMedio(), 4.2));
        mt.iniciarCiclo(9000);
        mt.abortarCiclo();
        verificar("RF-06 ciclo abortado não entra na média", mt.getQuantidadeCiclos() == 2);

        TaxaAcerto ta = new TaxaAcerto();
        for (int i = 0; i < 197; i++) ta.registrar(ContadorPecas.Cor.AZUL, ContadorPecas.Cor.AZUL);
        for (int i = 0; i < 3; i++) ta.registrar(ContadorPecas.Cor.AZUL, ContadorPecas.Cor.VERDE);
        verificar("RF-07 taxa 197/200 = 98,5%", quase(ta.getTaxa(), 98.5));

        Camera cam = new Camera("CAM-01");
        verificar("RF-09 não grava sem streaming", !cam.iniciarGravacao());
        cam.iniciarStreaming();
        verificar("RF-08 streaming ativo", cam.isTransmitindo() && cam.desenharQuadro().contains("AO VIVO"));
        cam.iniciarGravacao();
        verificar("RF-09 REC aparece no quadro", cam.desenharQuadro().contains("REC"));
        cam.processarImagem();
        verificar("RF-10 status 'Processando'", cam.getTextoStatus().equals("Processando"));

        RegistroLogs rl = new RegistroLogs();
        rl.registrar(LocalTime.of(10, 0), "B");
        rl.registrar(LocalTime.of(9, 0), "A");
        rl.registrar(LocalTime.of(11, 0), "C");
        verificar("RF-11 logs em ordem cronológica",
                rl.getEventos().get(0).getAcao().equals("A") && rl.getEventos().get(2).getAcao().equals("C"));
        verificar("RF-11 log mostra timestamp", rl.getEventos().get(0).toString().startsWith("[09:00:00]"));

        double disp = CalculadoraOEE.disponibilidade(480 * 60, 48 * 60);
        verificar("RF-13 disponibilidade 432/480 min = 90%", quase(disp, 90.0));
        double oee = CalculadoraOEE.oee(90, 95, 99.4);
        verificar("RF-12 OEE 90% x 95% x 99,4% = 85,0%", quase(oee, 84.99));
        verificar("RF-12 classificação 'Classe mundial'", CalculadoraOEE.classificar(86).equals("Classe mundial"));
        verificar("RF-13 disponibilidade cai com emergência", c.getDisponibilidade() < 100);

        MenuSidebar menu = new MenuSidebar();
        verificar("RF-15 começa no Painel Geral", menu.getAtual() == MenuSidebar.Modulo.PAINEL_GERAL);
        menu.navegar(3);
        verificar("RF-15 navega para Configurações", menu.getAtual() == MenuSidebar.Modulo.CONFIGURACOES);
        verificar("RF-15 recusa opção inválida", !menu.navegar(7));

        System.out.println();
        System.out.println("Resultado: " + aprovados + " aprovados, " + reprovados + " reprovados.");
        if (reprovados > 0) {
            System.exit(1);
        }
    }
}
