import dorse.bildirim.SmsBildirim;
import dorse.model.Atolye;
import dorse.model.Calisan;
import dorse.model.Dorse;
import dorse.model.DorseBuilder;
import dorse.model.HataTuru;
import dorse.model.KaliteKontrolcu;
import dorse.model.Musteri;
import dorse.model.SiparisSablonu;
import dorse.model.Takvim;
import dorse.rapor.EkranCikti;
import dorse.veri.OrnekVeri;

public class UzantiTesti {
    public static void main(String[] args) {
        Atolye a = OrnekVeri.atolye();
        Calisan k = new KaliteKontrolcu("Ada (Demo Kontrol)", "K-1", "x");
        Dorse d = new SiparisSablonu().standartDamperli(new DorseBuilder(),
                new Musteri("Örnek Nakliyat", "0000 000 00 01", "x@example.com"))
                .kimlik("D-2026-099", "TK-0", Takvim.bugun()).build();
        d.baglan(a, new SmsBildirim());
        for (int i = 0; i < 5; i++) { d.iseBaslandi(k); d.isBitti(); }
        d.iseBaslandi(k);
        d.kontrolTamamlandi(HataTuru.BOYA, "kasa yanında çizik", k);
        System.out.print(new HataRaporu(d, new HtmlCikti()).olustur());
        System.out.print(new HataRaporu(d, new EkranCikti()).olustur());
    }
}
