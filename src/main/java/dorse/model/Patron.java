package dorse.model;

/** Sipariş açan, teslim eden ve rapor alan atölye sahibi. İstasyonlarda iş yapmaz. */
public class Patron extends Calisan {
    public Patron(String ad, String sicilNo, String sifre) {
        super(ad, sicilNo, sifre);
    }

    @Override
    public boolean yetkiliMi(Istasyon istasyon) {
        return false;
    }

    @Override
    public String rolAdi() { return "Patron"; }
}
