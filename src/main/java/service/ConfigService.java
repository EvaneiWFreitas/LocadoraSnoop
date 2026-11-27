package service;

import config.AppConfig;
import java.util.List;
import model.ConfigEntry;
import repository.ConfigRepository;
import security.Audit;
import security.Session;
import util.Theme;

public final class ConfigService {
    private final ConfigRepository repository = new ConfigRepository();

    public List<ConfigEntry> list() {
        return repository.list();
    }

    public String get(String chave, String fallback) {
        return repository.get(chave, fallback);
    }

    public void set(String chave, String valor, String descricao) {
        repository.set(chave, valor, descricao, Session.userId());
        if ("tema".equals(chave)) {
            AppConfig.set("app.theme", valor);
            Theme.install(valor);
        }
        if ("multa_diaria".equals(chave)) {
            AppConfig.set("app.multa.diaria", valor);
        }
        if ("prazo_reserva_dias".equals(chave)) {
            AppConfig.set("app.reserva.prazo_dias", valor);
        }
        Audit.info("CONFIGURACOES", "ALTERACAO", chave + " = " + valor);
    }
}
