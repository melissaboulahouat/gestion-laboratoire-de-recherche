package presentation;

import java.util.Map;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;

public class PanelListeGroupee extends JPanel {

    // Fournit les données : « nom -> nombre de projets »
    public interface Source {
        Map<String, Integer> charger() throws Exception;
    }

    private final String colonneNom;
    private final String colonneNombre;
    private final Source source;
    private final JTable table = new JTable();

    public PanelListeGroupee(String colonneNom, String colonneNombre, Source source) {
        this.colonneNom = colonneNom;
        this.colonneNombre = colonneNombre;
        this.source = source;

        setLayout(new BorderLayout());
        setBackground(Theme.PLASTER);
        setBorder(new EmptyBorder(16, 22, 12, 22));

        Theme.styliserTable(table);
        JScrollPane defilement = new JScrollPane(table);
        defilement.setBorder(Theme.bordureFine());
        defilement.getViewport().setBackground(Theme.PLASTER);
        add(defilement, BorderLayout.CENTER);
    }

    public void actualiser() {
        try {
            DefaultTableModel modele = new DefaultTableModel(
                    new String[]{colonneNom, colonneNombre}, 0) {
                @Override
                public boolean isCellEditable(int ligne, int colonne) {
                    return false;
                }
            };
            for (Map.Entry<String, Integer> e : source.charger().entrySet()) {
                modele.addRow(new Object[]{e.getKey(), e.getValue()});
            }
            table.setModel(modele);
            DefaultTableCellRenderer centre = new DefaultTableCellRenderer();
            centre.setHorizontalAlignment(JLabel.CENTER);
            table.getColumnModel().getColumn(1).setCellRenderer(centre);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erreur : " + e.getMessage());
        }
    }
}