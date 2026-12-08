package dorse;

import dorse.model.Atolye;
import dorse.model.Calisan;
import dorse.model.Dorse;
import dorse.model.DorseBuilder;
import dorse.model.GecersizIslemHatasi;
import dorse.model.HataTuru;
import dorse.model.IsKaydi;
import dorse.model.KaliteKontrolcu;
import dorse.model.Musteri;
import dorse.model.Patron;
import dorse.model.SiparisSablonu;
import dorse.model.Takvim;
import dorse.model.Usta;
import dorse.servis.SiparisServisi;
import dorse.servis.TakipServisi;
import dorse.servis.UretimServisi;
import dorse.veri.BellekVeriDeposu;
import dorse.veri.OrnekVeri;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import static dorse.UretimAkisiTest.Durum.*;
import static dorse.UretimAkisiTest.Olay.*;
import static org.junit.jupiter.api.Assertions.*;

class UretimAkisiTest {
    enum Durum {
        ALINDI("Sipariş Alındı"), PRES("Pres-Lazerde"), KAYNAK("Kaynakta"),
        KUMLAMA("Kumlamada"), BOYA("Boyada"), BOYA_MONTAJSIZ("Boyada"),
        MONTAJ("Montajda"), KONTROL("Son Kontrolde"), TAMIR("Kaynak Tamirinde"),
        HAZIR("Teslime Hazır"), TESLIM("Teslim Edildi");

        final String ad;

        Durum(String ad) { this.ad = ad; }
    }

    enum Olay {
        BASLA, BITIR, HATA_BILDIR, TAMIR_BITIR,
        KONTROL_YOK, KONTROL_KAYNAK, KONTROL_BOYA, KONTROL_MONTAJ, TESLIM_ET
    }

    private static final String ACIKLAMA = "Şasi köşesinde çatlak";
    private final Atolye atolye = OrnekVeri.atolye();
    private final BellekVeriDeposu depo = new BellekVeriDeposu();
    private final List<Bildirim> bildirimler = new ArrayList<>();
    private final SiparisServisi siparis = new SiparisServisi(depo, atolye,
            (musteri, mesaj) -> bildirimler.add(new Bildirim(musteri, mesaj)));
    private final UretimServisi uretim = new UretimServisi(depo, atolye);
    private final Musteri musteri = new Musteri("Örnek müşteri", "0000 000 00 00", "musteri@example.com");
    private final Patron patron = new Patron("Demo patron", "P", "demo");
    private final Calisan presci = usta(Atolye.PRES_LAZER);
    private final Calisan kaynakci = usta(Atolye.KAYNAK);
    private final Calisan kumlamaci = usta(Atolye.KUMLAMA);
    private final Calisan boyaci = usta(Atolye.BOYA);
    private final Calisan montajci = usta(Atolye.MONTAJ);
    private final Calisan kontrolcu = new KaliteKontrolcu("Demo kontrolcü", "K", "demo");
    private Dorse dorse;
    private String no;

    @BeforeEach
    void siparisiAc() {
        Takvim.sifirla();
        dorse = siparis.siparisAc(patron, new SiparisSablonu().standartDamperli(new DorseBuilder(), musteri));
        no = dorse.getSiparisNo();
    }

    static Stream<Arguments> matris() {
        return Arrays.stream(Durum.values()).flatMap(durum ->
                Arrays.stream(Olay.values()).map(olay -> Arguments.of(durum, olay, hedef(durum, olay))));
    }

    private static Durum hedef(Durum durum, Olay olay) {
        // Null, olayın reddedilmesini ifade eder.
        return switch (olay) {
            case BASLA -> switch (durum) {
                case ALINDI -> PRES;
                case KAYNAK, KUMLAMA, BOYA, BOYA_MONTAJSIZ, MONTAJ, KONTROL, TAMIR -> durum;
                default -> null;
            };
            case BITIR -> switch (durum) {
                case PRES -> KAYNAK;
                case KAYNAK -> KUMLAMA;
                case KUMLAMA -> BOYA;
                case BOYA -> MONTAJ;
                case BOYA_MONTAJSIZ, MONTAJ -> KONTROL;
                default -> null;
            };
            case HATA_BILDIR -> durum == BOYA || durum == BOYA_MONTAJSIZ ? TAMIR : null;
            case TAMIR_BITIR -> durum == TAMIR ? BOYA : null;
            case KONTROL_YOK -> durum == KONTROL ? HAZIR : null;
            case KONTROL_KAYNAK -> durum == KONTROL ? TAMIR : null;
            case KONTROL_BOYA -> durum == KONTROL ? BOYA_MONTAJSIZ : null;
            case KONTROL_MONTAJ -> durum == KONTROL ? MONTAJ : null;
            case TESLIM_ET -> durum == HAZIR ? TESLIM : null;
        };
    }

