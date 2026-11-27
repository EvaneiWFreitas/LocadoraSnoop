package repository;

import database.Database;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import model.Usuario;
import util.RowMapper;

public final class UsuarioRepository {
    private static final RowMapper<Usuario> MAP = rs -> new Usuario(
            rs.getInt("id"), rs.getString("nome"), rs.getString("login"), rs.getString("senha_hash"),
            rs.getString("perfil"), rs.getString("email"), rs.getString("telefone"),
            rs.getBoolean("ativo"),
            rs.getTimestamp("ultimo_acesso") == null ? null : rs.getTimestamp("ultimo_acesso").toLocalDateTime(),
            rs.getTimestamp("criado_em") == null ? null : rs.getTimestamp("criado_em").toLocalDateTime());

    public List<Usuario> list() {
        return Database.query("SELECT * FROM usuarios WHERE excluido=0 ORDER BY nome", MAP);
    }

    public Optional<Usuario> findByLogin(String login) {
        return Database.queryOne("SELECT * FROM usuarios WHERE login=? AND excluido=0", MAP, login);
    }

    public Optional<Usuario> findById(int id) {
        return Database.queryOne("SELECT * FROM usuarios WHERE id=? AND excluido=0", MAP, id);
    }

    public long insert(Usuario u) {
        return Database.insert("INSERT INTO usuarios (nome, login, senha_hash, perfil, email, telefone, ativo, criado_em) "
                        + "VALUES (?,?,?,?,?,?,?,NOW())",
                u.nome(), u.login(), u.senhaHash(), u.perfil(), u.email(), u.telefone(), u.ativo() ? 1 : 0);
    }

    public void update(Usuario u) {
        Database.update("UPDATE usuarios SET nome=?, login=?, senha_hash=?, perfil=?, email=?, telefone=?, "
                        + "ativo=? WHERE id=?",
                u.nome(), u.login(), u.senhaHash(), u.perfil(), u.email(), u.telefone(), u.ativo() ? 1 : 0, u.id());
    }

    public void updatePassword(int id, String hash) {
        Database.update("UPDATE usuarios SET senha_hash=? WHERE id=?", hash, id);
    }

    public void markAccess(int id) {
        Database.update("UPDATE usuarios SET ultimo_acesso=? WHERE id=?", LocalDateTime.now(), id);
    }

    public void softDelete(int id) {
        Database.update("UPDATE usuarios SET excluido=1, ativo=0 WHERE id=?", id);
    }

    public List<String> permissions(int userId) {
        return Database.query("SELECT modulo FROM permissoes WHERE usuario_id=? AND permitido=1 ORDER BY modulo",
                rs -> rs.getString(1), userId);
    }

    public void setPermissions(int userId, List<String> modules, boolean allowed) {
        Database.transaction(c -> {
            for (String module : modules) {
                Database.update(c, "INSERT INTO permissoes (usuario_id, modulo, permitido) VALUES (?,?,?) "
                                + "ON DUPLICATE KEY UPDATE permitido=VALUES(permitido)",
                        userId, module, allowed ? 1 : 0);
            }
            return null;
        });
    }

    public void resetPermissions(int userId, List<String> modules, List<String> checked) {
        Database.transaction(c -> {
            for (String module : modules) {
                Database.update(c, "INSERT INTO permissoes (usuario_id, modulo, permitido) VALUES (?,?,?) "
                                + "ON DUPLICATE KEY UPDATE permitido=VALUES(permitido)",
                        userId, module, checked.contains(module) ? 1 : 0);
            }
            return null;
        });
    }
}
