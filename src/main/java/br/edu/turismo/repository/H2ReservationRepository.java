package br.edu.turismo.repository;

import br.edu.turismo.model.Reservation;
import br.edu.turismo.model.Reservation.PackageType;

import java.io.IOException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class H2ReservationRepository implements ReservationRepository {
    private final H2Database database;
    public H2ReservationRepository(H2Database database) { this.database = database; }

    @Override
    public Reservation create(Reservation reservation) throws IOException {
        String sql = "INSERT INTO reservations(user_id, name, contact, adults, children, package_code, confirmed) VALUES (?, ?, ?, ?, ?, ?, FALSE)";
        try (var connection = database.connect(); var statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, reservation.userId());
            statement.setString(2, reservation.name());
            statement.setString(3, reservation.contact());
            statement.setInt(4, reservation.adults());
            statement.setInt(5, reservation.children());
            statement.setInt(6, reservation.packageType() == PackageType.FULL ? 1 : 2);
            statement.executeUpdate();
            try (var keys = statement.getGeneratedKeys()) {
                if (!keys.next()) throw new java.sql.SQLException("O banco não retornou o ID da reserva.");
                return new Reservation(keys.getInt(1), reservation.userId(), reservation.name(), reservation.contact(),
                        reservation.adults(), reservation.children(), reservation.packageType(), false);
            }
        } catch (java.sql.SQLException exception) { throw new IOException("Não foi possível salvar a reserva.", exception); }
    }

    public void importLegacy(Reservation reservation) throws IOException {
        String sql = "MERGE INTO reservations(id, user_id, name, contact, adults, children, package_code, confirmed) KEY(id) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (var connection = database.connect(); var statement = connection.prepareStatement(sql)) {
            statement.setInt(1, reservation.id());
            statement.setInt(2, reservation.userId());
            statement.setString(3, reservation.name());
            statement.setString(4, reservation.contact());
            statement.setInt(5, reservation.adults());
            statement.setInt(6, reservation.children());
            statement.setInt(7, reservation.packageType() == PackageType.FULL ? 1 : 2);
            statement.setBoolean(8, reservation.confirmed());
            statement.executeUpdate();
        } catch (java.sql.SQLException exception) { throw new IOException("Não foi possível importar uma reserva antiga.", exception); }
    }

    @Override public List<Reservation> findByUserId(int userId) throws IOException {
        return query("SELECT * FROM reservations WHERE user_id = ? ORDER BY id", userId);
    }

    @Override public List<Reservation> findAll() throws IOException { return query("SELECT * FROM reservations ORDER BY id", null); }

    private List<Reservation> query(String sql, Integer userId) throws IOException {
        List<Reservation> reservations = new ArrayList<>();
        try (var connection = database.connect(); var statement = connection.prepareStatement(sql)) {
            if (userId != null) statement.setInt(1, userId);
            try (var result = statement.executeQuery()) {
                while (result.next()) reservations.add(read(result));
            }
            return reservations;
        } catch (java.sql.SQLException exception) { throw new IOException("Não foi possível consultar reservas.", exception); }
    }

    @Override public Optional<Reservation> findById(int id) throws IOException {
        try (var connection = database.connect(); var statement = connection.prepareStatement("SELECT * FROM reservations WHERE id = ?")) {
            statement.setInt(1, id);
            try (var result = statement.executeQuery()) { return result.next() ? Optional.of(read(result)) : Optional.empty(); }
        } catch (java.sql.SQLException exception) { throw new IOException("Não foi possível consultar a reserva.", exception); }
    }

    @Override public void delete(int id) throws IOException {
        try (var connection = database.connect(); var statement = connection.prepareStatement("DELETE FROM reservations WHERE id = ?")) {
            statement.setInt(1, id);
            if (statement.executeUpdate() == 0) throw new IOException("Reserva não encontrada.");
        } catch (java.sql.SQLException exception) { throw new IOException("Não foi possível excluir a reserva.", exception); }
    }

    @Override public Reservation confirm(int id) throws IOException {
        try (var connection = database.connect(); var statement = connection.prepareStatement("UPDATE reservations SET confirmed = TRUE WHERE id = ?")) {
            if (updateConfirmation(statement, id) == 0) throw new IOException("Reserva não encontrada.");
            return findById(id).orElseThrow(() -> new IOException("Reserva não encontrada."));
        } catch (java.sql.SQLException exception) { throw new IOException("Não foi possível confirmar a reserva.", exception); }
    }

    private static int updateConfirmation(java.sql.PreparedStatement statement, int id) throws java.sql.SQLException {
        statement.setInt(1, id);
        return statement.executeUpdate();
    }

    private static Reservation read(java.sql.ResultSet result) throws java.sql.SQLException {
        return new Reservation(result.getInt("id"), result.getInt("user_id"), result.getString("name"),
                result.getString("contact"), result.getInt("adults"), result.getInt("children"),
                PackageType.fromCode(result.getInt("package_code")), result.getBoolean("confirmed"));
    }
}
