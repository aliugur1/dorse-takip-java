public class SureRaporuExcel extends Rapor {
  public SureRaporuExcel(Dorse d) { super(d); }

  @Override
  public String olustur() {
    String no = dorse.getSiparisNo();
    String s = "SÜRE RAPORU " + no + "\n";
    s += excelSatir("İstasyon", "Gün");
    for (IsKaydi k : dorse.getIsKayitlari())
      s += excelSatir(k.getIstasyon().getAd(),
        "" + k.sure());
    s += excelSatir("TOPLAM",
        "" + dorse.toplamSure());
    return s;
  }

  private String excelSatir(String... hucreler) {
    return String.join(";", hucreler) + "\n";
  }
}
