import java.util.ArrayList;
import java.util.List;

public class Dorse {
  private String siparisNo;
  private List<IsKaydi> kayitlar = new ArrayList<>();

  public Dorse(String siparisNo) {
    this.siparisNo = siparisNo;
  }

  public void isKaydiEkle(IsKaydi k) {
    kayitlar.add(k);
  }
  public String getSiparisNo() { return siparisNo; }
  public List<IsKaydi> getIsKayitlari() {
    return kayitlar;
  }

  public int toplamSure() {
    int toplam = 0;
    for (IsKaydi k : kayitlar) toplam += k.sure();
    return toplam;
  }
}
