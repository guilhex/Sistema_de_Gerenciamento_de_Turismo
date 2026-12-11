package br.edu.turismo.repository;

import br.edu.turismo.model.Reservation;
import br.edu.turismo.model.Reservation.PackageType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class H2PersistenceTest {
    @TempDir Path temporaryDirectory;

    @Test
    void persistsUsersAndReservationsAcrossRepositoryInstances() throws Exception {
        Path databasePath = temporaryDirectory.resolve("turismo");
        var database = new H2Database(databasePath);
        var users = new H2UserRepository(database);
        var reservations = new H2ReservationRepository(database);
        var user = users.create("visitante@exemplo.com", "pbkdf2$legacy-hash");
        var reservation = reservations.create(new Reservation(0, user.id(), "Visitante", "Contato", 2, 0,
                PackageType.HALF, false));

        var reopenedDatabase = new H2Database(databasePath);

        assertEquals(user, new H2UserRepository(reopenedDatabase).findById(user.id()).orElseThrow());
        assertEquals(reservation, new H2ReservationRepository(reopenedDatabase).findById(reservation.id()).orElseThrow());
    }
}
