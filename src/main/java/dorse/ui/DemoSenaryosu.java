package dorse.ui;

import dorse.model.Calisan;
import dorse.model.Dorse;
import dorse.model.DorseBuilder;
import dorse.model.DorseTipi;
import dorse.model.GecersizIslemHatasi;
import dorse.model.HataTuru;
import dorse.model.Musteri;
import dorse.model.Opsiyon;
import dorse.model.Patron;
import dorse.model.SiparisSablonu;
import dorse.model.Takvim;
import dorse.rapor.EkranCikti;
import dorse.rapor.ExcelCikti;
import dorse.rapor.GecikmeRaporu;
import dorse.rapor.RaporCiktisi;
import dorse.rapor.SureRaporu;
import dorse.servis.KimlikServisi;
import dorse.servis.RaporServisi;
import dorse.servis.SiparisServisi;
import dorse.servis.TakipServisi;
import dorse.servis.UretimServisi;

import java.nio.file.Path;

/**
 * Raporda anlatılan akışı sırayla çalıştırır. D-2026-014, Ödev 1'deki 15 günlük senaryodur:
 * son kontrolde boya çiziği bulunur, boyacı rötuş yapar, montaj işi olmadığı için dorse
 * doğrudan son kontrole döner. D-2026-015'te boyacı boyamadan önce kaynak hatası görür.
 */
public class DemoSenaryosu {
    private final KimlikServisi kimlik;
    private final SiparisServisi siparis;
    private final UretimServisi uretim;
    private final TakipServisi takip;
    private final RaporServisi rapor;
    private final Path ciktiKlasoru;

    public DemoSenaryosu(KimlikServisi kimlik, SiparisServisi siparis, UretimServisi uretim,
                         TakipServisi takip, RaporServisi rapor, Path ciktiKlasoru) {
        this.kimlik = kimlik;
        this.siparis = siparis;
        this.uretim = uretim;
        this.takip = takip;
        this.rapor = rapor;
        this.ciktiKlasoru = ciktiKlasoru;
    }

