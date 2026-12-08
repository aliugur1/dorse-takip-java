package dorse.model;

import java.time.LocalDate;

/** Boyacının veya kalite kontrolcünün bildirdiği hata. */
public class HataKaydi {
    private final HataTuru tur;
    private final String aciklama;
    private final LocalDate tarih;
    private final Calisan bildiren;

    public HataKaydi(HataTuru tur, String aciklama, LocalDate tarih, Calisan bildiren) {
        this.tur = tur;
        this.aciklama = aciklama;
        this.tarih = tarih;
        this.bildiren = bildiren;
    }

    public HataTuru getTur() { return tur; }
    public String getAciklama() { return aciklama; }
    public LocalDate getTarih() { return tarih; }
    public Calisan getBildiren() { return bildiren; }
}
