package dorse.gui;

import dorse.model.Calisan;
import dorse.model.Dorse;
import dorse.model.GecersizIslemHatasi;
import dorse.model.Patron;
import dorse.model.Takvim;
import dorse.servis.KimlikServisi;
import dorse.servis.RaporServisi;
import dorse.servis.SiparisServisi;
import dorse.servis.TakipServisi;
import dorse.servis.UretimServisi;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.nio.file.Path;

/**
 * Grafik arayüzün ana penceresi. Üstte kullanıcı ve simülasyon takvimi, ortada rol ekranı,
 * altta bildirim kutusu. Yalnızca servis katmanını kullanır; desen sınıflarına dokunmaz.
 */
@SuppressWarnings({"serial", "this-escape"})
public class AnaPencere extends JFrame {
    private final SiparisServisi siparis;
    private final UretimServisi uretim;
    private final TakipServisi takip;
    private final RaporServisi rapor;
    private final Path ciktiKlasoru;

    private final CardLayout kartlar = new CardLayout();
    private final JPanel govde = new JPanel(kartlar);
    private final GirisPaneli giris;
    private final JLabel kullanici = Tema.ad(new JLabel("Giriş yapılmadı"), "kullaniciEtiketi");
    private final JLabel tarih = Tema.ad(new JLabel(), "tarihEtiketi");
    private final JButton cikis = Tema.buton("Çıkış yap", "cikisButonu", false);
    private final BildirimGunlugu gunluk = new BildirimGunlugu();
    private Yenilenebilir etkinPanel;

    public AnaPencere(KimlikServisi kimlik, SiparisServisi siparis, UretimServisi uretim,
                      TakipServisi takip, RaporServisi rapor, Path ciktiKlasoru) {
        super("Dorse Üretim Takip Sistemi");
        this.siparis = siparis;
        this.uretim = uretim;
        this.takip = takip;
        this.rapor = rapor;
        this.ciktiKlasoru = ciktiKlasoru;
        System.setOut(gunluk.akis(System.out));

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        add(ustBant(), BorderLayout.NORTH);
        giris = new GirisPaneli(this, kimlik, takip);
        govde.add(giris, "giris");
        govde.setBackground(Tema.ACIK);
        add(govde, BorderLayout.CENTER);
        add(gunluk, BorderLayout.SOUTH);
        etkinPanel = giris;
        cikis.setVisible(false);
        tarihiGoster();
        setPreferredSize(new Dimension(1280, 800));
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel ustBant() {
        JPanel bant = new JPanel(new BorderLayout());
        bant.setBackground(Tema.KOYU);
        bant.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        JPanel sol = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        sol.setOpaque(false);
        JLabel ad = new JLabel("Dorse Üretim Takip Sistemi");
        ad.setFont(Tema.BASLIK);
        ad.setForeground(Tema.ACIK);
        sol.add(ad);
        kullanici.setForeground(new Color(0xC5D0DA));
        kullanici.setFont(Tema.YAZI);
        kullanici.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 0));
        sol.add(kullanici);
        bant.add(sol, BorderLayout.WEST);

        JPanel sag = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        sag.setOpaque(false);
        tarih.setForeground(Tema.TURUNCU);
        tarih.setFont(Tema.KALIN);
        sag.add(tarih);
        JButton gun = Tema.buton("+1 gün", "gunButonu", false);
        gun.setToolTipText("Simülasyon takvimini bir gün ilerletir");
        gun.addActionListener(e -> {
            Takvim.ileri(1);
            tarihiGoster();
            yenile();
        });
        sag.add(gun);
        cikis.addActionListener(e -> cikisYap());
        sag.add(cikis);
        bant.add(sag, BorderLayout.EAST);
        return bant;
    }

    private void tarihiGoster() {
        tarih.setText("Bugün: " + Takvim.bugun().format(Dorse.TARIH_BICIMI));
    }

    /** Giriş yapan çalışanın rolüne göre ekranı açar (G10). */
    void girisYapildi(Calisan c) {
        JPanel panel;
        if (c instanceof Patron) {
            panel = new PatronPaneli(this, (Patron) c, siparis, takip, rapor, ciktiKlasoru);
        } else {
            panel = new AtolyePaneli(this, c, uretim, takip);
        }
        govde.add(panel, "rol");
        kartlar.show(govde, "rol");
        etkinPanel = (Yenilenebilir) panel;
        kullanici.setText(c.getAd() + " · " + c.rolAdi() + " (" + c.getSicilNo() + ")");
        cikis.setVisible(true);
    }

    void cikisYap() {
        kartlar.show(govde, "giris");
        for (java.awt.Component k : govde.getComponents()) {
            if (k != giris) govde.remove(k);
        }
        etkinPanel = giris;
        giris.temizle();
        kullanici.setText("Giriş yapılmadı");
        cikis.setVisible(false);
    }

    void yenile() {
        if (etkinPanel != null) etkinPanel.yenile();
    }

    /** Bir kullanıcı işlemini çalıştırır; iş kuralı ihlali olursa uyarı penceresi gösterir. */
    void calistir(Runnable is) {
        try {
            is.run();
        } catch (GecersizIslemHatasi e) {
            mesaj("İşlem yapılamadı", e.getMessage(), JOptionPane.WARNING_MESSAGE, Tema.TURUNCU_YAZI);
        }
        yenile();
    }

    void bilgi(String metin) {
        mesaj("Bilgi", metin, JOptionPane.INFORMATION_MESSAGE, new Color(0x3C7A4E));
    }

    private void mesaj(String baslik, String metin, int tur, Color renk) {
        String html = "<html><div style='width:420px'><b style='font-size:13px'>" + baslik + "</b><br><br>"
                + metin.replace("&", "&amp;").replace("<", "&lt;").replace("; ", ";<br>") + "</div></html>";
        JOptionPane secenek = new JOptionPane(html, tur);
        javax.swing.JDialog d = secenek.createDialog(this, baslik);
        d.getRootPane().setBorder(BorderFactory.createLineBorder(renk, 3));
        d.setVisible(true);
        d.dispose();
    }

    public static void ac(KimlikServisi kimlik, SiparisServisi siparis, UretimServisi uretim,
                          TakipServisi takip, RaporServisi rapor, Path ciktiKlasoru) {
        Tema.uygula();
        javax.swing.SwingUtilities.invokeLater(() ->
                new AnaPencere(kimlik, siparis, uretim, takip, rapor, ciktiKlasoru).setVisible(true));
    }
}
