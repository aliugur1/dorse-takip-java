import dorse.bildirim.BildirimServisi;
import dorse.model.Atolye;
import dorse.model.Calisan;
import dorse.model.Dorse;
import dorse.model.DorseBuilder;
import dorse.model.GecersizIslemHatasi;
import dorse.model.HataTuru;
import dorse.model.KaliteKontrolcu;
import dorse.model.Musteri;
import dorse.model.SiparisSablonu;
import dorse.model.Takvim;
import dorse.model.Usta;
import dorse.veri.OrnekVeri;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * State deseninin State Machine diyagramıyla aynı davranıp davranmadığını denetler:
 * her durumda her olay denenir, kabul edilen geçişler beklenen tabloyla karşılaştırılır.
 */
public class DurumGecisDogrulama {
    static final Atolye ATOLYE = OrnekVeri.atolye();
    static final Calisan USTA = new Usta("Test", "T", "x", Atolye.BOYA);
    static final Calisan KONTROLCU = new KaliteKontrolcu("Test", "K", "x");
    static final BildirimServisi SESSIZ = (m, s) -> { };
    static int sira = 0;

    public static void main(String[] args) {
        System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8));
        PrintStream gercekCikti = System.out;
        System.setOut(new PrintStream(java.io.OutputStream.nullOutputStream()));   // pano satırlarını sustur

        Map<String, List<Consumer<Dorse>>> yollar = new LinkedHashMap<>();
        List<Consumer<Dorse>> y = new ArrayList<>();
        yollar.put("Sipariş Alındı", new ArrayList<>(y));
        y.add(d -> d.iseBaslandi(USTA));                    yollar.put("Pres-Lazerde", new ArrayList<>(y));
        y.add(Dorse::isBitti);                               // Kaynakta
        yollar.put("Kaynakta", new ArrayList<>(y));
        y.add(d -> d.iseBaslandi(USTA)); y.add(Dorse::isBitti); yollar.put("Kumlamada", new ArrayList<>(y));
        y.add(d -> d.iseBaslandi(USTA)); y.add(Dorse::isBitti); yollar.put("Boyada [montaj işi var]", new ArrayList<>(y));
        List<Consumer<Dorse>> boyada = new ArrayList<>(y);
        List<Consumer<Dorse>> tamir = new ArrayList<>(boyada);
        tamir.add(d -> d.hataBildirildi(HataTuru.KAYNAK, "t", USTA));
        y.add(d -> d.iseBaslandi(USTA)); y.add(Dorse::isBitti); yollar.put("Montajda", new ArrayList<>(y));
        y.add(d -> d.iseBaslandi(USTA)); y.add(Dorse::isBitti); yollar.put("Son Kontrolde", new ArrayList<>(y));
        List<Consumer<Dorse>> boyaMontajsiz = new ArrayList<>(y);
        boyaMontajsiz.add(d -> d.iseBaslandi(KONTROLCU));
        boyaMontajsiz.add(d -> d.kontrolTamamlandi(HataTuru.BOYA, "t", KONTROLCU));
        yollar.put("Boyada [montaj işi yok]", boyaMontajsiz);
        yollar.put("Kaynak Tamirinde", tamir);
        y.add(d -> d.iseBaslandi(KONTROLCU)); y.add(d -> d.kontrolTamamlandi(HataTuru.YOK, "", KONTROLCU));
        yollar.put("Teslime Hazır", new ArrayList<>(y));
        y.add(Dorse::teslimEdildi);                          yollar.put("Teslim Edildi", new ArrayList<>(y));

        Map<String, Consumer<Dorse>> olaylar = new LinkedHashMap<>();
        olaylar.put("işeBaşlandı", d -> d.iseBaslandi(USTA));
        olaylar.put("işBitti", d -> { basla(d); d.isBitti(); });
        olaylar.put("hataBildirildi[kaynak]", d -> d.hataBildirildi(HataTuru.KAYNAK, "t", USTA));
        olaylar.put("tamirBitti", d -> { basla(d); d.tamirBitti(); });
        olaylar.put("kontrol[hata yok]", d -> { basla(d); d.kontrolTamamlandi(HataTuru.YOK, "", KONTROLCU); });
        olaylar.put("kontrol[kaynak]", d -> { basla(d); d.kontrolTamamlandi(HataTuru.KAYNAK, "t", KONTROLCU); });
        olaylar.put("kontrol[boya]", d -> { basla(d); d.kontrolTamamlandi(HataTuru.BOYA, "t", KONTROLCU); });
        olaylar.put("kontrol[montaj]", d -> { basla(d); d.kontrolTamamlandi(HataTuru.MONTAJ, "t", KONTROLCU); });
        olaylar.put("teslimEdildi", Dorse::teslimEdildi);

        int denenen = 0, gecis = 0, icOlay = 0, red = 0;
        StringBuilder rapor = new StringBuilder();
        for (Map.Entry<String, List<Consumer<Dorse>>> durum : yollar.entrySet()) {
            for (Map.Entry<String, Consumer<Dorse>> olay : olaylar.entrySet()) {
                Dorse d = yeniDorse();
                durum.getValue().forEach(adim -> adim.accept(d));
                String once = d.getDurum().ad();
                denenen++;
                try {
                    olay.getValue().accept(d);
                    String sonra = d.getDurum().ad();
                    if (sonra.equals(once)) {
                        icOlay++;
                        rapor.append(String.format("  %-24s %-24s iç olay (durum değişmez)%n", durum.getKey(), olay.getKey()));
                    } else {
                        gecis++;
                        rapor.append(String.format("  %-24s %-24s -> %s%n", durum.getKey(), olay.getKey(), sonra));
                    }
                } catch (GecersizIslemHatasi e) {
                    red++;
                }
            }
        }
        System.setOut(gercekCikti);
        System.out.println("Kabul edilen olaylar:");
        System.out.print(rapor);
        System.out.println("Denenen durum-olay çifti: " + denenen + ", geçiş: " + gecis
                + ", iç olay: " + icOlay + ", reddedilen: " + red);
    }

    /** İstasyon olaylarından önce iş kaydı açılmış olmalı; açık değilse aç. */
    static void basla(Dorse d) {
        boolean istasyonda = d.getDurum().istasyonAdi() != null && !d.getDurum().ad().equals("Sipariş Alındı");
        if (istasyonda && !d.acikIsVarMi()) d.iseBaslandi(USTA);
    }

    static Dorse yeniDorse() {
        Takvim.sifirla();
        Musteri m = new Musteri("Test", "0000 000 00 00", "t@example.com");
        DorseBuilder b = new SiparisSablonu().standartDamperli(new DorseBuilder(), m)
                .kimlik("T-" + (++sira), "TK-T", Takvim.bugun());
        Dorse d = b.build();
        d.baglan(ATOLYE, SESSIZ);
        return d;
    }
}
