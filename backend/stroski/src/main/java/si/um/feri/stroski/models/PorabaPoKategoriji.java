package si.um.feri.stroski.models;

public class PorabaPoKategoriji {

    private final String kategorija;
    private final double skupniZnesek;
    private final double delez;

    public PorabaPoKategoriji(String kategorija, double skupniZnesek, double delez) {
        this.kategorija = kategorija;
        this.skupniZnesek = skupniZnesek;
        this.delez = delez;
    }

    public String getKategorija() {
        return kategorija;
    }

    public double getSkupniZnesek() {
        return skupniZnesek;
    }

    public double getDelez() {
        return delez;
    }
}