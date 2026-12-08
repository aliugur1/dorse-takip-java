package dorse.veri;

import dorse.model.Atolye;
import dorse.model.Istasyon;
import dorse.model.KaliteKontrolcu;
import dorse.model.Musteri;
import dorse.model.Patron;
import dorse.model.Usta;

/** Uygulama her açılışta bu istasyon, çalışan ve müşterilerle başlar. */
public final class OrnekVeri {
    private OrnekVeri() { }

    /** Hedef süreler Ödev 3'teki gecikme raporuyla aynıdır (toplam 14 gün). */
    public static Atolye atolye() {
        Atolye a = new Atolye("Örnek Dorse Atölyesi");
        a.istasyonEkle(new Istasyon(Atolye.PRES_LAZER, 2, Atolye.PRES_LAZER));
        a.istasyonEkle(new Istasyon(Atolye.KAYNAK, 7, Atolye.KAYNAK));
        a.istasyonEkle(new Istasyon(Atolye.KUMLAMA, 1, Atolye.KUMLAMA));
        a.istasyonEkle(new Istasyon(Atolye.BOYA, 1, Atolye.BOYA));
        a.istasyonEkle(new Istasyon(Atolye.MONTAJ, 2, Atolye.MONTAJ));
        a.istasyonEkle(new Istasyon(Atolye.SON_KONTROL, 1, Atolye.SON_KONTROL));
        a.istasyonEkle(new Istasyon(Atolye.KAYNAK_TAMIRI, 1, Atolye.KAYNAK));
        return a;
    }

    public static void yukle(BellekVeriDeposu depo) {
        depo.calisanEkle(new Patron("Deniz Doruk (Demo)", "P-1", "1111"));
        depo.calisanEkle(new Usta("Ege (Demo Pres-Lazer)", "U-1", "1234", Atolye.PRES_LAZER));
        depo.calisanEkle(new Usta("Arda (Demo Kaynak)", "U-2", "1234", Atolye.KAYNAK));
        depo.calisanEkle(new Usta("Mert (Demo Kumlama)", "U-3", "1234", Atolye.KUMLAMA));
        depo.calisanEkle(new Usta("Ozan (Demo Boya)", "U-4", "1234", Atolye.BOYA));
        depo.calisanEkle(new Usta("Barış (Demo Montaj)", "U-5", "1234", Atolye.MONTAJ));
        depo.calisanEkle(new KaliteKontrolcu("Ada (Demo Kontrol)", "K-1", "5678"));

        depo.musteriEkle(new Musteri("Örnek Nakliyat", "0000 000 00 01", "nakliyat@example.com"));
        depo.musteriEkle(new Musteri("Örnek Lojistik", "0000 000 00 02", "lojistik@example.com"));
    }
}
