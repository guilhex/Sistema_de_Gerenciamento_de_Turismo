package br.edu.turismo.service;

import br.edu.turismo.repository.FileReservationRepository;
import br.edu.turismo.repository.FileUserRepository;
import br.edu.turismo.security.PasswordHasher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class TourismServiceTest {
    @TempDir Path temporaryDirectory;
    private FileUserRepository users;
    private TourismService service;

    @BeforeEach
    void setUp() throws Exception {
        users = new FileUserRepository(temporaryDirectory.resolve("users"));
        service = new TourismService(users,
                new FileReservationRepository(temporaryDirectory.resolve("reservations")), new PasswordHasher());
    }

    @Test
    void registersUniqueUsersAndAuthenticatesWithoutCaseSensitiveEmail() throws Exception {
        var user = service.register("Pessoa@Exemplo.com", "senha segura 123");

        assertEquals("pessoa@exemplo.com", user.email());
        assertTrue(user.passwordHash().startsWith("pbkdf2$"));
        assertTrue(service.login("PESSOA@EXEMPLO.COM", "senha segura 123").isPresent());
        assertTrue(service.login("pessoa@exemplo.com", "senha incorreta").isEmpty());
        assertThrows(IllegalArgumentException.class,
                () -> service.register("pessoa@exemplo.com", "outra senha 123"));
    }

    @Test
    void upgradesLegacyPlainTextPasswordAfterSuccessfulLogin() throws Exception {
        Files.writeString(temporaryDirectory.resolve("users/7.txt"),
                "|--------------------|\nId do Usuario: 7\nEmail do Usuario: legado@exemplo.com\nSenha do Usuario: senha antiga\n");

        var loggedIn = service.login("legado@exemplo.com", "senha antiga");

        assertTrue(loggedIn.isPresent());
        assertTrue(users.findById(7).orElseThrow().passwordHash().startsWith("pbkdf2$"));
    }

    @Test
    void createsConfirmsAndRestrictsCancellationOfReservations() throws Exception {
        var user = service.register("visitante@exemplo.com", "senha segura 123");
        var reservation = service.createReservation(user.id(), "Visitante", "(38) 99999-9999", 2, 1, 1);
        service.cancelReservation(user.id(), reservation.id());
        assertTrue(service.reservationsFor(user.id()).isEmpty());

        var confirmedReservation = service.createReservation(user.id(), "Visitante", "(38) 99999-9999", 2, 1, 2);
        service.confirmReservation(confirmedReservation.id());

        assertTrue(service.reservationsFor(user.id()).get(0).confirmed());
        assertThrows(IllegalArgumentException.class,
                () -> service.cancelReservation(user.id(), confirmedReservation.id()));
    }
}
