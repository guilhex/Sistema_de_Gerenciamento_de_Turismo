package br.edu.turismo.service;

import br.edu.turismo.model.Reservation;
import br.edu.turismo.model.Reservation.PackageType;
import br.edu.turismo.model.User;
import br.edu.turismo.repository.ReservationRepository;
import br.edu.turismo.repository.UserRepository;
import br.edu.turismo.security.PasswordHasher;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public final class TourismService {
    private final UserRepository users;
    private final ReservationRepository reservations;
    private final PasswordHasher passwordHasher;

    public TourismService(UserRepository users, ReservationRepository reservations, PasswordHasher passwordHasher) {
        this.users = users;
        this.reservations = reservations;
        this.passwordHasher = passwordHasher;
    }

    public User register(String email, String password) throws IOException {
        String normalizedEmail = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        if (!normalizedEmail.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))
            throw new IllegalArgumentException("Informe um e-mail válido.");
        if (password == null || password.length() < 8)
            throw new IllegalArgumentException("A senha deve ter pelo menos 8 caracteres.");
        if (users.findByEmail(normalizedEmail).isPresent())
            throw new IllegalArgumentException("Este e-mail já está cadastrado.");
        return users.create(normalizedEmail, passwordHasher.hash(password));
    }

    public Optional<User> login(String email, String password) throws IOException {
        Optional<User> found = users.findByEmail(email == null ? "" : email.trim());
        if (found.isEmpty()) return Optional.empty();
        User user = found.get();
        boolean matches = passwordHasher.isHashed(user.passwordHash())
                ? passwordHasher.verify(password, user.passwordHash())
                : user.passwordHash().equals(password);
        if (!matches) return Optional.empty();
        if (!passwordHasher.isHashed(user.passwordHash())) {
            String upgradedHash = passwordHasher.hash(password);
            users.updatePasswordHash(user.id(), upgradedHash);
            user = new User(user.id(), user.email(), upgradedHash);
        }
        return Optional.of(user);
    }

    public Reservation createReservation(int userId, String name, String contact, int adults,
                                         int children, int packageCode) throws IOException {
        if (users.findById(userId).isEmpty()) throw new IllegalArgumentException("Usuário não encontrado.");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Informe o nome do responsável.");
        if (contact == null || contact.isBlank()) throw new IllegalArgumentException("Informe um contato.");
        if (adults < 1 || children < 0) throw new IllegalArgumentException("Informe ao menos um adulto e crianças em quantidade válida.");
        if (adults + children > 50) throw new IllegalArgumentException("Uma reserva pode incluir no máximo 50 visitantes.");
        return reservations.create(new Reservation(0, userId, name.trim(), contact.trim(), adults, children,
                PackageType.fromCode(packageCode), false));
    }

    public List<Reservation> reservationsFor(int userId) throws IOException { return reservations.findByUserId(userId); }
    public List<Reservation> allReservations() throws IOException { return reservations.findAll(); }

    public void cancelReservation(int userId, int reservationId) throws IOException {
        Reservation reservation = reservations.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("Reserva não encontrada."));
        if (reservation.userId() != userId) throw new IllegalArgumentException("Reserva não encontrada para este usuário.");
        if (reservation.confirmed()) throw new IllegalArgumentException("Uma reserva confirmada não pode ser cancelada pelo usuário.");
        reservations.delete(reservationId);
    }

    public Reservation confirmReservation(int reservationId) throws IOException {
        return reservations.confirm(reservationId);
    }
}
