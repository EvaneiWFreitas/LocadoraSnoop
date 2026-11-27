package service;

import java.util.Arrays;
import java.util.List;
import model.Usuario;
import repository.UsuarioRepository;
import security.Audit;
import security.PasswordHasher;
import security.Permission;
import security.Session;
import util.AppException;
import util.Validation;

public final class UsuarioService {
    private final UsuarioRepository repository = new UsuarioRepository();

    public List<Usuario> list() {
        return repository.list();
    }

    public Usuario find(int id) {
        return repository.findById(id).orElseThrow(() -> new AppException("Usuário não encontrado."));
    }

    public long create(String nome, String login, String senha, String perfil, String email, String telefone,
                       List<String> permissoes) {
        Session.requireAdmin();
        String userLogin = Validation.text(login, "o login", 60).toLowerCase();
        if (repository.findByLogin(userLogin).isPresent()) {
            throw new AppException("Login já cadastrado.");
        }
        if (!List.of("ADMINISTRADOR", "GERENTE", "ATENDENTE").contains(perfil)) {
            throw new AppException("Perfil inválido.");
        }
        long id = repository.insert(new Usuario(0, Validation.text(nome, "o nome", 150), userLogin,
                PasswordHasher.hash(senha), perfil, Validation.email(email), Validation.optional(telefone, 20),
                true, null, null));
        repository.resetPermissions((int) id, allModules(), permissoes == null ? List.of() : permissoes);
        Audit.security("USUARIOS", "CRIACAO", "Usuário " + userLogin + " criado com perfil " + perfil + ".");
        return id;
    }

    public void update(int id, String nome, String login, String novaSenha, String perfil, String email,
                       String telefone, boolean ativo, List<String> permissoes) {
        Session.requireAdmin();
        Usuario atual = find(id);
        if (atual.id() == Session.userId() && !ativo) {
            throw new AppException("Você não pode bloquear o próprio usuário.");
        }
        if ("ADMINISTRADOR".equals(atual.perfil()) && !"ADMINISTRADOR".equals(perfil) && countAdmins() <= 1) {
            throw new AppException("Não é possível rebaixar o único administrador do sistema.");
        }
        if (!List.of("ADMINISTRADOR", "GERENTE", "ATENDENTE").contains(perfil)) {
            throw new AppException("Perfil inválido.");
        }
        String userLogin = Validation.text(login, "o login", 60);
        Usuario duplicado = repository.findByLogin(userLogin).orElse(null);
        if (duplicado != null && duplicado.id() != id) {
            throw new AppException("Login já cadastrado.");
        }
        String hash = novaSenha == null || novaSenha.isBlank()
                ? atual.senhaHash() : PasswordHasher.hash(novaSenha);
        Usuario atualizado = new Usuario(id, Validation.text(nome, "o nome", 150), userLogin, hash,
                perfil, Validation.email(email), Validation.optional(telefone, 20), ativo,
                atual.ultimoAcesso(), atual.criadoEm());
        repository.update(atualizado);
        repository.resetPermissions(id, allModules(), permissoes == null ? List.of() : permissoes);
        refreshSession(atualizado);
        Audit.security("USUARIOS", "EDICAO", "Usuário " + userLogin + " atualizado.");
    }

    public void resetPassword(int id, String novaSenha) {
        Session.requireAdmin();
        Usuario u = find(id);
        String hash = PasswordHasher.hash(novaSenha);
        repository.updatePassword(id, hash);
        refreshSession(new Usuario(u.id(), u.nome(), u.login(), hash, u.perfil(), u.email(), u.telefone(),
                u.ativo(), u.ultimoAcesso(), u.criadoEm()));
        Audit.security("USUARIOS", "REDEFINICAO_SENHA", "Senha redefinida para " + u.login() + ".");
    }

    public void changeOwnPassword(String atual, String nova) {
        Usuario u = Session.get();
        if (u == null || !PasswordHasher.matches(atual, u.senhaHash())) {
            throw new AppException("Senha atual incorreta.");
        }
        String hash = PasswordHasher.hash(nova);
        repository.updatePassword(u.id(), hash);
        refreshSession(new Usuario(u.id(), u.nome(), u.login(), hash, u.perfil(), u.email(), u.telefone(),
                u.ativo(), u.ultimoAcesso(), u.criadoEm()));
        Audit.security("USUARIOS", "ALTERACAO_SENHA", "Usuário " + u.login() + " alterou sua senha.");
    }

    public void block(int id, boolean blocked) {
        Session.requireAdmin();
        Usuario u = find(id);
        if (u.id() == Session.userId()) {
            throw new AppException("Você não pode alterar o bloqueio do próprio usuário.");
        }
        if (blocked && "ADMINISTRADOR".equals(u.perfil()) && countAdmins() <= 1) {
            throw new AppException("Não é possível bloquear o único administrador.");
        }
        repository.update(new Usuario(u.id(), u.nome(), u.login(), u.senhaHash(), u.perfil(), u.email(),
                u.telefone(), !blocked, u.ultimoAcesso(), u.criadoEm()));
        Audit.security("USUARIOS", blocked ? "BLOQUEIO" : "DESBLOQUEIO", "Usuário " + u.login() + ".");
    }

    public void delete(int id) {
        Session.requireAdmin();
        Usuario u = find(id);
        if (u.id() == Session.userId()) {
            throw new AppException("Você não pode excluir o próprio usuário.");
        }
        if ("ADMINISTRADOR".equals(u.perfil()) && countAdmins() <= 1) {
            throw new AppException("Não é possível excluir o único administrador.");
        }
        repository.softDelete(id);
        Audit.security("USUARIOS", "EXCLUSAO", "Usuário " + u.login() + " excluído logicamente.");
    }

    public List<String> permissions(int userId) {
        return repository.permissions(userId);
    }

    public List<String> allModules() {
        return Arrays.stream(Permission.values()).map(Enum::name).toList();
    }

    private void refreshSession(Usuario user) {
        if (Session.isAuthenticated() && Session.userId() == user.id()) {
            Session.login(user);
        }
    }

    private int countAdmins() {
        return (int) repository.list().stream().filter(u -> "ADMINISTRADOR".equals(u.perfil())).count();
    }
}
