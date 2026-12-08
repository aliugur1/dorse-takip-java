package dorse.model;

/**
 * Builder deseninde Director rolü: atölyenin sık ürettiği standart dorseleri
 * aynı adım sırasıyla kurar. Patron şablonu seçip üzerine opsiyon ekleyebilir.
 */
public class SiparisSablonu {

    public DorseBuilder standartDamperli(DorseBuilder b, Musteri m) {
        return b.musteri(m).tip(DorseTipi.DAMPERLI).dingilSayisi(3).kasaBoyu(9.5)
                .opsiyon(Opsiyon.HIDROLIK_SILINDIR).opsiyon(Opsiyon.HARDOX_KASA).renk("Kırmızı");
    }

    public DorseBuilder standartLowbed(DorseBuilder b, Musteri m) {
        return b.musteri(m).tip(DorseTipi.LOWBED).dingilSayisi(4).kasaBoyu(12.0)
                .opsiyon(Opsiyon.ARAC_RAMPASI).renk("Sarı");
    }

    public DorseBuilder standartTenteli(DorseBuilder b, Musteri m) {
        return b.musteri(m).tip(DorseTipi.TENTELI).dingilSayisi(3).kasaBoyu(13.6)
                .opsiyon(Opsiyon.YAN_BRANDA).renk("Mavi");
    }
}
