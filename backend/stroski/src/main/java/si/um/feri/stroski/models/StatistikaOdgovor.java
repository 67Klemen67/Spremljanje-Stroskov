package si.um.feri.stroski.models;

import java.time.LocalDate;
import java.util.List;

public class StatistikaOdgovor {

    private final LocalDate zacetek;
    private final LocalDate konec;
    private final double skupnaPoraba;
    private final double povprecnaMesecnaPoraba;
    private final PorabaPoKategoriji najvecjaKategorija;
    private final List<PorabaPoKategoriji> porabaPoKategorijah;
    private final List<MesecnaPoraba> mesecnaPoraba;

    public StatistikaOdgovor(
            LocalDate zacetek,
            LocalDate konec,
            double skupnaPoraba,
            double povprecnaMesecnaPoraba,
            PorabaPoKategoriji najvecjaKategorija,
            List<PorabaPoKategoriji> porabaPoKategorijah,
            List<MesecnaPoraba> mesecnaPoraba) {
        this.zacetek = zacetek;
        this.konec = konec;
        this.skupnaPoraba = skupnaPoraba;
        this.povprecnaMesecnaPoraba = povprecnaMesecnaPoraba;
        this.najvecjaKategorija = najvecjaKategorija;
        this.porabaPoKategorijah = porabaPoKategorijah;
        this.mesecnaPoraba = mesecnaPoraba;
    }

    public LocalDate getZacetek() {
        return zacetek;
    }

    public LocalDate getKonec() {
        return konec;
    }

    public double getSkupnaPoraba() {
        return skupnaPoraba;
    }

    public double getPovprecnaMesecnaPoraba() {
        return povprecnaMesecnaPoraba;
    }

    public PorabaPoKategoriji getNajvecjaKategorija() {
        return najvecjaKategorija;
    }

    public List<PorabaPoKategoriji> getPorabaPoKategorijah() {
        return porabaPoKategorijah;
    }

    public List<MesecnaPoraba> getMesecnaPoraba() {
        return mesecnaPoraba;
    }
}
