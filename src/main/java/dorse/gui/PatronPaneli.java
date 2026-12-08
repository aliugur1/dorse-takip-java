package dorse.gui;

import dorse.model.Dorse;
import dorse.model.DorseBuilder;
import dorse.model.DorseTipi;
import dorse.model.Musteri;
import dorse.model.Opsiyon;
import dorse.model.Patron;
import dorse.model.SiparisSablonu;
import dorse.rapor.EkranCikti;
import dorse.rapor.ExcelCikti;
import dorse.rapor.GecikmeRaporu;
import dorse.rapor.Rapor;
import dorse.rapor.RaporCiktisi;
import dorse.rapor.SureRaporu;
import dorse.servis.RaporServisi;
import dorse.servis.SiparisServisi;
import dorse.servis.TakipServisi;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.nio.file.Path;
import java.util.Locale;

/** Patron ekranı: tüm dorseler ve teslim (G7, G9), sipariş açma (G1, Builder), raporlar (G7, Bridge). */
@SuppressWarnings("serial")
class PatronPaneli extends JPanel implements Yenilenebilir {
    private static final String[] SABLONLAR = {"Standart damperli", "Standart lowbed", "Standart tenteli", "Özel sipariş"};

    private final AnaPencere pencere;
    private final Patron patron;
    private final SiparisServisi siparis;
    private final TakipServisi takip;
    private final RaporServisi rapor;
    private final Path ciktiKlasoru;

    private final DorseTabloModeli model = new DorseTabloModeli();
    private final JTable tablo = Tema.ad(new JTable(model), "dorseTablosu");
    private final JTextArea ayrinti = Tema.ad(new JTextArea(4, 40), "dorseAyrintisi");

    private final JComboBox<String> musteriSecimi = Tema.ad(new JComboBox<>(), "musteriSecimi");
    private final JComboBox<String> sablonSecimi = Tema.ad(new JComboBox<>(SABLONLAR), "sablonSecimi");
    private final JComboBox<DorseTipi> tipSecimi = Tema.ad(new JComboBox<>(DorseTipi.values()), "tipSecimi");
    private final JSpinner dingil = Tema.ad(new JSpinner(new SpinnerNumberModel(3, 1, 6, 1)), "dingil");
    private final JTextField kasaBoyu = Tema.ad(new JTextField("9,5", 6), "kasaBoyu");
    private final JTextField renk = Tema.ad(new JTextField("Gri", 10), "renk");
    private final JCheckBox[] opsiyonlar = new JCheckBox[Opsiyon.values().length];
    private final JLabel siparisSonucu = Tema.ad(new JLabel(" "), "siparisSonucu");

    private final JComboBox<String> raporDorse = Tema.ad(new JComboBox<>(), "raporDorse");
    private final JRadioButton sureRadyo = Tema.ad(new JRadioButton("Süre raporu", true), "sureRadyo");
    private final JRadioButton gecikmeRadyo = Tema.ad(new JRadioButton("Gecikme raporu"), "gecikmeRadyo");
    private final JRadioButton ekranRadyo = Tema.ad(new JRadioButton("Ekran", true), "ekranRadyo");
    private final JRadioButton excelRadyo = Tema.ad(new JRadioButton("Excel (CSV dosyası)"), "excelRadyo");
    private final JTextArea raporAlani = Tema.ad(new JTextArea(14, 80), "raporAlani");

    PatronPaneli(AnaPencere pencere, Patron patron, SiparisServisi siparis, TakipServisi takip,
                 RaporServisi rapor, Path ciktiKlasoru) {
        super(new BorderLayout());
        this.pencere = pencere;
        this.patron = patron;
        this.siparis = siparis;
        this.takip = takip;
        this.rapor = rapor;
        this.ciktiKlasoru = ciktiKlasoru;
        setBackground(Tema.ACIK);
        setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JTabbedPane sekmeler = Tema.ad(new JTabbedPane(), "patronSekmeleri");
        sekmeler.addTab("Dorseler", dorselerSekmesi());
        sekmeler.addTab("Sipariş aç", siparisSekmesi());
        sekmeler.addTab("Raporlar", raporSekmesi());
        add(sekmeler, BorderLayout.CENTER);
        yenile();
    }

    // ---------- Dorseler ----------
    private JPanel dorselerSekmesi() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        tablo.setRowHeight(28);
        tablo.setFont(Tema.YAZI);
        tablo.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablo.getSelectionModel().addListSelectionListener(e -> ayrintiGoster());
        p.add(new JScrollPane(tablo), BorderLayout.CENTER);

