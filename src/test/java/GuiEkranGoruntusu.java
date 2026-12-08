import dorse.bildirim.SmsBildirim;
import dorse.gui.AnaPencere;
import dorse.model.Atolye;
import dorse.model.Calisan;
import dorse.model.HataTuru;
import dorse.servis.KimlikServisi;
import dorse.servis.RaporServisi;
import dorse.servis.SiparisServisi;
import dorse.servis.TakipServisi;
import dorse.servis.UretimServisi;
import dorse.veri.BellekVeriDeposu;
import dorse.veri.OrnekVeri;

import javax.imageio.ImageIO;
import javax.swing.AbstractButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.Component;
import java.awt.Container;
import java.awt.Frame;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.Window;
import java.io.File;
import java.nio.file.Path;

/**
 * Grafik arayüzün ekran görüntülerini alan sürücü (Xvfb üzerinde çalıştırılır).
 * Pencerede tıklanan her düğme gerçek düğmedir; diğer çalışanların aradaki işleri
 * aynı servis nesneleri üzerinden yapılır, pencere onları da gösterir.
 */
public class GuiEkranGoruntusu {
    static AnaPencere pencere;
    static Robot robot;
    static File klasor;

    public static void main(String[] args) throws Exception {
        klasor = new File(args.length > 0 ? args[0] : "ekran");
        klasor.mkdirs();
        Atolye atolye = OrnekVeri.atolye();
        BellekVeriDeposu depo = new BellekVeriDeposu();
        OrnekVeri.yukle(depo);
        KimlikServisi kimlik = new KimlikServisi(depo);
        SiparisServisi siparis = new SiparisServisi(depo, atolye, new SmsBildirim());
        UretimServisi uretim = new UretimServisi(depo, atolye);
        TakipServisi takip = new TakipServisi(depo, atolye);
        RaporServisi rapor = new RaporServisi();
        robot = new Robot();

        AnaPencere.ac(kimlik, siparis, uretim, takip, rapor, Path.of("ciktilar"));
        bekle(1500);
        for (Frame f : Frame.getFrames()) if (f instanceof AnaPencere) pencere = (AnaPencere) f;
        SwingUtilities.invokeAndWait(() -> pencere.setLocation(20, 20));
        bekle(500);

        // 1) Giriş ekranı
        yaz("sicil", "P-1");
        yaz("sifre", "1111");
        cek("g01_giris");
        tikla("girisButonu");

        // 2) Kurallara aykırı özel sipariş (Builder)
        sekme(1);
        sec("musteriSecimi", 0);
        sec("sablonSecimi", 3);
        secNesne("tipSecimi", dorse.model.DorseTipi.LOWBED);
        SwingUtilities.invokeAndWait(() -> ((JSpinner) bul("dingil")).setValue(2));
        yaz("kasaBoyu", "9,5");
        yaz("renk", "Sarı");
        isaret("ops_HARDOX_KASA", true);
        tiklaDiyalogla("siparisButonu", "g02_hatali_siparis");

        // 3) Şablonla iki geçerli sipariş
        isaret("ops_HARDOX_KASA", false);
        sec("sablonSecimi", 1);
        sec("musteriSecimi", 1);
        isaret("ops_STEPNE", true);
        bekle(200);
        // önce Örnek Nakliyat için standart damperli: D-2026-014
        sec("musteriSecimi", 0);
        sec("sablonSecimi", 0);
        isaret("ops_STEPNE", false);
        tikla("siparisButonu");
        sec("musteriSecimi", 1);
        sec("sablonSecimi", 1);
        isaret("ops_STEPNE", true);
        tikla("siparisButonu");
        cek("g03_siparis_acildi");

        // 4) Presçi iki dorsede işe başlar
        tikla("cikisButonu");
        giris("U-1", "1234");
        satir("isListesi", 0);
        tikla("baslaButonu");
        satir("isListesi", 1);
        tikla("baslaButonu");
        gun(2);
        cek("g04_presci_is_listesi");
        satir("isListesi", 0);
        tikla("bitirButonu");
        satir("isListesi", 0);
        tikla("bitirButonu");

        // Aradaki işler: kaynak (7 gün) ve kumlama (1 gün)
        Calisan kaynakci = kimlik.calisanGirisi("U-2", "1234");
        Calisan kumlamaci = kimlik.calisanGirisi("U-3", "1234");
        Calisan montajci = kimlik.calisanGirisi("U-5", "1234");
        Calisan boyaci = kimlik.calisanGirisi("U-4", "1234");
        Calisan kontrolcu = kimlik.calisanGirisi("K-1", "5678");
        edt(() -> { uretim.iseBasla(kaynakci, "D-2026-014"); uretim.iseBasla(kaynakci, "D-2026-015"); });
        gun(7);
        edt(() -> { uretim.isiBitir(kaynakci, "D-2026-014"); uretim.isiBitir(kaynakci, "D-2026-015");
                    uretim.iseBasla(kumlamaci, "D-2026-014"); uretim.iseBasla(kumlamaci, "D-2026-015"); });
        gun(1);
        edt(() -> { uretim.isiBitir(kumlamaci, "D-2026-014"); uretim.isiBitir(kumlamaci, "D-2026-015"); });

        // 5) Boyacı: D-2026-015'te kaynak hatası bildirir, D-2026-014'te boyaya başlar
        tikla("cikisButonu");
        giris("U-4", "1234");
        satir("isListesi", 1);
        yaz("aciklama", "şasi köşesinde çatlak kaynak");
        tikla("hataButonu");
        satir("isListesi", 0);
        tikla("baslaButonu");
        cek("g05_boyaci");

        // Aradaki işler: kaynak tamiri, boya, montaj
        edt(() -> uretim.iseBasla(kaynakci, "D-2026-015"));
        gun(1);
        edt(() -> { uretim.isiBitir(boyaci, "D-2026-014"); uretim.tamiriBitir(kaynakci, "D-2026-015");
                    uretim.iseBasla(montajci, "D-2026-014"); });
        gun(2);
        edt(() -> uretim.isiBitir(montajci, "D-2026-014"));

        // 6) Kalite kontrolcü boya hatası girer
        tikla("cikisButonu");
        giris("K-1", "5678");
        satir("isListesi", 0);
        tikla("baslaButonu");
        secNesne("sonucSecimi", HataTuru.BOYA);
        yaz("aciklama", "montajda kasa yanında çizik");
        cek("g06_kontrolcu");
        tikla("sonucButonu");

        // Aradaki işler: boya rötuşu ve ikinci kontrol
        edt(() -> uretim.iseBasla(boyaci, "D-2026-014"));
        gun(1);
        edt(() -> { uretim.isiBitir(boyaci, "D-2026-014"); uretim.iseBasla(kontrolcu, "D-2026-014"); });
        gun(1);
        edt(() -> uretim.kontrolSonucuGir(kontrolcu, "D-2026-014", HataTuru.YOK, ""));

        // 7) Patron: yanlış durumda teslim reddedilir, hazır dorse teslim edilir
        tikla("cikisButonu");
        giris("P-1", "1111");
        sekme(0);
        satir("dorseTablosu", 1);
        tiklaDiyalogla("teslimButonu", "g07_teslim_reddi");
        satir("dorseTablosu", 0);
        tiklaDiyalogla("teslimButonu", null);
        satir("dorseTablosu", 0);
        cek("g08_dorseler");

        // 8) Raporlar (Bridge)
        sekme(2);
        secNesne("raporDorse", "D-2026-014");
        isaret("sureRadyo", true);
        isaret("ekranRadyo", true);
        tikla("raporButonu");
        cek("g09_sure_raporu");
        isaret("gecikmeRadyo", true);
        isaret("excelRadyo", true);
        tikla("raporButonu");
        cek("g10_gecikme_excel");

        // 9) Müşteri takibi
        tikla("cikisButonu");
        yaz("takipKodu", "TK-4821");
        tikla("sorgulaButonu");
        cek("g11_musteri_takip");

        System.exit(0);
    }

