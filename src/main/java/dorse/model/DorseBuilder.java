package dorse.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Builder deseni (yaratıcı): dorse siparişi adım adım kurulur, kurallar build() içinde
 * tek yerde denetlenir. Kurallara uymayan bir Dorse nesnesi hiç oluşmaz.
 */
public class DorseBuilder {
    private static final Locale TR = Locale.forLanguageTag("tr-TR");

    private Musteri musteri;
    private DorseTipi tip;
    private int dingilSayisi;
    private double kasaBoyuM;
    private final Set<Opsiyon> opsiyonlar = EnumSet.noneOf(Opsiyon.class);
    private String renk = "Gri";
    private String siparisNo;
    private String takipKodu;
    private LocalDate siparisTarihi;

    public DorseBuilder musteri(Musteri m) { this.musteri = m; return this; }
    public DorseBuilder tip(DorseTipi t) { this.tip = t; return this; }
    public DorseBuilder dingilSayisi(int n) { this.dingilSayisi = n; return this; }
    public DorseBuilder kasaBoyu(double metre) { this.kasaBoyuM = metre; return this; }
    public DorseBuilder opsiyon(Opsiyon o) { this.opsiyonlar.add(o); return this; }
    public DorseBuilder renk(String r) { this.renk = r; return this; }

    /** Sipariş numarası, takip kodu ve tarih SiparisServisi tarafından verilir. */
    public DorseBuilder kimlik(String siparisNo, String takipKodu, LocalDate tarih) {
        this.siparisNo = siparisNo;
        this.takipKodu = takipKodu;
        this.siparisTarihi = tarih;
        return this;
    }

    /** Tüm kuralları denetler; ihlal yoksa boş liste döner. */
    public List<String> dogrula() {
        List<String> hatalar = new ArrayList<>();
        if (musteri == null) hatalar.add("müşteri seçilmedi");
        if (tip == null) {
            hatalar.add("dorse tipi seçilmedi");
        } else {
            if (dingilSayisi < tip.getEnAzDingil() || dingilSayisi > tip.getEnCokDingil()) {
                hatalar.add(tip.getAd() + " için dingil sayısı " + tip.getEnAzDingil() + "-"
                        + tip.getEnCokDingil() + " olmalı (girilen: " + dingilSayisi + ")");
            }
            if (kasaBoyuM < tip.getEnKisaKasaM() || kasaBoyuM > tip.getEnUzunKasaM()) {
                hatalar.add(String.format(TR, "%s için kasa boyu %.1f-%.1f m olmalı (girilen: %.1f)",
                        tip.getAd(), tip.getEnKisaKasaM(), tip.getEnUzunKasaM(), kasaBoyuM));
            }
            for (Opsiyon o : opsiyonlar) {
                if (!o.uygunMu(tip)) hatalar.add(o.getAd() + " " + tip.getAd() + " dorseye takılamaz");
            }
            if (tip == DorseTipi.DAMPERLI && !opsiyonlar.contains(Opsiyon.HIDROLIK_SILINDIR)) {
                hatalar.add("damperli dorse hidrolik silindirsiz üretilemez");
            }
        }
        if (renk == null || renk.isBlank()) hatalar.add("renk boş olamaz");
        if (siparisNo == null || takipKodu == null) hatalar.add("sipariş numarası atanmadı");
        return hatalar;
    }

    public Dorse build() {
        List<String> hatalar = dogrula();
        if (!hatalar.isEmpty()) {
            throw new GecersizIslemHatasi("Sipariş oluşturulamadı: " + String.join("; ", hatalar) + ".");
        }
        return new Dorse(this);
    }

    Musteri getMusteri() { return musteri; }
    DorseTipi getTip() { return tip; }
    int getDingilSayisi() { return dingilSayisi; }
    double getKasaBoyuM() { return kasaBoyuM; }
    Set<Opsiyon> getOpsiyonlar() { return opsiyonlar; }
    String getRenk() { return renk; }
    String getSiparisNo() { return siparisNo; }
    String getTakipKodu() { return takipKodu; }
    LocalDate getSiparisTarihi() { return siparisTarihi; }
}
