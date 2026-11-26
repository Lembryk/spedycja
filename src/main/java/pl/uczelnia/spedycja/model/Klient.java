package pl.uczelnia.spedycja.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Klient {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nazwaFirmy;
    private String nip;
    private String email;

    public Klient() {
    }

    public Klient(Long id, String nazwaFirmy, String nip, String email) {
        this.id = id;
        this.nazwaFirmy = nazwaFirmy;
        this.nip = nip;
        this.email = email;
    }

    @Override
    public String toString() {
        return "Klient{" +
                "id=" + id +
                ", nazwaFirmy='" + nazwaFirmy + '\'' +
                ", nip='" + nip + '\'' +
                ", email='" + email + '\'' +
                '}';
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNazwaFirmy() {
        return nazwaFirmy;
    }

    public void setNazwaFirmy(String nazwaFirmy) {
        this.nazwaFirmy = nazwaFirmy;
    }

    public String getNip() {
        return nip;
    }

    public void setNip(String nip) {
        this.nip = nip;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    //todo tworzenie klienta wyszukiwanie klienta po mailu, po nipe, po id
}