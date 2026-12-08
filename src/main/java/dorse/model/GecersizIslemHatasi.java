package dorse.model;

/** İş kuralına aykırı bir işlem denendiğinde fırlatılır (durum, yetki, geçersiz sipariş). */
public class GecersizIslemHatasi extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public GecersizIslemHatasi(String mesaj) {
        super(mesaj);
    }
}
