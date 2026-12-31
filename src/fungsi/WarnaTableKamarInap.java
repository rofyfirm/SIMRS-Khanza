package fungsi;

import java.awt.Color;
import java.awt.Component;
import javax.swing.JTable;

public class WarnaTableKamarInap extends WarnaTable {
    private static final long serialVersionUID = 1L;
    private static final int KOLOM_PERINGATAN = 23;
    private static final Color LAMA_RAWAT = new Color(255, 243, 176);
    private static final Color WHODAS = new Color(255, 205, 210);

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        Component component = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        if (!isSelected) {
            Object peringatan = table.getModel().getValueAt(table.convertRowIndexToModel(row), KOLOM_PERINGATAN);
            if (peringatan != null && peringatan.toString().startsWith("WHODAS")) {
                component.setBackground(WHODAS);
            } else if (peringatan != null && !peringatan.toString().equals("")) {
                component.setBackground(LAMA_RAWAT);
            }
        }
        return component;
    }
}
