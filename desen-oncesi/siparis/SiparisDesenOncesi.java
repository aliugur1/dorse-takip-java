/**
 * DESEN ÖNCESİ (Builder uygulanmadan): dorse siparişi teleskop kurucularla oluşturulur.
 * Sorunlar: (1) true/false dizisinin hangi opsiyona ait olduğu çağrıdan okunamaz,
 * (2) her yeni opsiyon yeni bir kurucu ve yeni bir parametre ister,
 * (3) kurallar kurucuya değil ekrana yazıldığı için başka bir yerden kurallara aykırı
 *     nesne oluşturulabilir.
 */
public class SiparisDesenOncesi {
    private final String musteri;
    private final String tip;
    private final int dingilSayisi;
    private final double kasaBoyuM;
    private final String renk;
    private final boolean hidrolikSilindir;
    private final boolean hardoxKasa;
    private final boolean aracRampasi;
    private final boolean stepne;

    public SiparisDesenOncesi(String musteri, String tip, int dingilSayisi, double kasaBoyuM) {
        this(musteri, tip, dingilSayisi, kasaBoyuM, "Gri");
    }

    public SiparisDesenOncesi(String musteri, String tip, int dingilSayisi, double kasaBoyuM, String renk) {
        this(musteri, tip, dingilSayisi, kasaBoyuM, renk, false, false, false, false);
    }

    public SiparisDesenOncesi(String musteri, String tip, int dingilSayisi, double kasaBoyuM, String renk,
                              boolean hidrolikSilindir, boolean hardoxKasa, boolean aracRampasi, boolean stepne) {
        this.musteri = musteri;
        this.tip = tip;
        this.dingilSayisi = dingilSayisi;
        this.kasaBoyuM = kasaBoyuM;
        this.renk = renk;
        this.hidrolikSilindir = hidrolikSilindir;
        this.hardoxKasa = hardoxKasa;
        this.aracRampasi = aracRampasi;
        this.stepne = stepne;
    }

    public String ozet() {
        return musteri + " " + tip + " " + dingilSayisi + " dingil " + kasaBoyuM + " m " + renk
                + (hidrolikSilindir ? " +hidrolik" : "") + (hardoxKasa ? " +hardox" : "")
                + (aracRampasi ? " +rampa" : "") + (stepne ? " +stepne" : "");
    }

    /** Kurallar sipariş ekranında denetlenir; demo veya servis kurucuyu doğrudan çağırırsa denetim olmaz. */
    static SiparisDesenOncesi ekrandanAl(String musteri, String tip, int dingil, double kasa) {
        if (tip.equals("LOWBED") && (dingil < 3 || dingil > 4)) throw new IllegalArgumentException("dingil");
        if (tip.equals("DAMPERLI") && (dingil < 2 || dingil > 3)) throw new IllegalArgumentException("dingil");
        return new SiparisDesenOncesi(musteri, tip, dingil, kasa, "Kırmızı", tip.equals("DAMPERLI"), false, false, false);
    }

    public static void main(String[] args) {
        // Okunması zor çağrı: hangi true hangi opsiyon?
        SiparisDesenOncesi a = new SiparisDesenOncesi("Örnek Nakliyat", "DAMPERLI", 3, 9.5, "Kırmızı",
                true, true, false, false);
        // Kurallara aykırı nesne: 2 dingilli, 9,5 m lowbed üzerinde hardox kasa. Hiçbir yer itiraz etmez.
        SiparisDesenOncesi b = new SiparisDesenOncesi("Örnek Lojistik", "LOWBED", 2, 9.5, "Sarı",
                false, true, false, false);
        System.out.println(a.ozet());
        System.out.println(b.ozet() + "   <- geçersiz ama oluştu");
    }
}
