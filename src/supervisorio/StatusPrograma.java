package supervisorio;

public class StatusPrograma {
    private boolean habilitado = false;

    public void habilitar() {
        habilitado = true;
    }

    public void desabilitar() {
        habilitado = false;
    }

    public void alternar() {
        habilitado = !habilitado;
    }

    public boolean isHabilitado() {
        return habilitado;
    }

    public String getTexto() {
        return habilitado ? "Habilitado" : "Desabilitado";
    }
}
