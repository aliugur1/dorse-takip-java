package dorse.ui;

import dorse.model.Calisan;
import dorse.model.Dorse;
import dorse.model.DorseBuilder;
import dorse.model.DorseTipi;
import dorse.model.GecersizIslemHatasi;
import dorse.model.HataTuru;
import dorse.model.KaliteKontrolcu;
import dorse.model.Musteri;
import dorse.model.Opsiyon;
import dorse.model.Patron;
import dorse.model.SiparisSablonu;
import dorse.model.Takvim;
import dorse.model.Usta;
import dorse.model.Atolye;
import dorse.rapor.EkranCikti;
import dorse.rapor.ExcelCikti;
import dorse.rapor.GecikmeRaporu;
import dorse.rapor.Rapor;
import dorse.rapor.RaporCiktisi;
import dorse.rapor.SureRaporu;
import dorse.servis.KimlikServisi;
import dorse.servis.RaporServisi;
import dorse.servis.SiparisServisi;
import dorse.servis.TakipServisi;
import dorse.servis.UretimServisi;

import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

/** Menü tabanlı konsol arayüzü. Rol menüsü giriş yapan çalışanın türüne göre açılır. */
public class KonsolArayuzu {
    private final KimlikServisi kimlik;
    private final SiparisServisi siparis;
    private final UretimServisi uretim;
    private final TakipServisi takip;
    private final RaporServisi rapor;
    private final Path ciktiKlasoru;
    private final Scanner giris = new Scanner(System.in, "UTF-8");
    private final boolean yansit = System.console() == null;   // dosyadan beslenince girdiyi göster

    public KonsolArayuzu(KimlikServisi kimlik, SiparisServisi siparis, UretimServisi uretim,
                         TakipServisi takip, RaporServisi rapor, Path ciktiKlasoru) {
        this.kimlik = kimlik;
        this.siparis = siparis;
        this.uretim = uretim;
        this.takip = takip;
        this.rapor = rapor;
        this.ciktiKlasoru = ciktiKlasoru;
    }

    public void baslat() {
        System.out.println("=== Dorse Üretim Takip Sistemi ===");
        while (true) {
            System.out.println();
            System.out.println("Bugün: " + Takvim.bugun().format(Dorse.TARIH_BICIMI));
            String secim = sor("[1] Çalışan girişi  [2] Dorse takip (müşteri)  [3] Takvimi ilerlet  [0] Çıkış ");
            if (secim == null || secim.equals("0")) break;
            try {
                switch (secim) {
                    case "1": calisanOturumu(); break;
                    case "2": System.out.println(takip.durumSorgula(sor("Takip kodu: "))); break;
                    case "3":
                        Takvim.ileri(sayi(sor("Kaç gün: ")));
                        System.out.println("Bugün: " + Takvim.bugun().format(Dorse.TARIH_BICIMI));
                        break;
                    default: System.out.println("! Geçersiz seçim.");
                }
            } catch (GecersizIslemHatasi e) {
                System.out.println("! " + e.getMessage());
            }
        }
        System.out.println("Güle güle.");
    }

    private void calisanOturumu() {
        Calisan c = kimlik.calisanGirisi(sor("Sicil no: "), sor("Şifre: "));
        System.out.println("Hoş geldiniz, " + c.getAd() + " (" + c.rolAdi() + ").");
        if (c instanceof Patron) patronMenusu((Patron) c);
        else if (c instanceof KaliteKontrolcu) kontrolcuMenusu(c);
        else ustaMenusu((Usta) c);
    }

    // ---------------- Patron ----------------

    private void patronMenusu(Patron p) {
        while (true) {
            String s = sor("[1] Sipariş aç [2] Tüm dorseler [3] Süre raporu [4] Gecikme raporu [5] Teslim et [0] Çıkış yap ");
            if (s == null || s.equals("0")) return;
            try {
                switch (s) {
                    case "1": siparisAc(p); break;
                    case "2": for (Dorse d : takip.tumDorseler()) System.out.println(d.ozet()); break;
                    case "3": raporAl(p, true); break;
                    case "4": raporAl(p, false); break;
                    case "5": System.out.println(siparis.teslimEt(p, sor("Sipariş no: ")).ozet()); break;
                    default: System.out.println("! Geçersiz seçim.");
                }
            } catch (GecersizIslemHatasi e) {
                System.out.println("! " + e.getMessage());
            }
        }
    }

    private void siparisAc(Patron p) {
        List<Musteri> musteriler = siparis.musteriler();
        for (int i = 0; i < musteriler.size(); i++) {
            System.out.println((i + 1) + ") " + musteriler.get(i).getAd());
        }
        Musteri m = musteriler.get(aralik(sor("Müşteri: "), musteriler.size()) - 1);
        DorseBuilder b = new DorseBuilder();
        SiparisSablonu sablon = new SiparisSablonu();
        String tur = sor("[1] Standart damperli [2] Standart lowbed [3] Standart tenteli [4] Özel sipariş ");
        switch (tur) {
            case "1": sablon.standartDamperli(b, m); break;
            case "2": sablon.standartLowbed(b, m); break;
            case "3": sablon.standartTenteli(b, m); break;
            default:
                DorseTipi[] tipler = DorseTipi.values();
                for (int i = 0; i < tipler.length; i++) System.out.println((i + 1) + ") " + tipler[i].getAd());
                b.musteri(m).tip(tipler[aralik(sor("Tip: "), tipler.length) - 1])
                        .dingilSayisi(sayi(sor("Dingil sayısı: ")))
                        .kasaBoyu(ondalik(sor("Kasa boyu (m): ")))
                        .renk(sor("Renk: "));
        }
        Opsiyon[] ops = Opsiyon.values();
        StringBuilder liste = new StringBuilder();
        for (int i = 0; i < ops.length; i++) liste.append(i + 1).append(") ").append(ops[i].getAd()).append("  ");
        System.out.println(liste.toString().trim());
        String eklenecek = sor("Eklenecek opsiyonlar (virgülle, yoksa boş): ");
        if (eklenecek != null && !eklenecek.isBlank()) {
            for (String parca : eklenecek.split(",")) b.opsiyon(ops[aralik(parca.trim(), ops.length) - 1]);
        }
        Dorse d = siparis.siparisAc(p, b);
        System.out.println("Sipariş açıldı: " + d.ozet() + " | " + d.ozellikler());
    }

