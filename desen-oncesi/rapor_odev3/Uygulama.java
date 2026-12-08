public class Uygulama {
  public static void main(String[] args) {
    Dorse d = OrnekVeri.damperliDorse();
    Patron patron = new Patron();

    patron.raporYazdir(new SureRaporuPdf(d));
    patron.raporYazdir(new GecikmeRaporuExcel(d));
    patron.raporYazdir(new SureRaporuExcel(d));
    patron.raporYazdir(new GecikmeRaporuPdf(d));
  }
}
