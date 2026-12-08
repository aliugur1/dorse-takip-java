public class OrnekVeri {
  // Ödev 1 alternatif akış: boya rötuşu, 15 gün
  public static Dorse damperliDorse() {
    Dorse d = new Dorse("D-2026-014");
    ekle(d, "Pres-Lazer", 2, 2);
    ekle(d, "Kaynak", 7, 7);
    ekle(d, "Kumlama", 1, 1);
    ekle(d, "Boya", 1, 2);       // hedef 1, gerçek 2
    ekle(d, "Montaj", 2, 2);
    ekle(d, "Son Kontrol", 1, 1);
    return d;
  }

  private static void ekle(Dorse d, String ad,
                           int hedef, int gercek) {
    Istasyon i = new Istasyon(ad, hedef);
    d.isKaydiEkle(new IsKaydi(i, gercek));
  }
}
