package database;

import config.AppConfig;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import util.AppException;
import util.RowMapper;

public final class Database {
    private Database() {
    }

    public static Connection open() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection c = DriverManager.getConnection(
                    AppConfig.get("db.url"),
                    AppConfig.get("db.user", "root"),
                    AppConfig.get("db.password", ""));
            c.setAutoCommit(true);
            return c;
        } catch (Exception e) {
            throw new AppException("Não foi possível conectar ao MySQL: " + e.getMessage(), e);
        }
    }

    public static boolean testarConexao() {
        try (Connection c = open(); PreparedStatement ps = c.prepareStatement("SELECT 1")) {
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) == 1;
            }
        } catch (Exception e) {
            return false;
        }
    }

    public static <T> List<T> query(String sql, RowMapper<T> mapper, Object... params) {
        try (Connection c = open()) {
            return query(c, sql, mapper, params);
        } catch (SQLException e) {
            throw new AppException("Erro ao consultar o banco: " + e.getMessage(), e);
        }
    }

    public static <T> List<T> query(Connection c, String sql, RowMapper<T> mapper, Object... params) {
        List<T> result = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            setParams(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapper.map(rs));
                }
            }
        } catch (Exception e) {
            throw new AppException("Erro ao consultar o banco: " + e.getMessage(), e);
        }
        return result;
    }

    public static <T> Optional<T> queryOne(String sql, RowMapper<T> mapper, Object... params) {
        return query(sql, mapper, params).stream().findFirst();
    }

    public static <T> Optional<T> queryOne(Connection c, String sql, RowMapper<T> mapper, Object... params) {
        return query(c, sql, mapper, params).stream().findFirst();
    }

    public static int update(String sql, Object... params) {
        try (Connection c = open()) {
            return update(c, sql, params);
        } catch (SQLException e) {
            throw new AppException("Erro ao gravar no banco: " + e.getMessage(), e);
        }
    }

    public static int update(Connection c, String sql, Object... params) {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            setParams(ps, params);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new AppException("Erro ao gravar no banco: " + e.getMessage(), e);
        }
    }

    public static long insert(String sql, Object... params) {
        try (Connection c = open()) {
            return insert(c, sql, params);
        } catch (SQLException e) {
            throw new AppException("Erro ao gravar no banco: " + e.getMessage(), e);
        }
    }

    public static long insert(Connection c, String sql, Object... params) {
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            setParams(ps, params);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getLong(1) : 0L;
            }
        } catch (SQLException e) {
            throw new AppException("Erro ao gravar no banco: " + e.getMessage(), e);
        }
    }

    public static <T> T transaction(Transaction<T> work) {
        try (Connection c = open()) {
            boolean original = c.getAutoCommit();
            c.setAutoCommit(false);
            try {
                T result = work.run(c);
                c.commit();
                return result;
            } catch (Exception e) {
                c.rollback();
                if (e instanceof AppException) {
                    throw (AppException) e;
                }
                throw new AppException("Falha na transação: " + e.getMessage(), e);
            } finally {
                c.setAutoCommit(original);
            }
        } catch (SQLException e) {
            throw new AppException("Erro na transação: " + e.getMessage(), e);
        }
    }

    @FunctionalInterface
    public interface Transaction<T> {
        T run(Connection connection) throws Exception;
    }

    private static void setParams(PreparedStatement ps, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            Object value = params[i];
            if (value instanceof Enum<?>) {
                ps.setString(i + 1, ((Enum<?>) value).name());
            } else if (value instanceof LocalDate) {
                ps.setDate(i + 1, java.sql.Date.valueOf((LocalDate) value));
            } else if (value instanceof LocalDateTime) {
                ps.setTimestamp(i + 1, Timestamp.valueOf((LocalDateTime) value));
            } else if (value instanceof java.util.Date) {
                ps.setTimestamp(i + 1, new Timestamp(((java.util.Date) value).getTime()));
            } else {
                ps.setObject(i + 1, value);
            }
        }
    }
}
