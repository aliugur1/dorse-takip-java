package dorse.gui;

import dorse.model.Atolye;
import dorse.model.Calisan;
import dorse.model.Dorse;
import dorse.model.GecersizIslemHatasi;
import dorse.model.HataTuru;
import dorse.model.KaliteKontrolcu;
import dorse.model.Usta;
import dorse.servis.TakipServisi;
import dorse.servis.UretimServisi;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;

/**
 * Usta ve kalite kontrolcü ekranı: kendi istasyonundaki iş listesi ve o istasyonun işlemleri
 * (G2-G5). Hangi işlemin geçerli olduğuna durum nesnesi karar verir (State).
 */
@SuppressWarnings("serial")
class AtolyePaneli extends JPanel implements Yenilenebilir {
    private final AnaPencere pencere;
    private final Calisan calisan;
    private final UretimServisi uretim;
    private final TakipServisi takip;
    private final DorseTabloModeli model = new DorseTabloModeli();
    private final JTable tablo = Tema.ad(new JTable(model), "isListesi");
    private final JTextField aciklama = Tema.ad(new JTextField(28), "aciklama");
    private final JComboBox<HataTuru> sonucSecimi = Tema.ad(new JComboBox<>(HataTuru.values()), "sonucSecimi");

    AtolyePaneli(AnaPencere pencere, Calisan calisan, UretimServisi uretim, TakipServisi takip) {
        super(new BorderLayout(0, 10));
        this.pencere = pencere;
        this.calisan = calisan;
        this.uretim = uretim;
        this.takip = takip;
        setBackground(Tema.ACIK);
        setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JLabel baslik = Tema.etiket("İş listem · yalnızca " + istasyonAciklamasi() + " dorseleri");
        add(baslik, BorderLayout.NORTH);
        tablo.setRowHeight(28);
        tablo.setFont(Tema.YAZI);
        sonucSecimi.setRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(javax.swing.JList<?> l, Object v, int i, boolean s, boolean f) {
                String[] adlar = {"Hata yok", "Kaynak hatası", "Boya hatası", "Montaj hatası"};
                return super.getListCellRendererComponent(l, v instanceof HataTuru ? adlar[((HataTuru) v).ordinal()] : v, i, s, f);
            }
        });
        tablo.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(tablo), BorderLayout.CENTER);

        JPanel butonlar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        butonlar.setBackground(Tema.KAGIT);
        butonlar.setBorder(Tema.kart());
        if (calisan instanceof KaliteKontrolcu) {
            butonlar.add(islem("Kontrole başla", "baslaButonu", true, () -> uretim.iseBasla(calisan, secili())));
            butonlar.add(new JLabel("  Sonuç"));
            butonlar.add(sonucSecimi);
            butonlar.add(new JLabel("Açıklama"));
            butonlar.add(aciklama);
            butonlar.add(islem("Sonucu gir", "sonucButonu", true, () ->
                    uretim.kontrolSonucuGir(calisan, secili(), (HataTuru) sonucSecimi.getSelectedItem(), aciklama.getText().trim())));
        } else {
            Usta u = (Usta) calisan;
            butonlar.add(islem("İşe başla", "baslaButonu", true, () -> uretim.iseBasla(calisan, secili())));
            butonlar.add(islem("İşi bitir", "bitirButonu", true, () -> uretim.isiBitir(calisan, secili())));
            if (u.getUzmanlik().equals(Atolye.BOYA)) {
                butonlar.add(new JLabel("   Açıklama"));
                butonlar.add(aciklama);
                butonlar.add(islem("Kaynak hatası bildir", "hataButonu", false, () ->
                        uretim.hataBildir(calisan, secili(), aciklama.getText().trim())));
            }
            if (u.getUzmanlik().equals(Atolye.KAYNAK)) {
                butonlar.add(islem("Kaynak tamirini bitir", "tamirButonu", false, () -> uretim.tamiriBitir(calisan, secili())));
            }
        }
        add(butonlar, BorderLayout.SOUTH);
        yenile();
    }

    private String istasyonAciklamasi() {
        return calisan instanceof Usta ? ((Usta) calisan).getUzmanlik().toLowerCase(java.util.Locale.forLanguageTag("tr-TR"))
                + " istasyonundaki" : "son kontroldeki";
    }

    private JButton islem(String metin, String ad, boolean vurgulu, Runnable is) {
        JButton b = Tema.buton(metin, ad, vurgulu);
        b.addActionListener(e -> pencere.calistir(() -> {
            is.run();
            aciklama.setText("");
            pencere.yenile();
        }));
        return b;
    }

    private String secili() {
        Dorse d = model.dorse(tablo.getSelectedRow());
        if (d == null) throw new GecersizIslemHatasi("Önce iş listesinden bir dorse seçin.");
        return d.getSiparisNo();
    }

    @Override
    public void yenile() {
        Dorse onceki = model.dorse(tablo.getSelectedRow());
        model.setDorseler(takip.isListesi(calisan));
        for (int i = 0; i < model.getRowCount(); i++) {
            if (onceki != null && model.dorse(i) == onceki) tablo.setRowSelectionInterval(i, i);
        }
    }
}
