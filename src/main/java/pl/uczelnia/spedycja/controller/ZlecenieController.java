package pl.uczelnia.spedycja.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pl.uczelnia.spedycja.model.Zlecenie;
import pl.uczelnia.spedycja.service.ZlecenieService;

@RestController
@RequestMapping("/zlecenia")
public class ZlecenieController {
    private final ZlecenieService zlecenieService;

    public ZlecenieController(ZlecenieService zlecenieService) {
        this.zlecenieService = zlecenieService;
    }
    @PostMapping
    public Zlecenie dodajZlecenie(@RequestParam String nip, @RequestParam Double cena){
        return zlecenieService.utworzZlecenie(nip, cena);
    }

    //todo endpoint do anulowania zleceń ale nie usuwanie
    //todo endpoint do wyszukiwania zleceń po id zlecenia
    //todo endpoint do wyszukiwania zleceń po id klienta (lista zleceń)
    //todo endpoint do wyszukiwania wszyskich zlecen
    //todo zrób dto
}
