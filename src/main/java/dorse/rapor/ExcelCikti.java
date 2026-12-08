package dorse.rapor;

/** Excel'in açabildiği noktalı virgülle ayrılmış (CSV) biçim. */
public class ExcelCikti implements RaporCiktisi {
    @Override
    public String baslik(String metin) {
        return metin + "\n";
    }

    @Override
    public String satir(String... hucreler) {
        return String.join(";", hucreler) + "\n";
    }

    @Override
    public String uzanti() { return "csv"; }
}
