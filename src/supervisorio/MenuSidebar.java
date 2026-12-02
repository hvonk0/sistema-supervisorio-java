package supervisorio;

public class MenuSidebar {
    public enum Modulo {
        PAINEL_GERAL("Painel Geral"),
        PERFIL_CADASTRO("Perfil e Cadastro"),
        CONFIGURACOES("Configurações");

        private final String titulo;

        Modulo(String titulo) {
            this.titulo = titulo;
        }

        public String getTitulo() {
            return titulo;
        }
    }

    private Modulo atual = Modulo.PAINEL_GERAL;

    public boolean navegar(int opcao) {
        Modulo[] modulos = Modulo.values();
        if (opcao < 1 || opcao > modulos.length) {
            return false;
        }
        atual = modulos[opcao - 1];
        return true;
    }

    public Modulo getAtual() {
        return atual;
    }

    public String desenhar() {
        StringBuilder sb = new StringBuilder("+------ MENU ------+\n");
        Modulo[] modulos = Modulo.values();
        for (int i = 0; i < modulos.length; i++) {
            String marcador = (modulos[i] == atual) ? ">" : " ";
            sb.append(String.format("| %s %d. %-20s%n", marcador, i + 1, modulos[i].getTitulo()));
        }
        sb.append("+------------------+");
        return sb.toString();
    }
}