    @ParameterizedTest(name = "{0} × {1} → {2}")
    @MethodSource("matris")
    void durumVeOlayBeklenenHedefeGiderVeyaReddedilir(Durum durum, Olay olay, Durum hedef) {
        durumaGel(durum);
        Calisan yetkili = calisan(durum);
        if (switch (olay) {
            case BITIR, TAMIR_BITIR, KONTROL_YOK, KONTROL_KAYNAK, KONTROL_BOYA, KONTROL_MONTAJ ->
                    yetkili != patron && durum != ALINDI && !dorse.acikIsVarMi();
            default -> false;
        }) {
            uretim.iseBasla(yetkili, no);
        }

        if (hedef == null) {
            reddedilirDurumDegismez(() -> uygula(olay, yetkili));
        } else {
            uygula(olay, yetkili);
            assertEquals(hedef.ad, dorse.getDurum().ad());
            assertEquals(olay == BASLA, dorse.acikIsVarMi());
            if (hedef == BOYA || hedef == BOYA_MONTAJSIZ) {
                assertEquals(hedef == BOYA, dorse.montajIsiVarMi());
            }
        }
    }

    static Stream<Arguments> baslatilmamisIsler() {
        return Stream.of(Arguments.of(KAYNAK, BITIR), Arguments.of(KUMLAMA, BITIR),
                Arguments.of(BOYA, BITIR), Arguments.of(BOYA_MONTAJSIZ, BITIR),
                Arguments.of(MONTAJ, BITIR), Arguments.of(TAMIR, TAMIR_BITIR),
                Arguments.of(KONTROL, KONTROL_YOK), Arguments.of(KONTROL, KONTROL_KAYNAK),
                Arguments.of(KONTROL, KONTROL_BOYA), Arguments.of(KONTROL, KONTROL_MONTAJ));
    }

    @ParameterizedTest
    @MethodSource("baslatilmamisIsler")
    void baslatilmamisIsKapatilamaz(Durum durum, Olay olay) {
        durumaGel(durum);
        assertNull(dorse.acikIsKaydi());
        reddedilirDurumDegismez(() -> uygula(olay, calisan(durum)));
    }

    @Test
    void yanlisIstasyonVePatronUretimIsiBaslatamaz() {
        reddedilirDurumDegismez(() -> uygula(BASLA, kaynakci));
        reddedilirDurumDegismez(() -> uygula(BASLA, patron));
        durumaGel(KONTROL);
        reddedilirDurumDegismez(() -> uygula(BASLA, montajci));
        uygula(BASLA, kontrolcu);
        reddedilirDurumDegismez(() -> uygula(KONTROL_YOK, montajci));
    }

    @Test
    void ayniUzmanliktakiBaskaUstaNormalIsiBitiremez() {
        durumaGel(PRES);
        reddedilirDurumDegismez(() -> uygula(BITIR, usta(Atolye.PRES_LAZER)));
        uygula(BITIR, presci);
        assertEquals(KAYNAK.ad, dorse.getDurum().ad());
    }

    @Test
    void tekrarBaslatmaVeBoyaBasladiktanSonraHataReddedilir() {
        durumaGel(BOYA);
        uygula(BASLA, boyaci);
        reddedilirDurumDegismez(() -> uygula(BASLA, boyaci));
        reddedilirDurumDegismez(() -> uygula(HATA_BILDIR, boyaci));
        assertSame(boyaci, dorse.acikIsKaydi().getYapan());
    }

    @Test
    void siparisBildirimiIsKaydiVeMusteriTakibiBirlikteIlerler() {
        assertEquals(ALINDI.ad, dorse.getDurum().ad());
        assertTrue(dorse.montajIsiVarMi());
        assertTrue(dorse.getIsKayitlari().isEmpty());
        assertSame(dorse, depo.dorseBul(no));
        assertEquals(List.of(new Bildirim(musteri, no + " (" + dorse.getTakipKodu()
                + "): Siparişiniz alındı. Takip kodunuz: " + dorse.getTakipKodu())), bildirimler);

        LocalDate baslangic = Takvim.bugun();
        uygula(BASLA, presci);
        IsKaydi is = dorse.acikIsKaydi();
        assertSame(presci, is.getYapan());
        assertEquals(Atolye.PRES_LAZER, is.getIstasyon().getAd());
        assertEquals(baslangic, is.getBaslangic());
        assertNull(is.getBitis());
        assertEquals(1, bildirimler.size());

        Takvim.ileri(2);
        uygula(BITIR, presci);
        assertEquals(List.of(is), dorse.getIsKayitlari());
        assertEquals(baslangic.plusDays(2), is.getBitis());
        assertEquals(2, is.sure());
        assertSame(musteri, bildirimler.get(1).musteri());
        assertTrue(bildirimler.get(1).mesaj().endsWith("Pres-lazer bitti, dorseniz kaynakta."));
        TakipServisi takip = new TakipServisi(depo, atolye);
        assertTrue(takip.durumSorgula(dorse.getTakipKodu()).contains("Durum: Kaynakta"));
        assertTrue(takip.durumSorgula(dorse.getTakipKodu()).contains("Tamamlanan aşamalar: Pres-Lazer"));
        assertEquals(List.of(dorse), takip.isListesi(kaynakci));
        assertTrue(takip.isListesi(presci).isEmpty());
    }

