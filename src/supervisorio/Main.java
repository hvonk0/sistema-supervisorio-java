package supervisorio;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        CelulaRobotica celula = new CelulaRobotica(42);
        celula.ligarSistema();

        if (args.length > 0 && args[0].equals("--demo")) {
            demonstracao(celula);
            return;
        }

        Scanner entrada = new Scanner(System.in);
        boolean executando = true;
        while (executando) {
            System.out.println();
            System.out.println(celula.getMenu().desenhar());
            switch (celula.getMenu().getAtual()) {
                case PAINEL_GERAL:
                    executando = telaPainelGeral(celula, entrada);
                    break;
                case PERFIL_CADASTRO:
                    executando = telaPerfil(celula, entrada);
                    break;
                case CONFIGURACOES:
                    executando = telaConfiguracoes(celula, entrada);
                    break;
            }
        }
        System.out.println("Sistema encerrado.");
    }

    private static boolean telaPainelGeral(CelulaRobotica celula, Scanner entrada) {
        System.out.println(celula.desenharPainelGeral());
        System.out.println(" 1 - Processar peças");
        System.out.println(" 2 - " + celula.getBotao().desenhar() + " (RF-01)");
        System.out.println(" 3 - Rearmar emergência");
        System.out.println(" 4 - Habilitar/Desabilitar programa (RF-03)");
        System.out.println(" 5 - Derrubar/Restabelecer comunicação (RF-04)");
        System.out.println(" 6 - Ligar/Desligar gravação REC (RF-09)");
        System.out.println(" 7 - Ver todos os logs (RF-11)");
        System.out.println(" 8 - Aguardar (avançar tempo)");
        System.out.println(" 9 - Ir para outro módulo (menu lateral)");
        System.out.println(" 0 - Sair");

        int opcao = lerInteiro(entrada, "Opção: ");
        switch (opcao) {
            case 1:
                int qtd = lerInteiro(entrada, "Quantas peças? ");
                int feitas = celula.produzir(qtd);
                System.out.println(feitas + " peça(s) processada(s).");
                if (feitas < qtd) {
                    System.out.println("Produção interrompida: " + celula.motivoBloqueio());
                }
                break;
            case 2:
                double ms = celula.acionarEmergencia();
                System.out.printf("EMERGÊNCIA! Comando de parada processado em %.3f ms.%n", ms);
                break;
            case 3:
                System.out.println(celula.rearmar() ? "Rearmado." : "Não havia emergência ativa.");
                break;
            case 4:
                celula.alternarPrograma();
                break;
            case 5:
                celula.alternarComunicacao();
                break;
            case 6:
                celula.alternarGravacao();
                break;
            case 7:
                System.out.println(celula.getLogs().desenharPainel(Integer.MAX_VALUE));
                break;
            case 8:
                int seg = lerInteiro(entrada, "Quantos segundos? ");
                celula.avancarTempo(seg);
                break;
            case 9:
                escolherModulo(celula, entrada);
                break;
            case 0:
                return false;
            default:
                System.out.println("Opção inválida.");
        }
        return true;
    }

    private static boolean telaPerfil(CelulaRobotica celula, Scanner entrada) {
        System.out.println("===== PERFIL E CADASTRO =====");
        System.out.println(" Operador: Operador SENAI");
        System.out.println(" Turno...: 1º turno (08:00)");
        System.out.println(" 9 - Ir para outro módulo | 0 - Sair");
        int opcao = lerInteiro(entrada, "Opção: ");
        if (opcao == 0) return false;
        if (opcao == 9) escolherModulo(celula, entrada);
        return true;
    }

    private static boolean telaConfiguracoes(CelulaRobotica celula, Scanner entrada) {
        System.out.println("===== CONFIGURAÇÕES =====");
        System.out.printf(" Ciclo ideal atual (usado no OEE): %.1f s%n", celula.getCicloIdealSeg());
        System.out.println(" 1 - Alterar ciclo ideal | 9 - Ir para outro módulo | 0 - Sair");
        int opcao = lerInteiro(entrada, "Opção: ");
        if (opcao == 0) return false;
        if (opcao == 1) {
            double novo = lerInteiro(entrada, "Novo ciclo ideal (segundos inteiros): ");
            try {
                celula.setCicloIdealSeg(novo);
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
        if (opcao == 9) escolherModulo(celula, entrada);
        return true;
    }

    private static void escolherModulo(CelulaRobotica celula, Scanner entrada) {
        int destino = lerInteiro(entrada, "Módulo (1-Painel Geral, 2-Perfil e Cadastro, 3-Configurações): ");
        if (!celula.getMenu().navegar(destino)) {
            System.out.println("Módulo inexistente.");
        }
    }

    private static int lerInteiro(Scanner entrada, String mensagem) {
        while (true) {
            System.out.print(mensagem);
            if (!entrada.hasNextLine()) {
                return 0;
            }
            String linha = entrada.nextLine().trim();
            try {
                return Integer.parseInt(linha);
            } catch (NumberFormatException e) {
                System.out.println("Digite um número válido.");
            }
        }
    }

    private static void demonstracao(CelulaRobotica celula) {
        System.out.println(">>> Produzindo 20 peças...");
        celula.produzir(20);
        System.out.println(celula.desenharPainelGeral());

        System.out.println(">>> Acionando PARADA DE EMERGÊNCIA (RF-01)...");
        celula.acionarEmergencia();
        celula.avancarTempo(30);
        System.out.println(">>> Tentando produzir com emergência ativa: "
                + celula.produzir(5) + " peça(s) feitas.");

        System.out.println(">>> Rearmando e produzindo mais 10 peças...");
        celula.rearmar();
        celula.produzir(10);

        System.out.println(">>> Navegando pelo menu lateral (RF-15)...");
        celula.getMenu().navegar(3);
        System.out.println(celula.getMenu().desenhar());
        celula.getMenu().navegar(1);

        System.out.println(celula.desenharPainelGeral());
        System.out.println(celula.getLogs().desenharPainel(Integer.MAX_VALUE));
    }
}
