package security;

public enum Permission {
    DASHBOARD("Painel"),
    FILMES("Filmes"),
    CLIENTES("Clientes"),
    LOCACOES("Locações"),
    DEVOLUCOES("Devoluções"),
    RESERVAS("Reservas"),
    FINANCEIRO("Financeiro"),
    USUARIOS("Usuários"),
    RELATORIOS("Relatórios"),
    LICENCIAMENTO("Licenciamento"),
    BACKUP("Backup"),
    CONFIGURACOES("Configurações"),
    LOGS("Logs");

    private final String label;

    Permission(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public static boolean allowsDefault(String perfil, String modulo) {
        if ("ADMINISTRADOR".equals(perfil)) {
            return true;
        }
        if ("GERENTE".equals(perfil)) {
            return !modulo.equals("LICENCIAMENTO") && !modulo.equals("BACKUP")
                    && !modulo.equals("USUARIOS") && !modulo.equals("CONFIGURACOES");
        }
        return modulo.equals("DASHBOARD") || modulo.equals("FILMES") || modulo.equals("CLIENTES")
                || modulo.equals("LOCACOES") || modulo.equals("DEVOLUCOES") || modulo.equals("RESERVAS");
    }
}
