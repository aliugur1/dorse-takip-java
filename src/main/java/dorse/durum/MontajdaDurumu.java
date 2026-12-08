package dorse.durum;

import dorse.model.Atolye;
import dorse.model.Dorse;

public class MontajdaDurumu extends IstasyonDurumu {
    @Override public String ad() { return "Montajda"; }
    @Override public String istasyonAdi() { return Atolye.MONTAJ; }

    /** işBitti / süreyi kaydet, kontrolcüye bildir */
    @Override
    public DorseDurumu isBitti(Dorse d) {
        d.sureyiKaydet();
        d.montajIsiniKapat();
        d.atolyeyeBildir("Kontrolcü", "montaj bitti, son kontrole hazır.");
        return new SonKontroldeDurumu();
    }
}
