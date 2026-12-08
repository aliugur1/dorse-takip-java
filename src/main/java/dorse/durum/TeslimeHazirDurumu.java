package dorse.durum;

import dorse.model.Dorse;

public class TeslimeHazirDurumu extends DorseDurumu {
    @Override public String ad() { return "Teslime Hazır"; }

    /** teslimEdildi / teslim tarihini kaydet, siparişi kapat */
    @Override
    public DorseDurumu teslimEdildi(Dorse d) {
        d.teslimTarihiniKaydet();
        return new TeslimEdildiDurumu();
    }
}
