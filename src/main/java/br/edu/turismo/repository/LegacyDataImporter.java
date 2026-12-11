package br.edu.turismo.repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class LegacyDataImporter {
    private LegacyDataImporter() { }

    public static void importIfNeeded(Path legacyRoot, H2Database database,
                                      H2UserRepository users, H2ReservationRepository reservations) throws IOException {
        Path oldUsers = legacyRoot.resolve("cadastro");
        Path oldReservations = legacyRoot.resolve("reservas");
        if (Files.isDirectory(oldUsers) && users.findAll().isEmpty()) {
            var source = new FileUserRepository(oldUsers);
            for (var user : source.findAll()) users.importLegacy(user);
            try { database.synchronizeIdentity("users", readNextId(legacyRoot.resolve(".."), "id.txt")); }
            catch (java.sql.SQLException exception) { throw new IOException("Não foi possível ajustar a sequência de usuários.", exception); }
        }
        if (Files.isDirectory(oldReservations) && reservations.findAll().isEmpty()) {
            var source = new FileReservationRepository(oldReservations);
            for (var reservation : source.findAll()) reservations.importLegacy(reservation);
            try { database.synchronizeIdentity("reservations", readNextId(legacyRoot.resolve(".."), "idR.txt")); }
            catch (java.sql.SQLException exception) { throw new IOException("Não foi possível ajustar a sequência de reservas.", exception); }
        }
    }

    private static int readNextId(Path directory, String filename) {
        Path file = directory.resolve(filename).normalize();
        if (!Files.isRegularFile(file)) return 1;
        try { return Math.max(1, Integer.parseInt(Files.readString(file).trim())); }
        catch (IOException | NumberFormatException ignored) { return 1; }
    }
}
