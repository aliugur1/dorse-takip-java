package dorse.model;

import dorse.bildirim.BildirimServisi;
import dorse.durum.DorseDurumu;
import dorse.durum.SiparisAlindiDurumu;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.StringJoiner;

/**
 * Takip edilen dorse. State deseninde Context rolündedir: olaylar (işBitti, kontrolTamamlandı ...)
 * o anki durum nesnesine devredilir, durum nesnesi bir sonraki durumu döndürür.
 * Nesne yalnızca DorseBuilder.build() ile oluşturulabilir (Builder deseni).
 */
public class Dorse {
    public static final DateTimeFormatter TARIH_BICIMI = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final Locale TR = Locale.forLanguageTag("tr-TR");

    private final String siparisNo;
    private final String takipKodu;
    private final Musteri musteri;
    private final DorseTipi tip;
    private final int dingilSayisi;
    private final double kasaBoyuM;
    private final Set<Opsiyon> opsiyonlar;
    private final String renk;
    private final LocalDate siparisTarihi;
    private LocalDate teslimTarihi;

    private DorseDurumu durum = new SiparisAlindiDurumu();
    private boolean montajIsiVar = true;
    private final List<IsKaydi> isKayitlari = new ArrayList<>();
    private final List<HataKaydi> hataKayitlari = new ArrayList<>();

    private Atolye atolye;
    private BildirimServisi bildirimServisi;

    /** Yalnızca DorseBuilder çağırır; kurallar build() içinde denetlenmiştir. */
    Dorse(DorseBuilder b) {
        this.siparisNo = b.getSiparisNo();
        this.takipKodu = b.getTakipKodu();
        this.musteri = b.getMusteri();
        this.tip = b.getTip();
        this.dingilSayisi = b.getDingilSayisi();
        this.kasaBoyuM = b.getKasaBoyuM();
        this.opsiyonlar = Collections.unmodifiableSet(EnumSet.copyOf(b.getOpsiyonlar()));
        this.renk = b.getRenk();
        this.siparisTarihi = b.getSiparisTarihi();
    }

    /** Siparişin üretime bağlandığı atölye ve müşteri bildirim kanalı. */
    public void baglan(Atolye atolye, BildirimServisi bildirimServisi) {
        this.atolye = atolye;
        this.bildirimServisi = bildirimServisi;
    }

    // ---- Olaylar: State Machine diyagramındaki olay adlarıyla aynıdır ----

    public void iseBaslandi(Calisan yapan) { durum = durum.iseBaslandi(this, yapan); }

    public void isBitti() { durum = durum.isBitti(this); }

    public void hataBildirildi(HataTuru tur, String aciklama, Calisan bildiren) {
        durum = durum.hataBildirildi(this, tur, aciklama, bildiren);
    }

    public void tamirBitti() { durum = durum.tamirBitti(this); }

    public void kontrolTamamlandi(HataTuru sonuc, String aciklama, Calisan kontrolcu) {
        durum = durum.kontrolTamamlandi(this, sonuc, aciklama, kontrolcu);
    }

    public void teslimEdildi() { durum = durum.teslimEdildi(this); }

    // ---- Eylemler: geçişlerde durum sınıflarının çağırdığı işlemler ----

    /** "başlangıç saatini kaydet" */
    public void isKaydiAc(String istasyonAdi, Calisan yapan) {
        isKayitlari.add(new IsKaydi(atolye.istasyon(istasyonAdi), yapan, Takvim.bugun()));
    }

    /** "süreyi kaydet": açık iş kaydını bugünün tarihiyle kapatır. */
    public IsKaydi sureyiKaydet() {
        IsKaydi acik = acikIsKaydi();
        if (acik == null) {
            throw new GecersizIslemHatasi(siparisNo + ": işe başlanmadan iş bitirilemez.");
        }
        acik.bitir(Takvim.bugun());
        return acik;
    }

    /** "hatayı kaydet" */
    public HataKaydi hatayiKaydet(HataTuru tur, String aciklama, Calisan bildiren) {
        HataKaydi h = new HataKaydi(tur, aciklama, Takvim.bugun(), bildiren);
        hataKayitlari.add(h);
        return h;
    }

    /** "müşteriye bildir" */
    public void musteriyeBildir(String mesaj) {
        bildirimServisi.gonder(musteri, siparisNo + " (" + takipKodu + "): " + mesaj);
    }

    /** "kaynakçıya / boyacıya / montajcıya / kontrolcüye bildir" */
    public void atolyeyeBildir(String alici, String mesaj) {
        atolye.duyur(alici, siparisNo + " " + mesaj);
    }

    /** "teslim tarihini kaydet" */
    public void teslimTarihiniKaydet() { this.teslimTarihi = Takvim.bugun(); }

    public void montajIsiniKapat() { this.montajIsiVar = false; }
    public void montajIsiniAc() { this.montajIsiVar = true; }

    // ---- Sorgular ----

    public IsKaydi acikIsKaydi() {
        for (IsKaydi k : isKayitlari) {
            if (k.acikMi()) return k;
        }
        return null;
    }

    public boolean acikIsVarMi() { return acikIsKaydi() != null; }

    public int toplamSure() {
        int toplam = 0;
        for (IsKaydi k : isKayitlari) toplam += k.sure();
        return toplam;
    }

    public String ozellikler() {
        StringJoiner sj = new StringJoiner(", ");
        for (Opsiyon o : opsiyonlar) sj.add(o.getAd());
        return String.format(TR, "%s, %d dingil, %.1f m, %s, opsiyon: %s",
                tip.getAd(), dingilSayisi, kasaBoyuM, renk, sj);
    }

    public String ozet() {
        return siparisNo + " | " + musteri.getAd() + " | " + tip.getAd() + " | " + durum.ad();
    }

    public String getSiparisNo() { return siparisNo; }
    public String getTakipKodu() { return takipKodu; }
    public Musteri getMusteri() { return musteri; }
    public DorseTipi getTip() { return tip; }
    public int getDingilSayisi() { return dingilSayisi; }
    public double getKasaBoyuM() { return kasaBoyuM; }
    public Set<Opsiyon> getOpsiyonlar() { return opsiyonlar; }
    public String getRenk() { return renk; }
    public LocalDate getSiparisTarihi() { return siparisTarihi; }
    public LocalDate getTeslimTarihi() { return teslimTarihi; }
    public DorseDurumu getDurum() { return durum; }
    public boolean montajIsiVarMi() { return montajIsiVar; }
    public List<IsKaydi> getIsKayitlari() { return Collections.unmodifiableList(isKayitlari); }
    public List<HataKaydi> getHataKayitlari() { return Collections.unmodifiableList(hataKayitlari); }
}
