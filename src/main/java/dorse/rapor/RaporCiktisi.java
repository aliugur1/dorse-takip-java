package dorse.rapor;

/** Bridge deseninde Implementor: raporun nasıl biçimlendirileceği. */
public interface RaporCiktisi {
    String baslik(String metin);
    String satir(String... hucreler);
    String uzanti();
}
