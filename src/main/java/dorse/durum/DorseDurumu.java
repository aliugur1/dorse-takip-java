package dorse.durum;

import dorse.model.Calisan;
import dorse.model.Dorse;
import dorse.model.GecersizIslemHatasi;
import dorse.model.HataTuru;

/**
 * State deseninde soyut durum. Her olay için varsayılan davranış "izin yok"tur;
 * alt sınıflar yalnızca State Machine diyagramında kendilerinden çıkan geçişleri ezer.
 * Her metot bir sonraki durumu döndürür, Dorse (Context) bu nesneyi saklar.
 */
public abstract class DorseDurumu {

    public abstract String ad();

    /** Bu durumdaki dorsenin işi hangi istasyona düşer? İş yoksa null. */
    public String istasyonAdi() { return null; }

    public boolean sonDurumMu() { return false; }

    public DorseDurumu iseBaslandi(Dorse d, Calisan yapan) { throw izinYok(d, "işeBaşlandı"); }

    public DorseDurumu isBitti(Dorse d) { throw izinYok(d, "işBitti"); }

    public DorseDurumu hataBildirildi(Dorse d, HataTuru tur, String aciklama, Calisan bildiren) {
        throw izinYok(d, "hataBildirildi");
    }

    public DorseDurumu tamirBitti(Dorse d) { throw izinYok(d, "tamirBitti"); }

    public DorseDurumu kontrolTamamlandi(Dorse d, HataTuru sonuc, String aciklama, Calisan kontrolcu) {
        throw izinYok(d, "kontrolTamamlandı");
    }

    public DorseDurumu teslimEdildi(Dorse d) { throw izinYok(d, "teslimEdildi"); }

    protected GecersizIslemHatasi izinYok(Dorse d, String olay) {
        return new GecersizIslemHatasi(d.getSiparisNo() + " (" + ad() + "): " + olay + " bu durumda geçersiz.");
    }

    @Override
    public String toString() { return ad(); }
}
