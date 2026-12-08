package dorse.model;

/** Dorse sipariş eden firma veya kişi. Sisteme giriş yapmaz; dorsesini takip koduyla izler. */
public class Musteri {
    private final String ad;
    private final String telefon;
    private final String eposta;

    public Musteri(String ad, String telefon, String eposta) {
        this.ad = ad;
        this.telefon = telefon;
        this.eposta = eposta;
    }

    public String getAd() { return ad; }
    public String getTelefon() { return telefon; }
    public String getEposta() { return eposta; }
}
