package dorse.durum;

import dorse.model.Atolye;
import dorse.model.Dorse;

public class KaynaktaDurumu extends IstasyonDurumu {
    @Override public String ad() { return "Kaynakta"; }
    @Override public String istasyonAdi() { return Atolye.KAYNAK; }

    /** işBitti / süreyi kaydet, müşteriye bildir */
    @Override
    public DorseDurumu isBitti(Dorse d) {
        d.sureyiKaydet();
        d.musteriyeBildir("Kaynak bitti, dorseniz kumlamada.");
        return new KumlamadaDurumu();
    }
}
