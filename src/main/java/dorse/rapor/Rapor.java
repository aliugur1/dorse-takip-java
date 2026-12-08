package dorse.rapor;

import dorse.model.Dorse;

/** Bridge deseninde Abstraction: raporun ne anlattığı. Biçim köprü üzerinden cikti'ya bırakılır. */
public abstract class Rapor {
    protected final Dorse dorse;
    protected final RaporCiktisi cikti;   // köprü

    protected Rapor(Dorse dorse, RaporCiktisi cikti) {
        this.dorse = dorse;
        this.cikti = cikti;
    }

    public abstract String olustur();

    public String dosyaAdi() {
        return getClass().getSimpleName() + "_" + dorse.getSiparisNo() + "." + cikti.uzanti();
    }
}
