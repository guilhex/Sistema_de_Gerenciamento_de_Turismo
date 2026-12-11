package br.edu.turismo.repository;

import br.edu.turismo.model.Reservation;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository {
    Reservation create(Reservation reservation) throws IOException;
    List<Reservation> findByUserId(int userId) throws IOException;
    List<Reservation> findAll() throws IOException;
    Optional<Reservation> findById(int id) throws IOException;
    void delete(int id) throws IOException;
    Reservation confirm(int id) throws IOException;
}
