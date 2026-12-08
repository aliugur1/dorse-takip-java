package dorse.model;

import java.time.LocalDate;

/**
 * Atölyenin simülasyon takvimi. Aşama süreleri gün cinsinden olduğu için gerçek saat yerine
 * elle ilerletilen bir gün sayacı kullanılır; demo ve konsol menüsü günü ileri alabilir.
 */
public final class Takvim {
    private static final LocalDate BASLANGIC = LocalDate.of(2026, 11, 2);
    private static LocalDate bugun = BASLANGIC;

    private Takvim() { }

    public static LocalDate bugun() { return bugun; }

    public static void ileri(int gun) {
        if (gun < 0) throw new IllegalArgumentException("Takvim geri alınamaz.");
        bugun = bugun.plusDays(gun);
    }

    public static void sifirla() { bugun = BASLANGIC; }
}
