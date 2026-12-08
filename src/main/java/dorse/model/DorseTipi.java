package dorse.model;

/** Atölyede üretilen dorse tipleri ve her tip için izin verilen ölçü aralıkları. */
public enum DorseTipi {
    DAMPERLI("Damperli", 2, 3, 7.0, 10.0),
    LOWBED("Lowbed", 3, 4, 10.0, 14.0),
    TENTELI("Tenteli", 2, 3, 12.0, 13.6);

    private final String ad;
    private final int enAzDingil;
    private final int enCokDingil;
    private final double enKisaKasaM;
    private final double enUzunKasaM;

    DorseTipi(String ad, int enAzDingil, int enCokDingil, double enKisaKasaM, double enUzunKasaM) {
        this.ad = ad;
        this.enAzDingil = enAzDingil;
        this.enCokDingil = enCokDingil;
        this.enKisaKasaM = enKisaKasaM;
        this.enUzunKasaM = enUzunKasaM;
    }

    public String getAd() { return ad; }
    public int getEnAzDingil() { return enAzDingil; }
    public int getEnCokDingil() { return enCokDingil; }
    public double getEnKisaKasaM() { return enKisaKasaM; }
    public double getEnUzunKasaM() { return enUzunKasaM; }
}
