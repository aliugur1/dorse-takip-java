package dorse.servis;

import dorse.bildirim.BildirimServisi;
import dorse.model.Atolye;
import dorse.model.Dorse;
import dorse.model.DorseBuilder;
import dorse.model.Musteri;
import dorse.model.Patron;
import dorse.model.Takvim;
import dorse.veri.BellekVeriDeposu;

import java.util.List;

/** Sipariş açma (G1) ve teslim (G9) iş akışları. Yalnızca Patron çağırabilir. */
public class SiparisServisi {
    private final BellekVeriDeposu depo;
    private final Atolye atolye;
    private final BildirimServisi bildirimServisi;

    public SiparisServisi(BellekVeriDeposu depo, Atolye atolye, BildirimServisi bildirimServisi) {
        this.depo = depo;
        this.atolye = atolye;
        this.bildirimServisi = bildirimServisi;
    }

    /** siparişAçıldı / müşteriye takip kodu gönder */
    public Dorse siparisAc(Patron patron, DorseBuilder builder) {
        Dorse d = builder.kimlik(depo.sonrakiSiparisNo(), depo.sonrakiTakipKodu(), Takvim.bugun()).build();
        d.baglan(atolye, bildirimServisi);
        depo.dorseEkle(d);
        d.musteriyeBildir("Siparişiniz alındı. Takip kodunuz: " + d.getTakipKodu());
        return d;
    }

    public Dorse teslimEt(Patron patron, String siparisNo) {
        Dorse d = depo.dorseBul(siparisNo);
        d.teslimEdildi();
        return d;
    }

    public List<Musteri> musteriler() { return depo.getMusteriler(); }
}
