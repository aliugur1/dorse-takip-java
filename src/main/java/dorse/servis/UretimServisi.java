package dorse.servis;

import dorse.model.Atolye;
import dorse.model.Calisan;
import dorse.model.Dorse;
import dorse.model.GecersizIslemHatasi;
import dorse.model.HataTuru;
import dorse.model.IsKaydi;
import dorse.model.Istasyon;
import dorse.veri.BellekVeriDeposu;

/**
 * Atölyedeki iş akışları (G2-G5). Servis yalnızca "bu çalışan bu istasyonda çalışabilir mi"
 * sorusunu denetler; "bu olay bu durumda geçerli mi" sorusunu durum nesnesi yanıtlar (State).
 */
public class UretimServisi {
    private final BellekVeriDeposu depo;
    private final Atolye atolye;

    public UretimServisi(BellekVeriDeposu depo, Atolye atolye) {
        this.depo = depo;
        this.atolye = atolye;
    }

    public Dorse iseBasla(Calisan c, String siparisNo) {
        Dorse d = yetkiliDorse(c, siparisNo);
        d.iseBaslandi(c);
        return d;
    }

    public Dorse isiBitir(Calisan c, String siparisNo) {
        Dorse d = yetkiliDorse(c, siparisNo);
        IsKaydi acik = d.acikIsKaydi();
        if (acik != null && acik.getYapan() != c) {
            throw new GecersizIslemHatasi("İşi başlatan " + acik.getYapan().getAd() + " bitirmelidir.");
        }
        d.isBitti();
        return d;
    }

    /** Boyacı boyamaya başlamadan önce gördüğü kaynak hatasını bildirir (G4). */
    public Dorse hataBildir(Calisan c, String siparisNo, String aciklama) {
        Dorse d = yetkiliDorse(c, siparisNo);
        d.hataBildirildi(HataTuru.KAYNAK, aciklama, c);
        return d;
    }

    public Dorse tamiriBitir(Calisan c, String siparisNo) {
        Dorse d = yetkiliDorse(c, siparisNo);
        d.tamirBitti();
        return d;
    }

    public Dorse kontrolSonucuGir(Calisan c, String siparisNo, HataTuru sonuc, String aciklama) {
        Dorse d = yetkiliDorse(c, siparisNo);
        d.kontrolTamamlandi(sonuc, aciklama, c);
        return d;
    }

    private Dorse yetkiliDorse(Calisan c, String siparisNo) {
        Dorse d = depo.dorseBul(siparisNo);
        Istasyon i = atolye.istasyon(d.getDurum().istasyonAdi());
        if (!c.yetkiliMi(i)) {
            throw new GecersizIslemHatasi(c.getAd() + " (" + c.rolAdi() + ") " + siparisNo
                    + " üzerinde çalışamaz; dorse şu an " + d.getDurum().ad() + ".");
        }
        return d;
    }
}
