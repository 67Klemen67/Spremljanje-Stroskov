package si.um.feri.stroski.models;

public class MesecnaPoraba {

    private final String mesec;
    private final double skupniZnesek;
    private final Double spremembaZnesek;
    private final Double spremembaOdstotek;

    public MesecnaPoraba(String mesec, double skupniZnesek, Double spremembaZnesek, Double spremembaOdstotek) {
        this.mesec = mesec;
        this.skupniZnesek = skupniZnesek;
        this.spremembaZnesek = spremembaZnesek;
        this.spremembaOdstotek = spremembaOdstotek;
    }

    public String getMesec() {
        return mesec;
    }

    public double getSkupniZnesek() {
        return skupniZnesek;
    }

    public Double getSpremembaZnesek() {
        return spremembaZnesek;
    }

    public Double getSpremembaOdstotek() {
        return spremembaOdstotek;
    }
}