package br.edu.turismo.repository;

import br.edu.turismo.model.User;

import java.io.IOException;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public final class H2UserRepository implements UserRepository {
    private final H2Database database;
    public H2UserRepository(H2Database database) { this.database = database; }

    @Override
    public User create(String email, String passwordHash) throws IOException {
        try (var connection = database.connect();
             var statement = connection.prepareStatement("INSERT INTO users(email, password_hash) VALUES (?, ?)", Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, email);
            statement.setString(2, passwordHash);
            statement.executeUpdate();
            try (var keys = statement.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("O banco não retornou o ID do usuário.");
                return new User(keys.getInt(1), email, passwordHash);
            }
        } catch (SQLException exception) { throw new IOException("Não foi possível salvar o usuário.", exception); }
    }

    public void importLegacy(User user) throws IOException {
        try (var connection = database.connect();
             var statement = connection.prepareStatement("MERGE INTO users(id, email, password_hash) KEY(id) VALUES (?, ?, ?)")) {
            statement.setInt(1, user.id());
            statement.setString(2, user.email().toLowerCase(Locale.ROOT));
            statement.setString(3, user.passwordHash());
            statement.executeUpdate();
        } catch (SQLException exception) { throw new IOException("Não foi possível importar um cadastro antigo.", exception); }
    }

    @Override
    public Optional<User> findByEmail(String email) throws IOException {
        try (var connection = database.connect();
             var statement = connection.prepareStatement("SELECT id, email, password_hash FROM users WHERE LOWER(email) = LOWER(?)")) {
            statement.setString(1, email);
            try (var result = statement.executeQuery()) {
                return result.next() ? Optional.of(read(result)) : Optional.empty();
            }
        } catch (SQLException exception) { throw new IOException("Não foi possível consultar o usuário.", exception); }
    }

    @Override
    public Optional<User> findById(int id) throws IOException {
        try (var connection = database.connect();
             var statement = connection.prepareStatement("SELECT id, email, password_hash FROM users WHERE id = ?")) {
            statement.setInt(1, id);
            try (var result = statement.executeQuery()) { return result.next() ? Optional.of(read(result)) : Optional.empty(); }
        } catch (SQLException exception) { throw new IOException("Não foi possível consultar o usuário.", exception); }
    }

    @Override
    public List<User> findAll() throws IOException {
        List<User> users = new ArrayList<>();
        try (var connection = database.connect(); var statement = connection.createStatement();
             var result = statement.executeQuery("SELECT id, email, password_hash FROM users ORDER BY id")) {
            while (result.next()) users.add(read(result));
            return users;
        } catch (SQLException exception) { throw new IOException("Não foi possível listar usuários.", exception); }
    }

    @Override
    public void updatePasswordHash(int id, String passwordHash) throws IOException {
        try (var connection = database.connect();
             var statement = connection.prepareStatement("UPDATE users SET password_hash = ? WHERE id = ?")) {
            statement.setString(1, passwordHash);
            statement.setInt(2, id);
            if (statement.executeUpdate() == 0) throw new IOException("Usuário não encontrado.");
        } catch (SQLException exception) { throw new IOException("Não foi possível atualizar a senha.", exception); }
    }

    private static User read(java.sql.ResultSet result) throws SQLException {
        return new User(result.getInt("id"), result.getString("email"), result.getString("password_hash"));
    }
}
