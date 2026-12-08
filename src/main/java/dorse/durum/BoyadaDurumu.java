package dorse.durum;

import dorse.model.Atolye;
import dorse.model.Calisan;
import dorse.model.Dorse;
import dorse.model.GecersizIslemHatasi;
import dorse.model.HataTuru;

public class BoyadaDurumu extends IstasyonDurumu {
    @Override public String ad() { return "Boyada"; }
    @Override public String istasyonAdi() { return Atolye.BOYA; }

    /**
     * işBitti [montaj işi var] / süreyi kaydet, müşteriye bildir  -> Montajda
     * işBitti [montaj işi yok] / süreyi kaydet, kontrolcüye bildir -> Son Kontrolde
     */
    @Override
    public DorseDurumu isBitti(Dorse d) {
        d.sureyiKaydet();
        if (d.montajIsiVarMi()) {
            d.musteriyeBildir("Boya bitti, dorseniz montajda.");
            return new MontajdaDurumu();
        }
        d.atolyeyeBildir("Kontrolcü", "boya rötuşu bitti, son kontrole hazır.");
        return new SonKontroldeDurumu();
    }

    /** hataBildirildi [kaynak hatası] / hatayı kaydet, kaynakçıya bildir -> Kaynak Tamirinde */
    @Override
    public DorseDurumu hataBildirildi(Dorse d, HataTuru tur, String aciklama, Calisan bildiren) {
        if (tur != HataTuru.KAYNAK) {
            throw new GecersizIslemHatasi("Boyacı yalnızca kaynak hatası bildirebilir.");
        }
        if (d.acikIsVarMi()) {
            throw new GecersizIslemHatasi(d.getSiparisNo() + ": boyamaya başlandıktan sonra kaynak hatası bildirilemez.");
        }
        d.hatayiKaydet(tur, aciklama, bildiren);
        d.atolyeyeBildir("Kaynakçı", "kaynak hatası: " + aciklama);
        return new KaynakTamirindeDurumu();
    }
}
