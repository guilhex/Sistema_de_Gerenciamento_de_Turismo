package br.edu.turismo.repository;

import br.edu.turismo.model.User;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Properties;

public final class FileUserRepository implements UserRepository {
    private final Path directory;

    public FileUserRepository(Path directory) throws IOException {
        this.directory = directory;
        Files.createDirectories(directory);
    }

    @Override
    public User create(String email, String passwordHash) throws IOException {
        int nextId = findAll().stream().mapToInt(User::id).max().orElse(-1) + 1;
        User user = new User(nextId, email, passwordHash);
        save(user);
        return user;
    }

    @Override
    public Optional<User> findByEmail(String email) throws IOException {
        return findAll().stream().filter(user -> user.email().equalsIgnoreCase(email)).findFirst();
    }

    @Override
    public Optional<User> findById(int id) throws IOException {
        Path file = directory.resolve(id + ".txt");
        return Files.isRegularFile(file) ? Optional.of(read(file)) : Optional.empty();
    }

    @Override
    public List<User> findAll() throws IOException {
        List<User> users = new ArrayList<>();
        try (var paths = Files.list(directory)) {
            for (Path file : paths.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().endsWith(".txt"))
                    .sorted(Comparator.comparing(path -> path.getFileName().toString())).toList()) {
                try { users.add(read(file)); }
                catch (RuntimeException exception) {
                    throw new IOException("Cadastro inválido no arquivo " + file.getFileName(), exception);
                }
            }
        }
        return users;
    }

    @Override
    public void updatePasswordHash(int id, String passwordHash) throws IOException {
        User user = findById(id).orElseThrow(() -> new IOException("Usuário não encontrado."));
        save(new User(user.id(), user.email(), passwordHash));
    }

    private User read(Path file) throws IOException {
        Properties properties = new Properties();
        try (var reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            properties.load(reader);
        }
        String id = value(properties, "id", "Id do Usuario: ");
        String email = value(properties, "email", "Email do Usuario: ");
        String password = value(properties, "password", "Senha do Usuario: ");
        if (id == null || email == null || password == null) throw new IOException("Campos ausentes.");
        return new User(Integer.parseInt(id), email.trim(), password);
    }

    private static String value(Properties properties, String key, String legacyPrefix) {
        String value = properties.getProperty(key);
        if (value != null) return value;
        String legacyKey = legacyPrefix.substring(0, legacyPrefix.length() - 2);
        value = properties.getProperty(legacyKey);
        if (value != null) return value;
        return properties.stringPropertyNames().stream()
                .filter(name -> name.startsWith(legacyPrefix))
                .map(name -> name.substring(legacyPrefix.length())).findFirst().orElse(null);
    }

    private void save(User user) throws IOException {
        Properties properties = new Properties();
        properties.setProperty("id", Integer.toString(user.id()));
        properties.setProperty("email", user.email());
        properties.setProperty("password", user.passwordHash());
        PropertyFiles.storeAtomically(directory.resolve(user.id() + ".txt"), properties, "Cadastro de usuário");
    }
}
