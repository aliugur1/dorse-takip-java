package dorse.servis;

import dorse.model.Atolye;
import dorse.model.Calisan;
import dorse.model.Dorse;
import dorse.model.GecersizIslemHatasi;
import dorse.model.IsKaydi;
import dorse.veri.BellekVeriDeposu;

import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;

/** Dorse durumunu görüntüleme (G6, G7) ve çalışan iş listesi. */
public class TakipServisi {
    private final BellekVeriDeposu depo;
    private final Atolye atolye;

    public TakipServisi(BellekVeriDeposu depo, Atolye atolye) {
        this.depo = depo;
        this.atolye = atolye;
    }

    /** Müşteri giriş yapmaz; yalnızca kendi dorsesinin takip kodunu bilir. */
    public String durumSorgula(String takipKodu) {
        Dorse d = depo.takipKoduIleBul(takipKodu);
        if (d == null) throw new GecersizIslemHatasi("Takip kodu bulunamadı.");
        StringJoiner biten = new StringJoiner(" > ");
        for (IsKaydi k : d.getIsKayitlari()) {
            if (!k.acikMi()) biten.add(k.getIstasyon().getAd());
        }
        return d.getSiparisNo() + " | " + d.getMusteri().getAd() + " | " + d.ozellikler() + "\n"
                + "Durum: " + d.getDurum().ad() + "\n"
                + "Tamamlanan aşamalar: " + (biten.length() == 0 ? "-" : biten.toString());
    }

    public List<Dorse> tumDorseler() { return depo.tumDorseler(); }

    public Dorse dorse(String siparisNo) { return depo.dorseBul(siparisNo); }

    /** Çalışanın istasyonunda bekleyen veya üzerinde çalışılan dorseler. */
    public List<Dorse> isListesi(Calisan c) {
        List<Dorse> liste = new ArrayList<>();
        for (Dorse d : depo.tumDorseler()) {
            if (c.yetkiliMi(atolye.istasyon(d.getDurum().istasyonAdi()))) liste.add(d);
        }
        return liste;
    }
}
