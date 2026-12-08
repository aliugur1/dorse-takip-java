package dorse.durum;

import dorse.model.Atolye;
import dorse.model.Calisan;
import dorse.model.Dorse;
import dorse.model.HataTuru;

public class SonKontroldeDurumu extends IstasyonDurumu {
    @Override public String ad() { return "Son Kontrolde"; }
    @Override public String istasyonAdi() { return Atolye.SON_KONTROL; }

    /** kontrolTamamlandı [hata yok | kaynak hatası | boya hatası | montaj hatası] */
    @Override
    public DorseDurumu kontrolTamamlandi(Dorse d, HataTuru sonuc, String aciklama, Calisan kontrolcu) {
        d.sureyiKaydet();
        switch (sonuc) {
            case YOK:
                d.musteriyeBildir("Dorseniz hazır, teslim alabilirsiniz.");
                return new TeslimeHazirDurumu();
            case KAYNAK:
                d.hatayiKaydet(sonuc, aciklama, kontrolcu);
                d.atolyeyeBildir("Kaynakçı", "son kontrolde kaynak hatası: " + aciklama);
                return new KaynakTamirindeDurumu();
            case BOYA:
                d.hatayiKaydet(sonuc, aciklama, kontrolcu);
                d.atolyeyeBildir("Boyacı", "son kontrolde boya hatası: " + aciklama);
                return new BoyadaDurumu();
            default: // MONTAJ
                d.hatayiKaydet(sonuc, aciklama, kontrolcu);
                d.montajIsiniAc();
                d.atolyeyeBildir("Montajcı", "son kontrolde montaj hatası: " + aciklama);
                return new MontajdaDurumu();
        }
    }
}
