package dorse;

import dorse.model.Dorse;
import dorse.model.DorseBuilder;
import dorse.model.DorseTipi;
import dorse.model.GecersizIslemHatasi;
import dorse.model.Musteri;
import dorse.model.Opsiyon;
import dorse.model.Patron;
import dorse.model.SiparisSablonu;
import dorse.servis.SiparisServisi;
import dorse.veri.BellekVeriDeposu;
import dorse.veri.OrnekVeri;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static dorse.model.DorseTipi.*;
import static dorse.model.Opsiyon.*;
import static org.junit.jupiter.api.Assertions.*;

class SiparisKurallariTest {
    private final BellekVeriDeposu depo = new BellekVeriDeposu();
    private final List<String> bildirimler = new ArrayList<>();
    private final SiparisServisi siparis = new SiparisServisi(depo, OrnekVeri.atolye(),
            (musteri, mesaj) -> bildirimler.add(mesaj));
    private final Musteri musteri = new Musteri("Örnek müşteri", "0000 000 00 00", "musteri@example.com");
    private final Patron patron = new Patron("Demo patron", "P", "demo");

    @ParameterizedTest
    @CsvSource({"DAMPERLI,2,7", "DAMPERLI,3,10", "LOWBED,3,10", "LOWBED,4,14",
            "TENTELI,2,12", "TENTELI,3,13.6"})
    void dingilVeKasaBoyuSinirlariDahildir(DorseTipi tip, int dingil, double boy) {
        Dorse d = ac(uygunSiparis(tip, dingil, boy).opsiyon(STEPNE).opsiyon(TAKIM_DOLABI));
        assertEquals(tip, d.getTip());
        assertEquals(dingil, d.getDingilSayisi());
        assertEquals(boy, d.getKasaBoyuM());
        assertTrue(d.getOpsiyonlar().containsAll(Set.of(STEPNE, TAKIM_DOLABI)));
    }

    @ParameterizedTest
    @CsvSource({"DAMPERLI,1,8", "DAMPERLI,4,8", "DAMPERLI,2,6.9", "DAMPERLI,2,10.1",
            "LOWBED,2,12", "LOWBED,5,12", "LOWBED,3,9.9", "LOWBED,3,14.1",
            "TENTELI,1,13", "TENTELI,4,13", "TENTELI,2,11.9", "TENTELI,2,13.7",
            "LOWBED,3,Infinity", "LOWBED,3,-Infinity"})
    void aralikDisindaSiparisReddedilir(DorseTipi tip, int dingil, String boy) {
        siparisReddedilir(uygunSiparis(tip, dingil, Double.parseDouble(boy)));
    }

    @ParameterizedTest
    @CsvSource({"DAMPERLI,ARAC_RAMPASI", "DAMPERLI,GENISLETILEBILIR_TABLA", "DAMPERLI,YAN_BRANDA",
            "LOWBED,HARDOX_KASA", "LOWBED,HIDROLIK_SILINDIR", "LOWBED,YAN_BRANDA",
            "TENTELI,HARDOX_KASA", "TENTELI,HIDROLIK_SILINDIR", "TENTELI,ARAC_RAMPASI",
            "TENTELI,GENISLETILEBILIR_TABLA"})
    void tipeUygunOlmayanOpsiyonReddedilir(DorseTipi tip, Opsiyon yabanci) {
        DorseBuilder builder = standart(tip);
        siparisReddedilir(builder.opsiyon(yabanci));
    }

    static Stream<Arguments> zorunluAlanlar() {
        return Stream.of(
                Arguments.of("müşteri", (Consumer<DorseBuilder>) b -> b.musteri(null)),
                Arguments.of("tip", (Consumer<DorseBuilder>) b -> b.tip(null)),
                Arguments.of("dingil", (Consumer<DorseBuilder>) b -> b.dingilSayisi(0)),
                Arguments.of("renk yok", (Consumer<DorseBuilder>) b -> b.renk(null)),
                Arguments.of("renk boş", (Consumer<DorseBuilder>) b -> b.renk("  ")));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("zorunluAlanlar")
    void zorunluAlanEksikseReddedilir(String alan, Consumer<DorseBuilder> sil) {
        DorseBuilder builder = standart(LOWBED);
        sil.accept(builder);
        siparisReddedilir(builder);
    }

    @Test
    void damperliHidrolikSilindirsizAcilemez() {
        siparisReddedilir(new DorseBuilder().musteri(musteri).tip(DAMPERLI)
                .dingilSayisi(3).kasaBoyu(9).renk("Kırmızı"));
    }

    @Test
    void lowbedGenisletilebilirTablaAlabilir() {
        assertTrue(ac(standart(LOWBED).opsiyon(GENISLETILEBILIR_TABLA))
                .getOpsiyonlar().contains(GENISLETILEBILIR_TABLA));
    }

    @ParameterizedTest
    @EnumSource(DorseTipi.class)
    void directorSablonlariGecerliSiparisOlusturur(DorseTipi tip) {
        Dorse dorse = ac(standart(tip));
        var beklenen = switch (tip) {
            case DAMPERLI -> new Sablon(3, 9.5, "Kırmızı", Set.of(HIDROLIK_SILINDIR, HARDOX_KASA));
            case LOWBED -> new Sablon(4, 12.0, "Sarı", Set.of(ARAC_RAMPASI));
            case TENTELI -> new Sablon(3, 13.6, "Mavi", Set.of(YAN_BRANDA));
        };
        assertEquals(tip, dorse.getTip());
        assertEquals(beklenen, new Sablon(dorse.getDingilSayisi(), dorse.getKasaBoyuM(),
                dorse.getRenk(), dorse.getOpsiyonlar()));
        assertSame(musteri, dorse.getMusteri());
    }

    @Test
    void siparisServisiBenzersizKimlikVeTakipKoduAtar() {
        Dorse ilk = ac(standart(LOWBED));
        Dorse ikinci = ac(standart(LOWBED));
        assertNotEquals(ilk.getSiparisNo(), ikinci.getSiparisNo());
        assertNotEquals(ilk.getTakipKodu(), ikinci.getTakipKodu());
        assertEquals(List.of(ilk, ikinci), depo.tumDorseler());
    }

    @Test
    void javaNanKasaBoyunuKabulEder() {
        assertTrue(Double.isNaN(ac(standart(LOWBED).kasaBoyu(Double.NaN)).getKasaBoyuM()));
    }

    private DorseBuilder uygunSiparis(DorseTipi tip, int dingil, double boy) {
        DorseBuilder builder = new DorseBuilder().musteri(musteri).tip(tip)
                .dingilSayisi(dingil).kasaBoyu(boy).renk("Gri");
        return tip == DAMPERLI ? builder.opsiyon(HIDROLIK_SILINDIR) : builder;
    }

    private DorseBuilder standart(DorseTipi tip) {
        var director = new SiparisSablonu();
        var builder = new DorseBuilder();
        return switch (tip) {
            case DAMPERLI -> director.standartDamperli(builder, musteri);
            case LOWBED -> director.standartLowbed(builder, musteri);
            case TENTELI -> director.standartTenteli(builder, musteri);
        };
    }

    private Dorse ac(DorseBuilder builder) {
        return siparis.siparisAc(patron, builder);
    }

    private void siparisReddedilir(DorseBuilder builder) {
        assertThrows(GecersizIslemHatasi.class, () -> ac(builder));
        assertTrue(depo.tumDorseler().isEmpty());
        assertTrue(bildirimler.isEmpty());
    }

    private record Sablon(int dingil, double boy, String renk, Set<Opsiyon> opsiyonlar) { }
}
