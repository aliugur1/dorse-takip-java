package dorse.gui;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/**
 * Pencerenin altındaki bildirim kutusu. SMS, e-posta ve atölye panosu satırları konsola
 * yazıldığı gibi burada da görünür; servis ve bildirim sınıfları değişmez.
 */
@SuppressWarnings("serial")
class BildirimGunlugu extends JPanel {
    private final JTextArea alan = new JTextArea(6, 80);

    BildirimGunlugu() {
        super(new BorderLayout(0, 6));
        setBackground(Tema.ACIK);
        setBorder(BorderFactory.createEmptyBorder(0, 16, 12, 16));
        add(Tema.etiket("Bildirimler: SMS / e-posta ve atölye panosu"), BorderLayout.NORTH);
        alan.setName("bildirimAlani");
        alan.setEditable(false);
        alan.setFont(Tema.MONO);
        alan.setBackground(Tema.KOYU);
        alan.setForeground(new Color(0xE6EDF3));
        alan.setMargin(new java.awt.Insets(8, 10, 8, 10));
        add(new JScrollPane(alan), BorderLayout.CENTER);
    }

    /** Asıl çıktıya yazmaya devam eden, her tam satırı kutuya da ekleyen akış. */
    PrintStream akis(PrintStream asil) {
        OutputStream cift = new OutputStream() {
            private final ByteArrayOutputStream satir = new ByteArrayOutputStream();

            @Override
            public void write(int b) {
                asil.write(b);
                if (b == '\n') {
                    String metin = satir.toString(StandardCharsets.UTF_8);
                    satir.reset();
                    if (metin.startsWith("[")) {
                        SwingUtilities.invokeLater(() -> {
                            alan.append(metin + "\n");
                            alan.setCaretPosition(alan.getDocument().getLength());
                        });
                    }
                } else {
                    satir.write(b);
                }
            }

            @Override
            public void flush() {
                asil.flush();
            }
        };
        return new PrintStream(cift, true, StandardCharsets.UTF_8);
    }
}
