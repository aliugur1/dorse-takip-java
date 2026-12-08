package dorse.rapor;

/** Konsolda okunacak hizalı tablo. */
public class EkranCikti implements RaporCiktisi {
    @Override
    public String baslik(String metin) {
        return "> " + metin + "\n";
    }

    @Override
    public String satir(String... hucreler) {
        StringBuilder s = new StringBuilder("|");
        for (String h : hucreler) s.append(String.format(" %-13s|", h));
        return s.append("\n").toString();
    }

    @Override
    public String uzanti() { return "txt"; }
}
