package dorse;

import dorse.bildirim.BildirimServisi;
import dorse.bildirim.EpostaBildirim;
import dorse.bildirim.SmsBildirim;
import dorse.gui.AnaPencere;
import dorse.model.Atolye;
import dorse.servis.KimlikServisi;
import dorse.servis.RaporServisi;
import dorse.servis.SiparisServisi;
import dorse.servis.TakipServisi;
import dorse.servis.UretimServisi;
import dorse.ui.DemoSenaryosu;
import dorse.ui.KonsolArayuzu;
import dorse.veri.BellekVeriDeposu;
import dorse.veri.OrnekVeri;

import java.awt.GraphicsEnvironment;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Arrays;

/**
 * Giriş noktası. Nesneler burada kurulur ve birbirine bağlanır.
 * java -cp target/classes dorse.Uygulama           grafik arayüz (pencere)
 * java -cp target/classes dorse.Uygulama --konsol  konsol menüsü
 * java -cp target/classes dorse.Uygulama --demo    rapordaki demo akışı
 * -Dbildirim.kanali=EPOSTA             bildirimleri e-postayla gönder
 */
public class Uygulama {
    public static void main(String[] args) {
        System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8));

        String kanal = System.getProperty("bildirim.kanali", "SMS");
        BildirimServisi bildirim = kanal.equalsIgnoreCase("EPOSTA") ? new EpostaBildirim() : new SmsBildirim();

        Atolye atolye = OrnekVeri.atolye();
        BellekVeriDeposu depo = new BellekVeriDeposu();
        OrnekVeri.yukle(depo);

        KimlikServisi kimlik = new KimlikServisi(depo);
        SiparisServisi siparis = new SiparisServisi(depo, atolye, bildirim);
        UretimServisi uretim = new UretimServisi(depo, atolye);
        TakipServisi takip = new TakipServisi(depo, atolye);
        RaporServisi rapor = new RaporServisi();
        Path ciktiKlasoru = Path.of("ciktilar");

        if (Arrays.asList(args).contains("--demo")) {
            new DemoSenaryosu(kimlik, siparis, uretim, takip, rapor, ciktiKlasoru).calistir();
        } else if (Arrays.asList(args).contains("--konsol") || GraphicsEnvironment.isHeadless()) {
            new KonsolArayuzu(kimlik, siparis, uretim, takip, rapor, ciktiKlasoru).baslat();
        } else {
            AnaPencere.ac(kimlik, siparis, uretim, takip, rapor, ciktiKlasoru);
        }
    }
}