    @Test
    void boyaHatasiKaydedilirVeTamirBitinceBoyaciyaDuyurulur() {
        durumaGel(BOYA);
        int musteriBildirimi = bildirimler.size();
        uygula(HATA_BILDIR, boyaci);
        hataKaydiniDogrula(HataTuru.KAYNAK, ACIKLAMA, boyaci);
        assertTrue(atolye.getPano().get(0).contains("Kaynakçı <- " + no + " kaynak hatası: " + ACIKLAMA));
        assertNull(dorse.acikIsKaydi());

        uygula(BASLA, kaynakci);
        IsKaydi tamir = dorse.acikIsKaydi();
        assertEquals(Atolye.KAYNAK_TAMIRI, tamir.getIstasyon().getAd());
        Takvim.ileri(1);
        uygula(TAMIR_BITIR, kaynakci);
        assertEquals(1, tamir.sure());
        assertFalse(tamir.acikMi());
        assertTrue(atolye.getPano().get(1).contains("Boyacı <- " + no + " kaynak tamiri bitti"));
        assertEquals(musteriBildirimi, bildirimler.size());
    }

    @ParameterizedTest
    @EnumSource(value = HataTuru.class, names = "YOK", mode = EnumSource.Mode.EXCLUDE)
    void hataliKontrolIsiKapatirKaydederVeIlgiliUstayaDuyurur(HataTuru hata) {
        durumaGel(KONTROL);
        assertFalse(dorse.montajIsiVarMi());
        uygula(BASLA, kontrolcu);
        IsKaydi kontrol = dorse.acikIsKaydi();
        int musteriBildirimi = bildirimler.size();
        int oncekiDuyurular = atolye.getPano().size();
        Takvim.ileri(1);
        uretim.kontrolSonucuGir(kontrolcu, no, hata, ACIKLAMA);

        hataKaydiniDogrula(hata, ACIKLAMA, kontrolcu);
        assertEquals(Takvim.bugun(), kontrol.getBitis());
        assertEquals(musteriBildirimi, bildirimler.size());
        String alici = switch (hata) {
            case KAYNAK -> "Kaynakçı";
            case BOYA -> "Boyacı";
            case MONTAJ -> "Montajcı";
            case YOK -> throw new AssertionError(hata);
        };
        assertEquals(oncekiDuyurular + 1, atolye.getPano().size());
        assertTrue(atolye.getPano().get(oncekiDuyurular).contains(alici + " <- " + no));
        assertEquals(hata == HataTuru.MONTAJ, dorse.montajIsiVarMi());
    }

    @Test
    void hatasizKontrolMusteriyeBildirilirVeTeslimTarihiKaydedilir() {
        durumaGel(KONTROL);
        uygula(BASLA, kontrolcu);
        IsKaydi kontrol = dorse.acikIsKaydi();
        uygula(KONTROL_YOK, kontrolcu);
        assertEquals(Takvim.bugun(), kontrol.getBitis());
        assertTrue(dorse.getHataKayitlari().isEmpty());
        assertTrue(bildirimler.get(bildirimler.size() - 1).mesaj().contains("Dorseniz hazır"));
        assertNull(dorse.getTeslimTarihi());
        Takvim.ileri(2);
        uygula(TESLIM_ET, patron);
        assertEquals(Takvim.bugun(), dorse.getTeslimTarihi());
        assertTrue(dorse.getDurum().sonDurumMu());
    }

    @Test
    void javaTamirVeKontrolIsiniAyniYetkidekiBaskaCalisaninKapatmasinaIzinVerir() {
        durumaGel(TAMIR);
        uygula(BASLA, kaynakci);
        uygula(TAMIR_BITIR, usta(Atolye.KAYNAK));
        tamamla(boyaci, BITIR);
        tamamla(montajci, BITIR);
        uygula(BASLA, kontrolcu);
        Calisan digerKontrolcu = new KaliteKontrolcu("İkinci demo kontrolcü", "K2", "demo");
        uygula(KONTROL_YOK, digerKontrolcu);
        assertEquals(HAZIR.ad, dorse.getDurum().ad());
    }

