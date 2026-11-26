package pl.uczelnia.spedycja.model;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
public class Zlecenie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private java.time.LocalDate dataPrzyjecia;
    private Double cena;
    @ManyToOne
    private Klient klient;
    private LocalDate orderAcceptance;
    private LocalDate orderCompletion ;
    private boolean isActive;

    public Zlecenie() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Klient getKlient() {
        return klient;
    }

    public void setKlient(Klient klient) {
        this.klient = klient;
    }

    public Double getCena() {
        return cena;
    }

    public void setCena(Double cena) {
        this.cena = cena;
    }

    public LocalDate getDataPrzyjecia() {
        return dataPrzyjecia;
    }

    public void setDataPrzyjecia(LocalDate dataPrzyjecia) {
        this.dataPrzyjecia = dataPrzyjecia;
    }
}