        JPanel alt = new JPanel(new BorderLayout(12, 0));
        alt.setOpaque(false);
        ayrinti.setEditable(false);
        ayrinti.setLineWrap(true);
        ayrinti.setWrapStyleWord(true);
        ayrinti.setBackground(Tema.MAVI);
        ayrinti.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        alt.add(ayrinti, BorderLayout.CENTER);
        JButton teslim = Tema.buton("Teslim et", "teslimButonu", true);
        teslim.addActionListener(e -> pencere.calistir(() -> {
            Dorse d = seciliDorse();
            siparis.teslimEt(patron, d.getSiparisNo());
            pencere.bilgi(d.getSiparisNo() + " teslim edildi.");
        }));
        JPanel sag = new JPanel(new GridLayout(2, 1, 0, 8));
        sag.setOpaque(false);
        sag.add(teslim);
        alt.add(sag, BorderLayout.EAST);
        p.add(alt, BorderLayout.SOUTH);
        return p;
    }

    private Dorse seciliDorse() {
        Dorse d = model.dorse(tablo.getSelectedRow());
        if (d == null) throw new dorse.model.GecersizIslemHatasi("Önce tablodan bir dorse seçin.");
        return d;
    }

    private void ayrintiGoster() {
        Dorse d = model.dorse(tablo.getSelectedRow());
        ayrinti.setText(d == null ? "" : takip.durumSorgula(d.getTakipKodu()));
    }

    // ---------- Sipariş aç ----------
    private JPanel siparisSekmesi() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;
        int y = 0;
        y = formSatiri(form, c, y, "Müşteri", musteriSecimi);
        y = formSatiri(form, c, y, "Şablon (Director)", sablonSecimi);
        y = formSatiri(form, c, y, "Dorse tipi", tipSecimi);
        y = formSatiri(form, c, y, "Dingil sayısı", dingil);
        y = formSatiri(form, c, y, "Kasa boyu (m)", kasaBoyu);
        y = formSatiri(form, c, y, "Renk", renk);

        JPanel ops = new JPanel(new GridLayout(0, 4, 8, 4));
        Opsiyon[] tum = Opsiyon.values();
        for (int i = 0; i < tum.length; i++) {
            opsiyonlar[i] = Tema.ad(new JCheckBox(tum[i].getAd()), "ops_" + tum[i].name());
            ops.add(opsiyonlar[i]);
        }
        y = formSatiri(form, c, y, "Ek opsiyonlar", ops);

        JButton ac = Tema.buton("Siparişi aç", "siparisButonu", true);
        ac.addActionListener(e -> pencere.calistir(this::siparisAc));
        c.gridx = 1;
        c.gridy = y++;
        form.add(ac, c);
        c.gridy = y++;
        siparisSonucu.setFont(Tema.KALIN);
        form.add(siparisSonucu, c);

        tipSecimi.setRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(javax.swing.JList<?> l, Object v, int i, boolean s, boolean f) {
                return super.getListCellRendererComponent(l, v instanceof DorseTipi ? ((DorseTipi) v).getAd() : v, i, s, f);
            }
        });
        musteriSecimi.setPrototypeDisplayValue("Örnek Lojistik Ltd.");
        sablonSecimi.setPrototypeDisplayValue("Standart damperli  ");
        tipSecimi.setPrototypeDisplayValue(DorseTipi.DAMPERLI);
        sablonSecimi.addActionListener(e -> ozelAlanlariAyarla());
        ozelAlanlariAyarla();

        c.gridx = 2;
        c.gridy = 0;
        c.weightx = 1;
        form.add(javax.swing.Box.createHorizontalGlue(), c);
        JPanel dis = new JPanel(new BorderLayout());
        dis.add(form, BorderLayout.NORTH);
        return dis;
    }

    private int formSatiri(JPanel form, GridBagConstraints c, int y, String etiket, java.awt.Component alan) {
        c.gridx = 0;
        c.gridy = y;
        JLabel l = new JLabel(etiket);
        l.setFont(Tema.KALIN);
        form.add(l, c);
        c.gridx = 1;
        form.add(alan, c);
        return y + 1;
    }

    private void ozelAlanlariAyarla() {
        boolean ozel = sablonSecimi.getSelectedIndex() == 3;
        tipSecimi.setEnabled(ozel);
        dingil.setEnabled(ozel);
        kasaBoyu.setEnabled(ozel);
        renk.setEnabled(ozel);
    }

    /** Builder: şablon (Director) veya form değerleri adım adım uygulanır; kurallar build() içinde. */
    private void siparisAc() {
        Musteri m = siparis.musteriler().get(musteriSecimi.getSelectedIndex());
        DorseBuilder b = new DorseBuilder();
        SiparisSablonu sablon = new SiparisSablonu();
        switch (sablonSecimi.getSelectedIndex()) {
            case 0: sablon.standartDamperli(b, m); break;
            case 1: sablon.standartLowbed(b, m); break;
            case 2: sablon.standartTenteli(b, m); break;
            default:
                double kasa;
                try {
                    kasa = Double.parseDouble(kasaBoyu.getText().trim().replace(',', '.'));
                } catch (NumberFormatException e) {
                    throw new dorse.model.GecersizIslemHatasi("Kasa boyu sayı olmalı: " + kasaBoyu.getText());
                }
                b.musteri(m).tip((DorseTipi) tipSecimi.getSelectedItem())
                        .dingilSayisi((Integer) dingil.getValue()).kasaBoyu(kasa).renk(renk.getText().trim());
        }
        Opsiyon[] tum = Opsiyon.values();
        for (int i = 0; i < tum.length; i++) {
            if (opsiyonlar[i].isSelected()) b.opsiyon(tum[i]);
        }
        Dorse d = siparis.siparisAc(patron, b);
        siparisSonucu.setText("Sipariş açıldı: " + d.getSiparisNo() + " · takip kodu " + d.getTakipKodu()
                + " · " + d.ozellikler());
        for (JCheckBox k : opsiyonlar) k.setSelected(false);
        pencere.yenile();
    }

    // ---------- Raporlar ----------
    private JPanel raporSekmesi() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JPanel ust = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        ust.add(new JLabel("Dorse"));
        raporDorse.setPrototypeDisplayValue("D-2026-000  ");
        ust.add(raporDorse);
        ButtonGroup tur = new ButtonGroup();
        tur.add(sureRadyo);
        tur.add(gecikmeRadyo);
        ust.add(sureRadyo);
        ust.add(gecikmeRadyo);
        ust.add(new JLabel("  Çıktı"));
        ButtonGroup cikti = new ButtonGroup();
        cikti.add(ekranRadyo);
        cikti.add(excelRadyo);
        ust.add(ekranRadyo);
        ust.add(excelRadyo);
        JButton olustur = Tema.buton("Raporu oluştur", "raporButonu", true);
        olustur.addActionListener(e -> pencere.calistir(this::raporOlustur));
        ust.add(olustur);
        p.add(ust, BorderLayout.NORTH);
        raporAlani.setEditable(false);
        raporAlani.setFont(Tema.MONO);
        raporAlani.setMargin(new Insets(8, 10, 8, 10));
        p.add(new JScrollPane(raporAlani), BorderLayout.CENTER);
        return p;
    }

    /** Bridge: rapor türü ve çıktı biçimi ayrı ayrı seçilir, köprüyle birleştirilir. */
    private void raporOlustur() {
        if (raporDorse.getSelectedItem() == null) throw new dorse.model.GecersizIslemHatasi("Raporlanacak dorse yok.");
        Dorse d = takip.dorse((String) raporDorse.getSelectedItem());
        RaporCiktisi c = excelRadyo.isSelected() ? new ExcelCikti() : new EkranCikti();
        Rapor r = sureRadyo.isSelected() ? new SureRaporu(d, c) : new GecikmeRaporu(d, c);
        if (excelRadyo.isSelected()) {
            Path dosya = rapor.dosyayaKaydet(patron, r, ciktiKlasoru);
            raporAlani.setText(rapor.raporAl(patron, r) + "\nDosya yazıldı: " + dosya.toAbsolutePath());
        } else {
            raporAlani.setText(rapor.raporAl(patron, r));
        }
        raporAlani.setCaretPosition(0);
    }

    @Override
    public void yenile() {
        int secili = tablo.getSelectedRow();
        model.setDorseler(takip.tumDorseler());
        if (secili >= 0 && secili < model.getRowCount()) tablo.setRowSelectionInterval(secili, secili);
        ayrintiGoster();
        if (musteriSecimi.getItemCount() == 0) {
            for (Musteri m : siparis.musteriler()) musteriSecimi.addItem(m.getAd());
        }
        Object eski = raporDorse.getSelectedItem();
        DefaultComboBoxModel<String> m = new DefaultComboBoxModel<>();
        for (Dorse d : takip.tumDorseler()) m.addElement(d.getSiparisNo());
        raporDorse.setModel(m);
        if (eski != null) raporDorse.setSelectedItem(eski);
    }

    String baslik() {
        return patron.getAd() + " · " + patron.rolAdi().toLowerCase(Locale.forLanguageTag("tr-TR"));
    }
}
