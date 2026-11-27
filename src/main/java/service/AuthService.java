package service;

import database.Database;
import java.time.LocalDateTime;
import model.Usuario;
import repository.UsuarioRepository;
import security.Audit;
import security.PasswordHasher;
import security.Session;
import util.AppException;
import util.Validation;

public final class AuthService {
    private final UsuarioRepository repository = new UsuarioRepository();

    public Usuario login(String login, String senha) {
        String userLogin = Validation.text(login, "o usuário", 60);
        if (senha == null || senha.isBlank()) {
            throw new AppException("Informe a senha.");
        }
        Usuario user = repository.findByLogin(userLogin)
                .orElseThrow(() -> new AppException("Usuário ou senha incorretos."));
        if (!user.ativo()) {
            throw new AppException("Este usuário está bloqueado. Contate o administrador.");
        }
        if (!PasswordHasher.matches(senha, user.senhaHash())) {
            Audit.security("SEGURANCA", "LOGIN_FALHA", "Tentativa de login com senha inválida: " + userLogin);
            throw new AppException("Usuário ou senha incorretos.");
        }
        repository.markAccess(user.id());
        Session.login(user);
        Audit.info("SEGURANCA", "LOGIN", "Usuário " + userLogin + " entrou no sistema.");
        return user;
    }

    public void logout() {
        if (Session.isAuthenticated()) {
            Audit.info("SEGURANCA", "LOGOUT", "Usuário " + Session.get().login() + " saiu do sistema.");
        }
        Session.logout();
    }

    public boolean databaseAvailable() {
        return Database.testarConexao();
    }
}
