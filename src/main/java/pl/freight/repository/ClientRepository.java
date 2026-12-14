package pl.freight.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.freight.model.Client;

import java.util.Optional;

@Repository
public interface ClientRepository extends JpaRepository<Client, Long> {
    Client findByNip(String nip);

    Optional<Client> findByNip(String nip);
    Optional<Client> findByEmail(String email);
}
