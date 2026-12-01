package si.um.feri.stroski.models;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.time.LocalDate;

@Entity
public class Proracun {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private double znesek;
    private LocalDate zacetekObdobja;
    private LocalDate konecObdobja;

    public Proracun() {
    }

    public Proracun(double znesek, LocalDate zacetekObdobja, LocalDate konecObdobja) {
        this.znesek = znesek;
        this.zacetekObdobja = zacetekObdobja;
        this.konecObdobja = konecObdobja;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public double getZnesek() {
        return znesek;
    }

    public void setZnesek(double znesek) {
        this.znesek = znesek;
    }

    public LocalDate getZacetekObdobja() {
        return zacetekObdobja;
    }

    public void setZacetekObdobja(LocalDate zacetekObdobja) {
        this.zacetekObdobja = zacetekObdobja;
    }

    public LocalDate getKonecObdobja() {
        return konecObdobja;
    }

    public void setKonecObdobja(LocalDate konecObdobja) {
        this.konecObdobja = konecObdobja;
    }
}