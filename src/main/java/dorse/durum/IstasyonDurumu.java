package dorse.durum;

import dorse.model.Calisan;
import dorse.model.Dorse;
import dorse.model.GecersizIslemHatasi;

/**
 * Dorsenin bir istasyonda bulunduğu durumların ortak üst sınıfı.
 * işeBaşlandı burada iç olaydır: durum değişmez, yalnızca iş kaydı açılır.
 */
public abstract class IstasyonDurumu extends DorseDurumu {

    @Override
    public abstract String istasyonAdi();

    @Override
    public DorseDurumu iseBaslandi(Dorse d, Calisan yapan) {
        if (d.acikIsVarMi()) {
            throw new GecersizIslemHatasi(d.getSiparisNo() + ": " + istasyonAdi() + " işi zaten başlamış.");
        }
        d.isKaydiAc(istasyonAdi(), yapan);   // başlangıç saatini kaydet
        return this;
    }
}
