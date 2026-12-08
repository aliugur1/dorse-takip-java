package dorse.model;

/** Presçi, kaynakçı, kumlamacı, boyacı ve montajcı; hangisi olduğu uzmanlik ile belirlenir. */
public class Usta extends Calisan {
    private final String uzmanlik;

    public Usta(String ad, String sicilNo, String sifre, String uzmanlik) {
        super(ad, sicilNo, sifre);
        this.uzmanlik = uzmanlik;
    }

    @Override
    public boolean yetkiliMi(Istasyon istasyon) {
        return istasyon != null && istasyon.getSorumlu().equals(uzmanlik);
    }

    @Override
    public String rolAdi() { return uzmanlik + " ustası"; }

    public String getUzmanlik() { return uzmanlik; }
}
