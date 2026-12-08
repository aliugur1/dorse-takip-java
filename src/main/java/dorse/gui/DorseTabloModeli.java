package dorse.gui;

import dorse.model.Dorse;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

/** Dorse listelerini tabloda gösteren model. */
@SuppressWarnings("serial")
class DorseTabloModeli extends AbstractTableModel {
    private static final String[] SUTUNLAR = {"Sipariş no", "Müşteri", "Tip", "Durum", "İş", "Takip kodu"};
    private List<Dorse> dorseler = new ArrayList<>();

    void setDorseler(List<Dorse> yeni) {
        this.dorseler = new ArrayList<>(yeni);
        fireTableDataChanged();
    }

    Dorse dorse(int satir) {
        return (satir < 0 || satir >= dorseler.size()) ? null : dorseler.get(satir);
    }

    @Override public int getRowCount() { return dorseler.size(); }
    @Override public int getColumnCount() { return SUTUNLAR.length; }
    @Override public String getColumnName(int c) { return SUTUNLAR[c]; }

    @Override
    public Object getValueAt(int satir, int sutun) {
        Dorse d = dorseler.get(satir);
        switch (sutun) {
            case 0: return d.getSiparisNo();
            case 1: return d.getMusteri().getAd();
            case 2: return d.getTip().getAd();
            case 3: return d.getDurum().ad();
            case 4: return d.acikIsVarMi() ? "çalışılıyor" : "bekliyor";
            default: return d.getTakipKodu();
        }
    }
}
