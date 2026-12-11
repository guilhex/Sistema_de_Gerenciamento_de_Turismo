package br.edu.turismo;

import br.edu.turismo.cli.ConsoleApp;
import br.edu.turismo.repository.H2Database;
import br.edu.turismo.repository.H2UserRepository;
import br.edu.turismo.repository.H2ReservationRepository;
import br.edu.turismo.repository.LegacyDataImporter;
import br.edu.turismo.security.PasswordHasher;
import br.edu.turismo.service.TourismService;

import java.nio.file.Path;
import java.util.Scanner;

public final class Main {
    private Main() { }

    public static void main(String[] args) {
        Path databaseFile = args.length > 0 ? Path.of(args[0]).resolve("turismo") : Path.of("data", "turismo");
        try (Scanner input = new Scanner(System.in)) {
            var database = new H2Database(databaseFile);
            var users = new H2UserRepository(database);
            var reservations = new H2ReservationRepository(database);
            LegacyDataImporter.importIfNeeded(Path.of("clientes"), database, users, reservations);
            var service = new TourismService(users, reservations, new PasswordHasher());
            new ConsoleApp(input, service, System.getenv("TURISMO_ADMIN_PASSWORD")).run();
        } catch (Exception exception) {
            System.err.println("Não foi possível iniciar o sistema: " + exception.getMessage());
        }
    }
}
