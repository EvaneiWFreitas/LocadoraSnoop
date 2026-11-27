package security;

import database.Database;
import java.util.Optional;
import model.Usuario;
import util.AppException;

public final class Session {
    private static Usuario usuario;

    private Session() {
    }

    public static void login(Usuario user) {
        usuario = user;
    }

    public static Usuario get() {
        return usuario;
    }

    public static void logout() {
        usuario = null;
    }

    public static boolean isAuthenticated() {
        return usuario != null;
    }

    public static int userId() {
        return usuario == null ? 0 : usuario.id();
    }

    public static boolean isAdmin() {
        return usuario != null && "ADMINISTRADOR".equals(usuario.perfil());
    }

    public static boolean hasPermission(String modulo) {
        if (usuario == null) {
            return false;
        }
        Optional<Integer> value = Database.queryOne(
                "SELECT permitido FROM permissoes WHERE usuario_id=? AND modulo=?",
                rs -> rs.getInt(1), usuario.id(), modulo);
        return value.orElseGet(() -> Permission.allowsDefault(usuario.perfil(), modulo) ? 1 : 0) == 1;
    }

    public static void require(String modulo) {
        if (!hasPermission(modulo)) {
            throw new AppException("Você não tem permissão para acessar " + modulo + ".");
        }
    }

    public static void requireAdmin() {
        if (!isAdmin()) {
            throw new AppException("Somente o administrador pode realizar esta operação.");
        }
    }
}
