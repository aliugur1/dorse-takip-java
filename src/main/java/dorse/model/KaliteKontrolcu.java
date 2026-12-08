package dorse.model;

/** Son kontrolü yapan ve sonucu (HataTuru) giren çalışan. */
public class KaliteKontrolcu extends Calisan {
    public KaliteKontrolcu(String ad, String sicilNo, String sifre) {
        super(ad, sicilNo, sifre);
    }

    @Override
    public boolean yetkiliMi(Istasyon istasyon) {
        return istasyon != null && istasyon.getSorumlu().equals(Atolye.SON_KONTROL);
    }

    @Override
    public String rolAdi() { return "Kalite kontrolcü"; }
}
