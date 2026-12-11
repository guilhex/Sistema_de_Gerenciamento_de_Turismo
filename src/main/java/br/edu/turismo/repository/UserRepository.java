package br.edu.turismo.repository;

import br.edu.turismo.model.User;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

public interface UserRepository {
    User create(String email, String passwordHash) throws IOException;
    Optional<User> findByEmail(String email) throws IOException;
    Optional<User> findById(int id) throws IOException;
    List<User> findAll() throws IOException;
    void updatePasswordHash(int id, String passwordHash) throws IOException;
}
