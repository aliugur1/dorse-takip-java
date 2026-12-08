package dorse.model;

import java.util.ArrayList;
import java.util.List;

/** İstasyonları bir araya getiren atölye. Ustalara yapılan duyurular atölye panosuna yazılır. */
public class Atolye {
    public static final String PRES_LAZER = "Pres-Lazer";
    public static final String KAYNAK = "Kaynak";
    public static final String KUMLAMA = "Kumlama";
    public static final String BOYA = "Boya";
    public static final String MONTAJ = "Montaj";
    public static final String SON_KONTROL = "Son Kontrol";
    public static final String KAYNAK_TAMIRI = "Kaynak Tamiri";

    private final String ad;
    private final List<Istasyon> istasyonlar = new ArrayList<>();
    private final List<String> pano = new ArrayList<>();

    public Atolye(String ad) {
        this.ad = ad;
    }

    public void istasyonEkle(Istasyon i) {
        istasyonlar.add(i);
    }

    public Istasyon istasyon(String istasyonAdi) {
        for (Istasyon i : istasyonlar) {
            if (i.getAd().equals(istasyonAdi)) return i;
        }
        return null;
    }

    /** Atölye içi bildirim: "kaynakçıya bildir", "kontrolcüye bildir" eylemleri buraya düşer. */
    public void duyur(String alici, String mesaj) {
        String satir = "[Pano] " + alici + " <- " + mesaj;
        pano.add(satir);
        System.out.println(satir);
    }

    public String getAd() { return ad; }
    public List<Istasyon> getIstasyonlar() { return istasyonlar; }
    public List<String> getPano() { return pano; }
}
