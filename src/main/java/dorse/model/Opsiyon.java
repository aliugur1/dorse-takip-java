package dorse.model;

import java.util.EnumSet;
import java.util.Set;

/** Siparişe eklenebilen opsiyonlar; her opsiyon yalnızca uygun dorse tiplerine takılabilir. */
public enum Opsiyon {
    HIDROLIK_SILINDIR("Hidrolik silindir", EnumSet.of(DorseTipi.DAMPERLI)),
    HARDOX_KASA("Hardox kasa", EnumSet.of(DorseTipi.DAMPERLI)),
    ARAC_RAMPASI("Araç rampası", EnumSet.of(DorseTipi.LOWBED)),
    GENISLETILEBILIR_TABLA("Genişletilebilir tabla", EnumSet.of(DorseTipi.LOWBED)),
    YAN_BRANDA("Yan branda", EnumSet.of(DorseTipi.TENTELI)),
    STEPNE("Stepne", EnumSet.allOf(DorseTipi.class)),
    TAKIM_DOLABI("Takım dolabı", EnumSet.allOf(DorseTipi.class));

    private final String ad;
    private final Set<DorseTipi> uygunTipler;

    Opsiyon(String ad, Set<DorseTipi> uygunTipler) {
        this.ad = ad;
        this.uygunTipler = uygunTipler;
    }

    public String getAd() { return ad; }

    public boolean uygunMu(DorseTipi tip) {
        return uygunTipler.contains(tip);
    }
}
