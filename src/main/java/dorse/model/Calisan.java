package dorse.model;

/** Atölye çalışanlarının ortak üst sınıfı. Doğrudan nesnesi oluşturulmaz. */
public abstract class Calisan {
    private final String ad;
    private final String sicilNo;
    private final String sifre;

    protected Calisan(String ad, String sicilNo, String sifre) {
        this.ad = ad;
        this.sicilNo = sicilNo;
        this.sifre = sifre;
    }

    public boolean sifreDogruMu(String girilen) {
        return sifre.equals(girilen);
    }

    /** Çalışan bu istasyondaki işi yapabilir mi? İş listesi ve yetki kontrolü bunu kullanır. */
    public abstract boolean yetkiliMi(Istasyon istasyon);

    public abstract String rolAdi();

    public String getAd() { return ad; }
    public String getSicilNo() { return sicilNo; }
}