    @Test
    void javaBosHataAciklamasiniKabulEder() {
        durumaGel(BOYA);
        uretim.hataBildir(boyaci, no, "");
        hataKaydiniDogrula(HataTuru.KAYNAK, "", boyaci);
    }

    private void hataKaydiniDogrula(HataTuru tur, String aciklama, Calisan bildiren) {
        assertEquals(1, dorse.getHataKayitlari().size());
        var hata = dorse.getHataKayitlari().get(0);
        assertEquals(tur, hata.getTur());
        assertEquals(aciklama, hata.getAciklama());
        assertSame(bildiren, hata.getBildiren());
        assertEquals(Takvim.bugun(), hata.getTarih());
    }

    private void reddedilirDurumDegismez(Runnable olay) {
        var durum = dorse.getDurum();
        var isler = List.copyOf(dorse.getIsKayitlari());
        var bitisler = isler.stream().map(IsKaydi::getBitis).toList();
        var hatalar = List.copyOf(dorse.getHataKayitlari());
        var musteriye = List.copyOf(bildirimler);
        var pano = List.copyOf(atolye.getPano());
        var teslim = dorse.getTeslimTarihi();
        boolean montaj = dorse.montajIsiVarMi();

        assertThrows(GecersizIslemHatasi.class, olay::run);
        assertSame(durum, dorse.getDurum());
        assertEquals(isler, dorse.getIsKayitlari());
        assertEquals(bitisler, dorse.getIsKayitlari().stream().map(IsKaydi::getBitis).toList());
        assertEquals(hatalar, dorse.getHataKayitlari());
        assertEquals(musteriye, bildirimler);
        assertEquals(pano, atolye.getPano());
        assertEquals(teslim, dorse.getTeslimTarihi());
        assertEquals(montaj, dorse.montajIsiVarMi());
    }

    private void durumaGel(Durum durum) {
        switch (durum) {
            case ALINDI -> { }
            case PRES -> uygula(BASLA, presci);
            case KAYNAK -> { durumaGel(PRES); uygula(BITIR, presci); }
            case KUMLAMA -> { durumaGel(KAYNAK); tamamla(kaynakci, BITIR); }
            case BOYA -> { durumaGel(KUMLAMA); tamamla(kumlamaci, BITIR); }
            case BOYA_MONTAJSIZ -> { durumaGel(KONTROL); tamamla(kontrolcu, KONTROL_BOYA); }
            case MONTAJ -> { durumaGel(BOYA); tamamla(boyaci, BITIR); }
            case KONTROL -> { durumaGel(MONTAJ); tamamla(montajci, BITIR); }
            case TAMIR -> { durumaGel(BOYA); uygula(HATA_BILDIR, boyaci); }
            case HAZIR -> { durumaGel(KONTROL); tamamla(kontrolcu, KONTROL_YOK); }
            case TESLIM -> { durumaGel(HAZIR); uygula(TESLIM_ET, patron); }
        }
    }

    private void tamamla(Calisan yapan, Olay bitis) {
        uygula(BASLA, yapan);
        uygula(bitis, yapan);
    }

    private Calisan calisan(Durum durum) {
        return switch (durum) {
            case ALINDI, PRES -> presci;
            case KAYNAK, TAMIR -> kaynakci;
            case KUMLAMA -> kumlamaci;
            case BOYA, BOYA_MONTAJSIZ -> boyaci;
            case MONTAJ -> montajci;
            case KONTROL -> kontrolcu;
            case HAZIR, TESLIM -> patron;
        };
    }

    private void uygula(Olay olay, Calisan yapan) {
        switch (olay) {
            case BASLA -> uretim.iseBasla(yapan, no);
            case BITIR -> uretim.isiBitir(yapan, no);
            case HATA_BILDIR -> uretim.hataBildir(yapan, no, ACIKLAMA);
            case TAMIR_BITIR -> uretim.tamiriBitir(yapan, no);
            case KONTROL_YOK -> uretim.kontrolSonucuGir(yapan, no, HataTuru.YOK, "");
            case KONTROL_KAYNAK -> uretim.kontrolSonucuGir(yapan, no, HataTuru.KAYNAK, ACIKLAMA);
            case KONTROL_BOYA -> uretim.kontrolSonucuGir(yapan, no, HataTuru.BOYA, ACIKLAMA);
            case KONTROL_MONTAJ -> uretim.kontrolSonucuGir(yapan, no, HataTuru.MONTAJ, ACIKLAMA);
            case TESLIM_ET -> siparis.teslimEt(patron, no);
        }
    }

    private static Usta usta(String istasyon) {
        return new Usta("Demo " + istasyon, "U", "demo", istasyon);
    }

    private record Bildirim(Musteri musteri, String mesaj) { }
}
