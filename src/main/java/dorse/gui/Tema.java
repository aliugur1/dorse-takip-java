package dorse.gui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.UIManager;
import javax.swing.border.Border;
import java.awt.Color;
import java.awt.Font;

/** Arayüzün renkleri ve ortak bileşen biçimleri (raporla aynı renk dili). */
final class Tema {
    static final Color KOYU = new Color(0x17212B);
    static final Color ACIK = new Color(0xF3F5F7);
    static final Color KAGIT = new Color(0xFBFCFD);
    static final Color CIZGI = new Color(0xC9D2DB);
    static final Color TURUNCU = new Color(0xF28C38);
    static final Color TURUNCU_YAZI = new Color(0xB8470A);
    static final Color MAVI = new Color(0xDCE9F5);
    static final Color SOLUK = new Color(0x4A5663);

    static final Font YAZI = new Font(Font.SANS_SERIF, Font.PLAIN, 14);
    static final Font KALIN = new Font(Font.SANS_SERIF, Font.BOLD, 14);
    static final Font BASLIK = new Font(Font.SANS_SERIF, Font.BOLD, 20);
    static final Font ETIKET = new Font(Font.SANS_SERIF, Font.BOLD, 12);
    static final Font MONO = new Font(Font.MONOSPACED, Font.PLAIN, 13);

    private Tema() { }

    static void uygula() {
        try {
            for (UIManager.LookAndFeelInfo i : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(i.getName())) {
                    UIManager.setLookAndFeel(i.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // varsayılan görünümle devam edilir
        }
        UIManager.put("control", ACIK);
        UIManager.put("nimbusBase", new Color(0x33404D));
        UIManager.put("nimbusFocus", TURUNCU);
        UIManager.put("nimbusSelectionBackground", new Color(0x3D6E9E));
        UIManager.put("defaultFont", YAZI);
    }

    static Border kart() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CIZGI, 1, true),
                BorderFactory.createEmptyBorder(14, 16, 14, 16));
    }

    static JLabel etiket(String metin) {
        JLabel l = new JLabel(metin.toUpperCase(java.util.Locale.forLanguageTag("tr-TR")));
        l.setFont(ETIKET);
        l.setForeground(TURUNCU_YAZI);
        return l;
    }

    static JButton buton(String metin, String ad, boolean vurgulu) {
        JButton b = new JButton(metin);
        b.setName(ad);
        b.setFont(KALIN);
        if (vurgulu) {
            b.setBackground(TURUNCU);
        }
        return b;
    }

    static <T extends JComponent> T ad(T bilesen, String ad) {
        bilesen.setName(ad);
        return bilesen;
    }
}
