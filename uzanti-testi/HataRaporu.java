import dorse.model.Dorse;
import dorse.model.HataKaydi;
import dorse.rapor.Rapor;
import dorse.rapor.RaporCiktisi;

/** NFR2 genişletme testi: yeni rapor türü. Mevcut çıktı sınıflarının hepsiyle çalışır. */
public class HataRaporu extends Rapor {
    public HataRaporu(Dorse d, RaporCiktisi c) { super(d, c); }

    @Override
    public String olustur() {
        StringBuilder s = new StringBuilder(cikti.baslik("HATA RAPORU " + dorse.getSiparisNo()));
        s.append(cikti.satir("Tür", "Bildiren", "Tarih", "Açıklama"));
        for (HataKaydi h : dorse.getHataKayitlari()) {
            s.append(cikti.satir(h.getTur().name(), h.getBildiren().getAd(),
                    h.getTarih().format(Dorse.TARIH_BICIMI), h.getAciklama()));
        }
        return s.toString();
    }
}
