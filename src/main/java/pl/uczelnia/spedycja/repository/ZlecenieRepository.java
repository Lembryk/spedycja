package pl.uczelnia.spedycja.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.uczelnia.spedycja.model.Klient;
import pl.uczelnia.spedycja.model.Zlecenie;

import java.util.List;

@Repository
public interface ZlecenieRepository extends JpaRepository<Zlecenie, Long> {
    List<Zlecenie> findByKlient(Klient klient);
}
