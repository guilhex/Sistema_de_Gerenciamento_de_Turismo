package br.edu.turismo.repository;

import br.edu.turismo.model.Reservation;
import br.edu.turismo.model.Reservation.PackageType;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Properties;

public final class FileReservationRepository implements ReservationRepository {
    private final Path directory;

    public FileReservationRepository(Path directory) throws IOException {
        this.directory = directory;
        Files.createDirectories(directory);
    }

    @Override
    public Reservation create(Reservation reservation) throws IOException {
        int nextId = findAll().stream().mapToInt(Reservation::id).max().orElse(-1) + 1;
        Reservation saved = new Reservation(nextId, reservation.userId(), reservation.name(), reservation.contact(),
                reservation.adults(), reservation.children(), reservation.packageType(), false);
        save(saved);
        return saved;
    }

    @Override
    public List<Reservation> findByUserId(int userId) throws IOException {
        return findAll().stream().filter(reservation -> reservation.userId() == userId).toList();
    }

    @Override
    public List<Reservation> findAll() throws IOException {
        List<Reservation> reservations = new ArrayList<>();
        try (var paths = Files.list(directory)) {
            for (Path file : paths.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().endsWith(".txt"))
                    .sorted(Comparator.comparing(path -> path.getFileName().toString())).toList()) {
                try { reservations.add(read(file)); }
                catch (RuntimeException exception) {
                    throw new IOException("Reserva inválida no arquivo " + file.getFileName(), exception);
                }
            }
        }
        return reservations;
    }

    @Override
    public Optional<Reservation> findById(int id) throws IOException {
        return findAll().stream().filter(reservation -> reservation.id() == id).findFirst();
    }

    @Override
    public void delete(int id) throws IOException {
        Reservation reservation = findById(id).orElseThrow(() -> new IOException("Reserva não encontrada."));
        if (!Files.deleteIfExists(fileFor(reservation))) throw new IOException("Não foi possível excluir a reserva.");
    }

    @Override
    public Reservation confirm(int id) throws IOException {
        Reservation reservation = findById(id).orElseThrow(() -> new IOException("Reserva não encontrada."));
        Reservation confirmed = new Reservation(reservation.id(), reservation.userId(), reservation.name(),
                reservation.contact(), reservation.adults(), reservation.children(), reservation.packageType(), true);
        save(confirmed);
        return confirmed;
    }

    private Reservation read(Path file) throws IOException {
        Properties properties = new Properties();
        try (var reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) { properties.load(reader); }
        String id = value(properties, "id", "Id da Reserva: ");
        String userId = value(properties, "userId", "Id do Usuario: ");
        String name = value(properties, "name", "Nome: ");
        String contact = value(properties, "contact", "Contato: ");
        String adults = value(properties, "adults", "Quantidade de Adultos: ");
        String children = value(properties, "children", "Quantidade de Crianças: ");
        String packageCode = value(properties, "package", "Pacote escolhido: ");
        String confirmed = value(properties, "confirmed", "Confirmada: ");
        if (id == null) id = reservationIdFromFilename(file);
        if (id == null || userId == null || name == null || contact == null || adults == null
                || children == null || packageCode == null) throw new IOException("Campos ausentes.");
        int code = packageCode.matches("[12]") ? Integer.parseInt(packageCode)
                : (packageCode.toLowerCase().contains("meio") ? 2 : 1);
        return new Reservation(Integer.parseInt(id), Integer.parseInt(userId), name, contact,
                Integer.parseInt(adults), Integer.parseInt(children), PackageType.fromCode(code),
                "Sim".equalsIgnoreCase(confirmed) || "true".equalsIgnoreCase(confirmed));
    }

    private static String value(Properties properties, String key, String legacyPrefix) {
        String value = properties.getProperty(key);
        if (value != null) return value;
        String legacyKey = legacyPrefix.substring(0, legacyPrefix.length() - 2);
        value = properties.getProperty(legacyKey);
        if (value != null) return value;
        return properties.stringPropertyNames().stream().filter(name -> name.startsWith(legacyPrefix))
                .map(name -> name.substring(legacyPrefix.length())).findFirst().orElse(null);
    }

    private static String reservationIdFromFilename(Path file) {
        String name = file.getFileName().toString();
        int underscore = name.lastIndexOf('_');
        int dot = name.lastIndexOf('.');
        return underscore >= 0 && dot > underscore ? name.substring(underscore + 1, dot) : null;
    }

    private Path fileFor(Reservation reservation) {
        return directory.resolve(reservation.userId() + "_" + reservation.id() + ".txt");
    }

    private void save(Reservation reservation) throws IOException {
        Properties properties = new Properties();
        properties.setProperty("id", Integer.toString(reservation.id()));
        properties.setProperty("userId", Integer.toString(reservation.userId()));
        properties.setProperty("name", reservation.name());
        properties.setProperty("contact", reservation.contact());
        properties.setProperty("adults", Integer.toString(reservation.adults()));
        properties.setProperty("children", Integer.toString(reservation.children()));
        properties.setProperty("package", reservation.packageType() == PackageType.FULL ? "1" : "2");
        properties.setProperty("confirmed", Boolean.toString(reservation.confirmed()));
        PropertyFiles.storeAtomically(fileFor(reservation), properties, "Reserva turística");
    }
}
