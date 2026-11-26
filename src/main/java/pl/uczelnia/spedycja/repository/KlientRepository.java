package pl.uczelnia.spedycja.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.uczelnia.spedycja.model.Klient;

@Repository
public interface KlientRepository extends JpaRepository<Klient, Long> {
    Klient findByNip(String nip);
}
