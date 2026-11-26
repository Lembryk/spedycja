package pl.uczelnia.spedycja.service;

import org.springframework.stereotype.Service;
import pl.uczelnia.spedycja.model.Klient;
import pl.uczelnia.spedycja.model.Zlecenie;
import pl.uczelnia.spedycja.repository.KlientRepository;
import pl.uczelnia.spedycja.repository.ZlecenieRepository;

import java.time.LocalDate;

@Service
public class ZlecenieService {

    private final ZlecenieRepository zlecenieRepository;
    private final KlientRepository klientRepository;

    public ZlecenieService(ZlecenieRepository zlecenieRepository, KlientRepository klientRepository) {
        this.zlecenieRepository = zlecenieRepository;
        this.klientRepository = klientRepository;
    }

    public Zlecenie utworzZlecenie(String nip, Double cena) {
        Klient znalezionyKlient = klientRepository.findByNip(nip);
        if (znalezionyKlient == null) {
            throw new IllegalArgumentException("Nie ma takiego klienta");
        }
        Zlecenie noweZlecenie = new Zlecenie();
        noweZlecenie.setCena(cena);
        noweZlecenie.setKlient(znalezionyKlient);
        noweZlecenie.setDataPrzyjecia(LocalDate.now());
        return zlecenieRepository.save(noweZlecenie);
    }
}

