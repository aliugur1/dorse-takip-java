package dorse.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Bir dorsenin bir istasyondan bir kez geçişi: kim yaptı, ne zaman başladı, ne zaman bitti. */
public class IsKaydi {
    private final Istasyon istasyon;
    private final Calisan yapan;
    private final LocalDate baslangic;
    private LocalDate bitis;

    public IsKaydi(Istasyon istasyon, Calisan yapan, LocalDate baslangic) {
        this.istasyon = istasyon;
        this.yapan = yapan;
        this.baslangic = baslangic;
    }

    public void bitir(LocalDate tarih) {
        this.bitis = tarih;
    }

    public boolean acikMi() {
        return bitis == null;
    }

    /** Gün cinsinden süre; iş sürüyorsa bugüne kadar geçen gün. */
    public int sure() {
        LocalDate son = (bitis != null) ? bitis : Takvim.bugun();
        return (int) ChronoUnit.DAYS.between(baslangic, son);
    }

    public Istasyon getIstasyon() { return istasyon; }
    public Calisan getYapan() { return yapan; }
    public LocalDate getBaslangic() { return baslangic; }
    public LocalDate getBitis() { return bitis; }
}
