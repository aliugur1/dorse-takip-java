package dorse.durum;

/** Tek bitiş durumu: üretim kişiye özel olduğu için iptal durumu yoktur (G8). */
public class TeslimEdildiDurumu extends DorseDurumu {
    @Override public String ad() { return "Teslim Edildi"; }
    @Override public boolean sonDurumMu() { return true; }
}
