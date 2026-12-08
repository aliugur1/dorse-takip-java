package dorse.durum;

import dorse.model.Atolye;
import dorse.model.Dorse;

public class KaynakTamirindeDurumu extends IstasyonDurumu {
    @Override public String ad() { return "Kaynak Tamirinde"; }
    @Override public String istasyonAdi() { return Atolye.KAYNAK_TAMIRI; }

    /** tamirBitti / tamir süresini kaydet, boyacıya bildir */
    @Override
    public DorseDurumu tamirBitti(Dorse d) {
        d.sureyiKaydet();
        d.atolyeyeBildir("Boyacı", "kaynak tamiri bitti, boyaya hazır.");
        return new BoyadaDurumu();
    }
}