    private void raporAl(Patron p, boolean sure) {
        Dorse d = takip.dorse(sor("Sipariş no: "));
        String c = sor("Çıktı: [1] Ekran [2] Excel (CSV dosyası) ");
        RaporCiktisi cikti = "2".equals(c) ? new ExcelCikti() : new EkranCikti();
        Rapor r = sure ? new SureRaporu(d, cikti) : new GecikmeRaporu(d, cikti);
        if ("2".equals(c)) {
            System.out.println("Dosya yazıldı: " + rapor.dosyayaKaydet(p, r, ciktiKlasoru));
        } else {
            System.out.print(rapor.raporAl(p, r));
        }
    }

    // ---------------- Usta ----------------

    private void ustaMenusu(Usta u) {
        boolean boyaci = u.getUzmanlik().equals(Atolye.BOYA);
        boolean kaynakci = u.getUzmanlik().equals(Atolye.KAYNAK);
        String menu = "[1] İş listem [2] İşe başla [3] İşi bitir"
                + (boyaci ? " [4] Kaynak hatası bildir" : "")
                + (kaynakci ? " [5] Kaynak tamirini bitir" : "") + " [0] Çıkış yap ";
        while (true) {
            String s = sor(menu);
            if (s == null || s.equals("0")) return;
            try {
                switch (s) {
                    case "1": isListesi(u); break;
                    case "2": System.out.println(uretim.iseBasla(u, sor("Sipariş no: ")).ozet()); break;
                    case "3": System.out.println(uretim.isiBitir(u, sor("Sipariş no: ")).ozet()); break;
                    case "4":
                        if (!boyaci) { System.out.println("! Geçersiz seçim."); break; }
                        System.out.println(uretim.hataBildir(u, sor("Sipariş no: "), sor("Açıklama: ")).ozet());
                        break;
                    case "5":
                        if (!kaynakci) { System.out.println("! Geçersiz seçim."); break; }
                        System.out.println(uretim.tamiriBitir(u, sor("Sipariş no: ")).ozet());
                        break;
                    default: System.out.println("! Geçersiz seçim.");
                }
            } catch (GecersizIslemHatasi e) {
                System.out.println("! " + e.getMessage());
            }
        }
    }

    // ---------------- Kalite kontrolcü ----------------

    private void kontrolcuMenusu(Calisan k) {
        while (true) {
            String s = sor("[1] İş listem [2] Kontrole başla [3] Kontrol sonucu gir [0] Çıkış yap ");
            if (s == null || s.equals("0")) return;
            try {
                switch (s) {
                    case "1": isListesi(k); break;
                    case "2": System.out.println(uretim.iseBasla(k, sor("Sipariş no: ")).ozet()); break;
                    case "3":
                        String no = sor("Sipariş no: ");
                        HataTuru[] turler = HataTuru.values();
                        int t = sayi(sor("Sonuç: [0] Hata yok [1] Kaynak [2] Boya [3] Montaj "));
                        if (t < 0 || t >= turler.length) throw new GecersizIslemHatasi("Geçersiz sonuç.");
                        String aciklama = (t == 0) ? "" : sor("Hata açıklaması: ");
                        System.out.println(uretim.kontrolSonucuGir(k, no, turler[t], aciklama).ozet());
                        break;
                    default: System.out.println("! Geçersiz seçim.");
                }
            } catch (GecersizIslemHatasi e) {
                System.out.println("! " + e.getMessage());
            }
        }
    }

    private void isListesi(Calisan c) {
        List<Dorse> liste = takip.isListesi(c);
        if (liste.isEmpty()) System.out.println("İş listeniz boş.");
        for (Dorse d : liste) {
            String durum = d.acikIsVarMi() ? "çalışılıyor" : "bekliyor";
            System.out.println(d.ozet() + " | " + durum);
        }
    }

    // ---------------- Yardımcılar ----------------

    private String sor(String istem) {
        System.out.print(istem);
        if (!giris.hasNextLine()) {
            System.out.println();
            return null;
        }
        String satir = giris.nextLine().trim();
        if (yansit) System.out.println(satir);
        return satir;
    }

    private int sayi(String s) {
        try {
            return Integer.parseInt(s == null ? "" : s.trim());
        } catch (NumberFormatException e) {
            throw new GecersizIslemHatasi("Sayı bekleniyordu: " + s);
        }
    }

    private double ondalik(String s) {
        try {
            return Double.parseDouble(s == null ? "" : s.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new GecersizIslemHatasi("Sayı bekleniyordu: " + s);
        }
    }

    private int aralik(String s, int enFazla) {
        int n = sayi(s);
        if (n < 1 || n > enFazla) throw new GecersizIslemHatasi("1-" + enFazla + " arasında seçin.");
        return n;
    }
}
