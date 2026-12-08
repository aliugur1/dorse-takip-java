package dorse.rapor;

import dorse.model.Dorse;
import dorse.model.IsKaydi;
import dorse.model.Istasyon;

import java.util.LinkedHashMap;
import java.util.Map;

/** İstasyon bazında hedef süre ile gerçekleşen süreyi karşılaştırır; geri dönüşler toplanır. */
public class GecikmeRaporu extends Rapor {
    public GecikmeRaporu(Dorse d, RaporCiktisi c) {
        super(d, c);
    }

    @Override
    public String olustur() {
        Map<Istasyon, Integer> gercek = new LinkedHashMap<>();
        for (IsKaydi k : dorse.getIsKayitlari()) {
            gercek.merge(k.getIstasyon(), k.sure(), Integer::sum);
        }
        StringBuilder s = new StringBuilder();
        s.append(cikti.baslik("GECİKME RAPORU " + dorse.getSiparisNo()));
        s.append(cikti.satir("İstasyon", "Hedef", "Gerçek", "Gecikme"));
        int hedefToplam = 0;
        int gecikenSayisi = 0;
        for (Map.Entry<Istasyon, Integer> e : gercek.entrySet()) {
            int hedef = e.getKey().getHedefSureGun();
            hedefToplam += hedef;
            int fark = e.getValue() - hedef;
            if (fark <= 0) continue;
            gecikenSayisi++;
            s.append(cikti.satir(e.getKey().getAd(), String.valueOf(hedef),
                    String.valueOf(e.getValue()), "+" + fark));
        }
        if (gecikenSayisi == 0) s.append(cikti.satir("Geciken istasyon yok"));
        int fark = dorse.toplamSure() - hedefToplam;
        s.append(cikti.satir("TOPLAM", String.valueOf(hedefToplam), String.valueOf(dorse.toplamSure()),
                (fark > 0 ? "+" : "") + fark));
        return s.toString();
    }
}
