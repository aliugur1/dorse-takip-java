package dorse.bildirim;

import dorse.model.Musteri;

/** Müşteriye bildirim gönderen dış servisin arayüzü. Kanal değişince akış kodu değişmez. */
public interface BildirimServisi {
    void gonder(Musteri alici, String mesaj);
}
