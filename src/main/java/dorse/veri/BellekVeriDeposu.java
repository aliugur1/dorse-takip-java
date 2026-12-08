package dorse.veri;

import dorse.model.Calisan;
import dorse.model.Dorse;
import dorse.model.GecersizIslemHatasi;
import dorse.model.Musteri;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Bellek içi veri deposu. Uygulama kapanınca veri silinir (veri tabanı kapsam dışı). */
public class BellekVeriDeposu {
    private static final int ILK_SIPARIS_SIRASI = 14;   // Ödev 3'teki D-2026-014 ile devam
    private static final int ILK_TAKIP_KODU = 4821;

    private final Map<String, Dorse> dorseler = new LinkedHashMap<>();
    private final List<Calisan> calisanlar = new ArrayList<>();
    private final List<Musteri> musteriler = new ArrayList<>();

    public String sonrakiSiparisNo() {
        return String.format("D-2026-%03d", ILK_SIPARIS_SIRASI + dorseler.size());
    }

    public String sonrakiTakipKodu() {
        return "TK-" + (ILK_TAKIP_KODU + dorseler.size() * 7);
    }

    public void dorseEkle(Dorse d) { dorseler.put(d.getSiparisNo(), d); }

    public Dorse dorseBul(String siparisNo) {
        Dorse d = dorseler.get(siparisNo);
        if (d == null) throw new GecersizIslemHatasi(siparisNo + " numaralı sipariş bulunamadı.");
        return d;
    }

    public Dorse takipKoduIleBul(String takipKodu) {
        for (Dorse d : dorseler.values()) {
            if (d.getTakipKodu().equalsIgnoreCase(takipKodu)) return d;
        }
        return null;
    }

    public List<Dorse> tumDorseler() { return new ArrayList<>(dorseler.values()); }

    public void calisanEkle(Calisan c) { calisanlar.add(c); }

    public Calisan calisanBul(String sicilNo) {
        for (Calisan c : calisanlar) {
            if (c.getSicilNo().equalsIgnoreCase(sicilNo)) return c;
        }
        return null;
    }

    public List<Calisan> getCalisanlar() { return Collections.unmodifiableList(calisanlar); }

    public void musteriEkle(Musteri m) { musteriler.add(m); }

    public List<Musteri> getMusteriler() { return Collections.unmodifiableList(musteriler); }
}
