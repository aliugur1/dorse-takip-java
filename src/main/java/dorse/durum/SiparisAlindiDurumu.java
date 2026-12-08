package dorse.durum;

import dorse.model.Atolye;
import dorse.model.Calisan;
import dorse.model.Dorse;

public class SiparisAlindiDurumu extends DorseDurumu {
    @Override public String ad() { return "Sipariş Alındı"; }
    @Override public String istasyonAdi() { return Atolye.PRES_LAZER; }

    /** işeBaşlandı / başlangıç saatini kaydet */
    @Override
    public DorseDurumu iseBaslandi(Dorse d, Calisan yapan) {
        d.isKaydiAc(Atolye.PRES_LAZER, yapan);
        return new PresLazerdeDurumu();
    }
}
