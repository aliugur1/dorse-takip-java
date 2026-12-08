package dorse.durum;

import dorse.model.Atolye;
import dorse.model.Dorse;

public class KumlamadaDurumu extends IstasyonDurumu {
    @Override public String ad() { return "Kumlamada"; }
    @Override public String istasyonAdi() { return Atolye.KUMLAMA; }

    /** işBitti / süreyi kaydet, müşteriye bildir */
    @Override
    public DorseDurumu isBitti(Dorse d) {
        d.sureyiKaydet();
        d.musteriyeBildir("Kumlama bitti, dorseniz boyada.");
        return new BoyadaDurumu();
    }
}
