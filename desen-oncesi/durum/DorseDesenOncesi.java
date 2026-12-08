/**
 * DESEN ÖNCESİ (State uygulanmadan): Ödev 2'deki DorseDurumu enum'u ve durumDegistir() ile
 * yazılan ilk sürüm. Her olay metodu aynı switch'i tekrar eder; yeni bir durum eklemek
 * (örneğin "Kumlama Tamirinde") bütün metotların elden geçmesi demektir.
 */
public class DorseDesenOncesi {

    enum DorseDurumu {
        SIPARIS_ALINDI, PRES_LAZERDE, KAYNAKTA, KUMLAMADA, BOYADA, MONTAJDA,
        SON_KONTROLDE, KAYNAK_TAMIRINDE, TESLIME_HAZIR, TESLIM_EDILDI
    }

    enum HataTuru { YOK, KAYNAK, BOYA, MONTAJ }

    private DorseDurumu durum = DorseDurumu.SIPARIS_ALINDI;
    private boolean montajIsiVar = true;
    private boolean acikIsVar = false;

    public void durumDegistir(DorseDurumu yeni) {   // her geçişe izin verir: kural yok
        this.durum = yeni;
    }

    public void isBitti() {
        switch (durum) {
            case PRES_LAZERDE: durum = DorseDurumu.KAYNAKTA; break;
            case KAYNAKTA: durum = DorseDurumu.KUMLAMADA; break;
            case KUMLAMADA: durum = DorseDurumu.BOYADA; break;
            case BOYADA:
                durum = montajIsiVar ? DorseDurumu.MONTAJDA : DorseDurumu.SON_KONTROLDE;
                break;
            case MONTAJDA: montajIsiVar = false; durum = DorseDurumu.SON_KONTROLDE; break;
            default: throw new IllegalStateException(durum + " durumunda iş bitirilemez.");
        }
        // süreyi kaydet, müşteriye bildir ... her case için ayrıca yazılmalı
    }

    public void hataBildir(HataTuru tur) {
        if (durum == DorseDurumu.BOYADA && tur == HataTuru.KAYNAK && !acikIsVar) {   // aynı karşılaştırma
            durum = DorseDurumu.KAYNAK_TAMIRINDE;
        } else {
            throw new IllegalStateException(durum + " durumunda hata bildirilemez.");
        }
    }

    public void kontrolTamamlandi(HataTuru sonuc) {
        if (durum != DorseDurumu.SON_KONTROLDE) {                                      // aynı karşılaştırma
            throw new IllegalStateException(durum + " durumunda kontrol yapılamaz.");
        }
        switch (sonuc) {
            case YOK: durum = DorseDurumu.TESLIME_HAZIR; break;
            case KAYNAK: durum = DorseDurumu.KAYNAK_TAMIRINDE; break;
            case BOYA: durum = DorseDurumu.BOYADA; break;
            default: montajIsiVar = true; durum = DorseDurumu.MONTAJDA;
        }
    }

    public void teslimEt() {
        if (durum != DorseDurumu.TESLIME_HAZIR) {                                      // aynı karşılaştırma
            throw new IllegalStateException(durum + " durumunda teslim edilemez.");
        }
        durum = DorseDurumu.TESLIM_EDILDI;
    }

    public String isinIstasyonu() {   // iş listesi için dördüncü switch
        switch (durum) {
            case SIPARIS_ALINDI: case PRES_LAZERDE: return "Pres-Lazer";
            case KAYNAKTA: case KAYNAK_TAMIRINDE: return "Kaynak";
            case KUMLAMADA: return "Kumlama";
            case BOYADA: return "Boya";
            case MONTAJDA: return "Montaj";
            case SON_KONTROLDE: return "Son Kontrol";
            default: return null;
        }
    }
}
