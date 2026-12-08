public class IsKaydi {
  private Istasyon istasyon;
  private int sureGun;

  public IsKaydi(Istasyon istasyon, int sureGun) {
    this.istasyon = istasyon;
    this.sureGun = sureGun;
  }

  public Istasyon getIstasyon() { return istasyon; }
  public int sure() { return sureGun; }

  public int gecikme() {
    int fark = sureGun - istasyon.getHedefSureGun();
    return Math.max(0, fark);
  }
}
