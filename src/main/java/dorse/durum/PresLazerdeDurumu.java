package dorse.durum;

import dorse.model.Atolye;
import dorse.model.Dorse;

public class PresLazerdeDurumu extends IstasyonDurumu {
    @Override public String ad() { return "Pres-Lazerde"; }
    @Override public String istasyonAdi() { return Atolye.PRES_LAZER; }

    /** işBitti / süreyi kaydet, müşteriye bildir */
    @Override
    public DorseDurumu isBitti(Dorse d) {
        d.sureyiKaydet();
        d.musteriyeBildir("Pres-lazer bitti, dorseniz kaynakta.");
        return new KaynaktaDurumu();
    }
}
