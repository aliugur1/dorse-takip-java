package dorse.model;

/** Atölyedeki bir çalışma istasyonu. sorumlu: bu istasyonda çalışabilecek uzmanlık. */
public class Istasyon {
    private final String ad;
    private final int hedefSureGun;
    private final String sorumlu;

    public Istasyon(String ad, int hedefSureGun, String sorumlu) {
        this.ad = ad;
        this.hedefSureGun = hedefSureGun;
        this.sorumlu = sorumlu;
    }

    public String getAd() { return ad; }
    public int getHedefSureGun() { return hedefSureGun; }
    public String getSorumlu() { return sorumlu; }
}
