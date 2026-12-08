public class SureRaporuPdf extends Rapor {
  public SureRaporuPdf(Dorse d) { super(d); }

  @Override
  public String olustur() {
    String no = dorse.getSiparisNo();
    String s = "== SÜRE RAPORU " + no + " ==\n";
    s += pdfSatir("İstasyon", "Gün");
    for (IsKaydi k : dorse.getIsKayitlari())
      s += pdfSatir(k.getIstasyon().getAd(),
        "" + k.sure());
    s += pdfSatir("TOPLAM",
        "" + dorse.toplamSure());
    return s;
  }

  private String pdfSatir(String... hucreler) {
    String s = "";
    for (String h : hucreler)
      s += String.format("%-13s", h);
    return s.stripTrailing() + "\n";
  }
}
