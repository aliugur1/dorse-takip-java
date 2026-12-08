package dorse.bildirim;

import dorse.model.Musteri;

/** SMS sağlayıcısını taklit eder: gerçek gönderim yerine konsola yazar. */
public class SmsBildirim implements BildirimServisi {
    @Override
    public void gonder(Musteri alici, String mesaj) {
        System.out.println("[SMS] " + alici.getTelefon() + " <- " + mesaj);
    }
}
