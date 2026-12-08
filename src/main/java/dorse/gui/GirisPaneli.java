package dorse.gui;

import dorse.servis.KimlikServisi;
import dorse.servis.TakipServisi;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;

/** Açılış ekranı: çalışan girişi (G10) ve müşterinin takip koduyla sorgusu (G6). */
@SuppressWarnings("serial")
class GirisPaneli extends JPanel implements Yenilenebilir {
    private final JTextField sicil = Tema.ad(new JTextField(12), "sicil");
    private final JPasswordField sifre = Tema.ad(new JPasswordField(12), "sifre");
    private final JTextField takipKodu = Tema.ad(new JTextField(12), "takipKodu");
    private final JTextArea takipSonucu = Tema.ad(new JTextArea(5, 30), "takipSonucu");

    GirisPaneli(AnaPencere pencere, KimlikServisi kimlik, TakipServisi takip) {
        super(new GridLayout(1, 2, 20, 0));
        setBackground(Tema.ACIK);
        setBorder(BorderFactory.createEmptyBorder(20, 16, 12, 16));

        JPanel calisan = kart();
        calisan.add(Tema.etiket("Çalışan girişi"));
        calisan.add(bosluk());
        calisan.add(satir("Sicil no", sicil));
        calisan.add(satir("Şifre", sifre));
        JButton giris = Tema.buton("Giriş yap", "girisButonu", true);
        giris.setAlignmentX(Component.LEFT_ALIGNMENT);
        calisan.add(bosluk());
        calisan.add(giris);
        calisan.add(bosluk());
        JLabel ipucu = new JLabel("<html>Örnek: Patron P-1 / 1111 · Ustalar U-1 … U-5 / 1234 · Kontrolcü K-1 / 5678</html>");
        ipucu.setForeground(Tema.SOLUK);
        ipucu.setAlignmentX(Component.LEFT_ALIGNMENT);
        calisan.add(ipucu);
        giris.addActionListener(e -> pencere.calistir(() -> {
            pencere.girisYapildi(kimlik.calisanGirisi(sicil.getText().trim(), new String(sifre.getPassword())));
            sicil.setText("");
            sifre.setText("");
        }));
        sifre.addActionListener(e -> giris.doClick());

        JPanel musteri = kart();
        musteri.add(Tema.etiket("Müşteri: dorse takip"));
        musteri.add(bosluk());
        musteri.add(satir("Takip kodu", takipKodu));
        JButton sorgula = Tema.buton("Sorgula", "sorgulaButonu", false);
        sorgula.setAlignmentX(Component.LEFT_ALIGNMENT);
        musteri.add(bosluk());
        musteri.add(sorgula);
        musteri.add(bosluk());
        takipSonucu.setEditable(false);
        takipSonucu.setLineWrap(true);
        takipSonucu.setWrapStyleWord(true);
        takipSonucu.setBackground(Tema.MAVI);
        takipSonucu.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        takipSonucu.setAlignmentX(Component.LEFT_ALIGNMENT);
        musteri.add(takipSonucu);
        sorgula.addActionListener(e -> pencere.calistir(() ->
                takipSonucu.setText(takip.durumSorgula(takipKodu.getText().trim()))));
        takipKodu.addActionListener(e -> sorgula.doClick());

        add(calisan);
        add(musteri);
    }

    private static JPanel kart() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Tema.KAGIT);
        p.setBorder(Tema.kart());
        return p;
    }

    private static JPanel satir(String etiket, JTextField alan) {
        JPanel p = new JPanel(new java.awt.BorderLayout(10, 0));
        p.setOpaque(false);
        JLabel l = new JLabel(etiket);
        l.setPreferredSize(new Dimension(90, 28));
        p.add(l, java.awt.BorderLayout.WEST);
        p.add(alan, java.awt.BorderLayout.CENTER);
        p.setMaximumSize(new Dimension(420, 36));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        return p;
    }

    private static Component bosluk() {
        return javax.swing.Box.createVerticalStrut(10);
    }

    @Override
    public void yenile() {
        // müşteri sorgusu kendi düğmesiyle güncellenir; burada yenilenecek liste yok
    }

    void temizle() {
        takipKodu.setText("");
        takipSonucu.setText("");
    }
}
