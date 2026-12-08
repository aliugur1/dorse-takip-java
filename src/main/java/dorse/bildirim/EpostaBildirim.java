package dorse.bildirim;

import dorse.model.Musteri;

/** E-posta servisini taklit eder: gerçek gönderim yerine konsola yazar. */
public class EpostaBildirim implements BildirimServisi {
    @Override
    public void gonder(Musteri alici, String mesaj) {
        System.out.println("[E-posta] " + alici.getEposta() + " <- " + mesaj);
    }
}
