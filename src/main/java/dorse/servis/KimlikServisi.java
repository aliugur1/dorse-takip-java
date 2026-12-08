package dorse.servis;

import dorse.model.Calisan;
import dorse.model.GecersizIslemHatasi;
import dorse.veri.BellekVeriDeposu;

/** "Kimlik doğrula" kullanım durumu: çalışanlar sicil no ve şifreyle girer. */
public class KimlikServisi {
    private final BellekVeriDeposu depo;

    public KimlikServisi(BellekVeriDeposu depo) {
        this.depo = depo;
    }

    public Calisan calisanGirisi(String sicilNo, String sifre) {
        Calisan c = depo.calisanBul(sicilNo);
        if (c == null || !c.sifreDogruMu(sifre)) {
            throw new GecersizIslemHatasi("Sicil no veya şifre hatalı.");
        }
        return c;
    }
}
