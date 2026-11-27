package licensing;

public final class LicenseGate {
    private LicenseGate() {
    }

    public static boolean isBlocked(LicenseService service) {
        return !service.isOperational();
    }

    public static String blockedReason(LicenseService service) {
        License license = service.get();
        if (!service.verifyIntegrity()) {
            return "Integridade da licença comprometida. Contate o administrador do sistema.";
        }
        if ("INATIVA".equals(license.status())) {
            return "Licença ainda não ativada. É necessário ativar o sistema.";
        }
        if ("VENCIDA".equals(license.status()) || (license.dataVencimento() != null
                && license.dataVencimento().isBefore(java.time.LocalDate.now()))) {
            return "Licença vencida em " + license.dataVencimento() + ". Renove para continuar.";
        }
        if ("SUSPENSA".equals(license.status())) {
            return "Licença suspensa pelo administrador.";
        }
        return service.alertMessage();
    }
}