    public void calistir() {
        baslik("1) Kimlik doğrulama (G10)");
        beklenenHata(() -> kimlik.calisanGirisi("U-4", "0000"));
        Patron patron = (Patron) kimlik.calisanGirisi("P-1", "1111");
        Calisan presci = kimlik.calisanGirisi("U-1", "1234");
        Calisan kaynakci = kimlik.calisanGirisi("U-2", "1234");
        Calisan kumlamaci = kimlik.calisanGirisi("U-3", "1234");
        Calisan boyaci = kimlik.calisanGirisi("U-4", "1234");
        Calisan montajci = kimlik.calisanGirisi("U-5", "1234");
        Calisan kontrolcu = kimlik.calisanGirisi("K-1", "5678");
        System.out.println("Giriş başarılı: " + patron.getAd() + ", " + presci.getAd() + ", " + kaynakci.getAd()
                + ", " + kumlamaci.getAd() + ", " + boyaci.getAd() + ", " + montajci.getAd() + ", " + kontrolcu.getAd());

        baslik("2) Sipariş açma: Builder kuralları ve şablon (G1)");
        Musteri kaya = siparis.musteriler().get(0);
        Musteri ahmet = siparis.musteriler().get(1);
        DorseBuilder hatali = new DorseBuilder().musteri(kaya).tip(DorseTipi.LOWBED)
                .dingilSayisi(2).kasaBoyu(9.5).opsiyon(Opsiyon.HARDOX_KASA);
        beklenenHata(() -> siparis.siparisAc(patron, hatali));
        SiparisSablonu sablon = new SiparisSablonu();
        Dorse d1 = siparis.siparisAc(patron, sablon.standartDamperli(new DorseBuilder(), kaya));
        Dorse d2 = siparis.siparisAc(patron, sablon.standartLowbed(new DorseBuilder(), ahmet).opsiyon(Opsiyon.STEPNE));
        System.out.println(d1.ozet() + " | " + d1.ozellikler());
        System.out.println(d2.ozet() + " | " + d2.ozellikler());
        String no1 = d1.getSiparisNo();
        String no2 = d2.getSiparisNo();

        baslik("3) " + no1 + " üretim akışı ve son kontrolde boya hatası (G2, G3, G5, G6)");
        adim(presci, "işe başla", no1, () -> uretim.iseBasla(presci, no1));
        Takvim.ileri(2);
        adim(presci, "işi bitir", no1, () -> uretim.isiBitir(presci, no1));
        adim(kaynakci, "işe başla", no1, () -> uretim.iseBasla(kaynakci, no1));
        Takvim.ileri(7);
        adim(kaynakci, "işi bitir", no1, () -> uretim.isiBitir(kaynakci, no1));
        adim(kumlamaci, "işe başla", no1, () -> uretim.iseBasla(kumlamaci, no1));
        Takvim.ileri(1);
        adim(kumlamaci, "işi bitir", no1, () -> uretim.isiBitir(kumlamaci, no1));
        System.out.println("Müşteri sorgusu (" + d1.getTakipKodu() + "):");
        System.out.println(takip.durumSorgula(d1.getTakipKodu()));
        adim(boyaci, "işe başla", no1, () -> uretim.iseBasla(boyaci, no1));
        Takvim.ileri(1);
        adim(boyaci, "işi bitir", no1, () -> uretim.isiBitir(boyaci, no1));
        adim(montajci, "işe başla", no1, () -> uretim.iseBasla(montajci, no1));
        Takvim.ileri(2);
        adim(montajci, "işi bitir", no1, () -> uretim.isiBitir(montajci, no1));
        adim(kontrolcu, "kontrole başla", no1, () -> uretim.iseBasla(kontrolcu, no1));
        adim(kontrolcu, "sonuç: BOYA", no1, () -> uretim.kontrolSonucuGir(kontrolcu, no1, HataTuru.BOYA,
                "montajda kasa yanında çizik"));
        adim(boyaci, "işe başla", no1, () -> uretim.iseBasla(boyaci, no1));
        Takvim.ileri(1);
        adim(boyaci, "işi bitir", no1, () -> uretim.isiBitir(boyaci, no1));
        adim(kontrolcu, "kontrole başla", no1, () -> uretim.iseBasla(kontrolcu, no1));
        Takvim.ileri(1);
        adim(kontrolcu, "sonuç: YOK", no1, () -> uretim.kontrolSonucuGir(kontrolcu, no1, HataTuru.YOK, ""));
        adim(patron, "teslim et", no1, () -> siparis.teslimEt(patron, no1));

        baslik("4) " + no2 + ": boyacı boyamadan önce kaynak hatası bildirir (G4)");
        adim(presci, "işe başla", no2, () -> uretim.iseBasla(presci, no2));
        Takvim.ileri(2);
        adim(presci, "işi bitir", no2, () -> uretim.isiBitir(presci, no2));
        adim(kaynakci, "işe başla", no2, () -> uretim.iseBasla(kaynakci, no2));
        Takvim.ileri(8);
        adim(kaynakci, "işi bitir", no2, () -> uretim.isiBitir(kaynakci, no2));
        adim(kumlamaci, "işe başla", no2, () -> uretim.iseBasla(kumlamaci, no2));
        Takvim.ileri(1);
        adim(kumlamaci, "işi bitir", no2, () -> uretim.isiBitir(kumlamaci, no2));
        adim(boyaci, "hata bildir", no2, () -> uretim.hataBildir(boyaci, no2, "şasi köşesinde çatlak kaynak"));
        adim(kaynakci, "işe başla", no2, () -> uretim.iseBasla(kaynakci, no2));
        Takvim.ileri(1);
        adim(kaynakci, "tamiri bitir", no2, () -> uretim.tamiriBitir(kaynakci, no2));
        adim(boyaci, "işe başla", no2, () -> uretim.iseBasla(boyaci, no2));

        baslik("5) Durum ve yetki kuralları (G8, NFR1)");
        beklenenHata(() -> uretim.hataBildir(boyaci, no2, "ikinci çatlak"));
        beklenenHata(() -> siparis.teslimEt(patron, no2));
        beklenenHata(() -> siparis.teslimEt(patron, no1));
        beklenenHata(() -> uretim.iseBasla(montajci, no2));

        baslik("6) İş listesi ve tüm dorseler (G7)");
        System.out.println("Boyacı " + boyaci.getAd() + " iş listesi: " + takip.isListesi(boyaci).size() + " dorse");
        for (Dorse d : takip.isListesi(boyaci)) System.out.println("  " + d.ozet());
        System.out.println("Tüm dorseler:");
        for (Dorse d : takip.tumDorseler()) System.out.println("  " + d.ozet());

        baslik("7) Raporlar: aynı rapor iki çıktıda, aynı çıktıda iki rapor (G7, Bridge)");
        RaporCiktisi ekran = new EkranCikti();
        RaporCiktisi excel = new ExcelCikti();
        System.out.print(rapor.raporAl(patron, new SureRaporu(d1, ekran)));
        System.out.print(rapor.raporAl(patron, new GecikmeRaporu(d1, ekran)));
        System.out.print(rapor.raporAl(patron, new GecikmeRaporu(d1, excel)));
        Path dosya = rapor.dosyayaKaydet(patron, new SureRaporu(d1, excel), ciktiKlasoru);
        System.out.println("Excel dosyası yazıldı: " + dosya.getFileName());
        System.out.print(rapor.raporAl(patron, new GecikmeRaporu(d2, ekran)));

        baslik("8) Müşteri takibi (G6)");
        System.out.println(takip.durumSorgula(d1.getTakipKodu()));
        System.out.println(takip.durumSorgula(d2.getTakipKodu()));
        beklenenHata(() -> takip.durumSorgula("TK-0000"));
    }

    private void adim(Calisan c, String islem, String siparisNo, Runnable is) {
        String once = takip.dorse(siparisNo).getDurum().ad();
        is.run();
        String sonra = takip.dorse(siparisNo).getDurum().ad();
        String gecis = once.equals(sonra) ? once : once + " -> " + sonra;
        System.out.printf("%s  %-12s %-15s %s  %s%n", Takvim.bugun().format(Dorse.TARIH_BICIMI),
                c.getAd(), islem, siparisNo, gecis);
    }

    private void beklenenHata(Runnable is) {
        try {
            is.run();
            System.out.println("UYARI: kural çalışmadı, işlem kabul edildi!");
        } catch (GecersizIslemHatasi e) {
            System.out.println("Beklenen hata: " + e.getMessage());
        }
    }

    private void baslik(String metin) {
        System.out.println();
        System.out.println("--- " + metin);
    }
}
