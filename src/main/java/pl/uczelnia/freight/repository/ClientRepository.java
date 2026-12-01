package pl.uczelnia.freight.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.uczelnia.freight.model.Client;

@Repository
public interface ClientRepository extends JpaRepository<Client, Long> {
    Client findByNip(String nip);
}
