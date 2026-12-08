import dorse.rapor.RaporCiktisi;

/** NFR2 genişletme testi: yeni çıktı biçimi. Mevcut hiçbir sınıf değişmez. */
public class HtmlCikti implements RaporCiktisi {
    @Override
    public String baslik(String metin) { return "<h3>" + metin + "</h3>\n"; }

    @Override
    public String satir(String... hucreler) {
        return "<tr><td>" + String.join("</td><td>", hucreler) + "</td></tr>\n";
    }

    @Override
    public String uzanti() { return "html"; }
}
