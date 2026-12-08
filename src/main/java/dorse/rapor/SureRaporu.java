package dorse.rapor;

import dorse.model.Dorse;
import dorse.model.IsKaydi;

/** Her istasyon geçişini kim yaptı, ne zaman başladı, kaç gün sürdü. */
public class SureRaporu extends Rapor {
    public SureRaporu(Dorse d, RaporCiktisi c) {
        super(d, c);
    }

    @Override
    public String olustur() {
        StringBuilder s = new StringBuilder();
        s.append(cikti.baslik("SÜRE RAPORU " + dorse.getSiparisNo() + " (" + dorse.getDurum().ad() + ")"));
        s.append(cikti.satir("İstasyon", "Yapan", "Başlangıç", "Bitiş", "Gün"));
        for (IsKaydi k : dorse.getIsKayitlari()) {
            String bitis = k.acikMi() ? "sürüyor" : k.getBitis().format(Dorse.TARIH_BICIMI);
            s.append(cikti.satir(k.getIstasyon().getAd(), k.getYapan().getAd(),
                    k.getBaslangic().format(Dorse.TARIH_BICIMI), bitis, String.valueOf(k.sure())));
        }
        s.append(cikti.satir("TOPLAM", "", "", "", String.valueOf(dorse.toplamSure())));
        return s.toString();
    }
}
