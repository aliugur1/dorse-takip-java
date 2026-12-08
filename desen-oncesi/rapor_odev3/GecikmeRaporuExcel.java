public class GecikmeRaporuExcel extends Rapor {
  public GecikmeRaporuExcel(Dorse d) { super(d); }

  @Override
  public String olustur() {
    String no = dorse.getSiparisNo();
    String s = "GECİKME RAPORU " + no + "\n";
    s += excelSatir("İstasyon", "Hedef",
        "Gerçek", "Gecikme");
    for (IsKaydi k : dorse.getIsKayitlari()) {
      if (k.gecikme() == 0) continue;
      Istasyon i = k.getIstasyon();
      s += excelSatir(i.getAd(),
        "" + i.getHedefSureGun(),
        "" + k.sure(), "+" + k.gecikme());
    }
    return s;
  }

  private String excelSatir(String... hucreler) {
    return String.join(";", hucreler) + "\n";
  }
}
