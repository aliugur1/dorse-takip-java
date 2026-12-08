public class GecikmeRaporuPdf extends Rapor {
  public GecikmeRaporuPdf(Dorse d) { super(d); }

  @Override
  public String olustur() {
    String no = dorse.getSiparisNo();
    String s = "== GECİKME RAPORU " + no + " ==\n";
    s += pdfSatir("İstasyon", "Hedef",
        "Gerçek", "Gecikme");
    for (IsKaydi k : dorse.getIsKayitlari()) {
      if (k.gecikme() == 0) continue;
      Istasyon i = k.getIstasyon();
      s += pdfSatir(i.getAd(),
        "" + i.getHedefSureGun(),
        "" + k.sure(), "+" + k.gecikme());
    }
    return s;
  }

  private String pdfSatir(String... hucreler) {
    String s = "";
    for (String h : hucreler)
      s += String.format("%-13s", h);
    return s.stripTrailing() + "\n";
  }
}