    // ---------- yardımcılar ----------
    static void bekle(int ms) throws InterruptedException { Thread.sleep(ms); }

    static void edt(Runnable r) throws Exception {
        SwingUtilities.invokeAndWait(r);
        SwingUtilities.invokeAndWait(() -> {
            try {
                java.lang.reflect.Method m = AnaPencere.class.getDeclaredMethod("yenile");
                m.setAccessible(true);
                m.invoke(pencere);
            } catch (Exception e) { throw new RuntimeException(e); }
        });
    }

    static Component bul(String ad) { return bul(pencere.getContentPane(), ad); }

    static Component bul(Container c, String ad) {
        for (Component k : c.getComponents()) {
            if (ad.equals(k.getName()) && k.isShowing()) return k;
            if (k instanceof Container) {
                Component s = bul((Container) k, ad);
                if (s != null) return s;
            }
        }
        if (c == pencere.getContentPane()) throw new IllegalStateException("bulunamadı: " + ad);
        return null;
    }

    static void yaz(String ad, String metin) throws Exception {
        SwingUtilities.invokeAndWait(() -> ((JTextField) bul(ad)).setText(metin));
    }

    static void tikla(String ad) throws Exception {
        SwingUtilities.invokeAndWait(() -> ((AbstractButton) bul(ad)).doClick());
        bekle(400);
    }

    static void tiklaDiyalogla(String ad, String goruntu) throws Exception {
        SwingUtilities.invokeLater(() -> ((AbstractButton) bul(ad)).doClick());
        bekle(1200);
        if (goruntu != null) cek(goruntu);
        SwingUtilities.invokeAndWait(() -> {
            for (Window w : Window.getWindows()) if (w instanceof JDialog && w.isShowing()) w.dispose();
        });
        bekle(500);
    }

    static void isaret(String ad, boolean deger) throws Exception {
        SwingUtilities.invokeAndWait(() -> ((AbstractButton) bul(ad)).setSelected(deger));
    }

    static void sec(String ad, int i) throws Exception {
        SwingUtilities.invokeAndWait(() -> ((JComboBox<?>) bul(ad)).setSelectedIndex(i));
    }

    static void secNesne(String ad, Object o) throws Exception {
        SwingUtilities.invokeAndWait(() -> ((JComboBox<?>) bul(ad)).setSelectedItem(o));
    }

    static void sekme(int i) throws Exception {
        SwingUtilities.invokeAndWait(() -> ((JTabbedPane) bul("patronSekmeleri")).setSelectedIndex(i));
        bekle(300);
    }

    static void satir(String tablo, int i) throws Exception {
        SwingUtilities.invokeAndWait(() -> ((JTable) bul(tablo)).setRowSelectionInterval(i, i));
    }

    static void giris(String sicil, String sifre) throws Exception {
        yaz("sicil", sicil);
        yaz("sifre", sifre);
        tikla("girisButonu");
        bekle(300);
    }

    static void gun(int n) throws Exception {
        for (int i = 0; i < n; i++) tikla("gunButonu");
    }

    static void cek(String ad) throws Exception {
        bekle(500);
        Rectangle r = pencere.getBounds();
        ImageIO.write(robot.createScreenCapture(r), "png", new File(klasor, ad + ".png"));
        System.err.println("goruntu: " + ad);
    }
}
