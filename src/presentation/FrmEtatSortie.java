package presentation;

import dao.ProjetRecherche;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.util.List;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import service.ProjetService;

public class FrmEtatSortie extends JDialog {

    private ProjetService projetService = new ProjetService();
    private JTable tableRetard = new JTable();
    private JButton btnImprimer = Theme.bouton("Imprimer");
    private JButton btnFermer = Theme.bouton("Fermer");

    public FrmEtatSortie(Frame parent) {
        super(parent, "État de sortie", true);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.PLASTER);

        add(Theme.bandeau("État de sortie", "Bilan des projets du laboratoire"), BorderLayout.NORTH);

        JPanel centre = new JPanel(new BorderLayout(0, 12));
        centre.setBackground(Theme.PLASTER);
        centre.setBorder(new EmptyBorder(14, 20, 6, 20));
        centre.add(construireStatistiques(), BorderLayout.NORTH);
        centre.add(construireTableRetard(), BorderLayout.CENTER);
        add(centre, BorderLayout.CENTER);

        JPanel bas = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 12));
        bas.setBackground(Theme.PLASTER);
        bas.add(btnImprimer);
        bas.add(btnFermer);
        add(bas, BorderLayout.SOUTH);

        btnImprimer.addActionListener(e -> imprimer());
        btnFermer.addActionListener(e -> dispose());

        setSize(850, 520);
        setLocationRelativeTo(parent);
    }

    // Ligne de statistiques : nombre de projets par type
    private JPanel construireStatistiques() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        p.setBackground(Theme.PLASTER);
        try {
            Map<String, Integer> stats = projetService.compterParType();
            int total = 0;
            for (String type : new String[]{"Théorique", "Expérimental"}) {
                int nb = stats.containsKey(type) ? stats.get(type) : 0;
                total += nb;
                p.add(carte(type, nb));
            }
            p.add(carte("Total", total));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erreur : " + e.getMessage());
        }
        return p;
    }

    private JPanel carte(String titre, int valeur) {
        JPanel c = new JPanel(new BorderLayout());
        c.setBackground(Theme.MIST);
        c.setBorder(new EmptyBorder(10, 22, 10, 22));
        JLabel nombre = new JLabel(String.valueOf(valeur), JLabel.CENTER);
        nombre.setFont(Theme.TITRE);
        nombre.setForeground(Theme.SOOT);
        JLabel libelle = new JLabel(titre, JLabel.CENTER);
        libelle.setFont(Theme.POLICE);
        libelle.setForeground(Theme.SOOT);
        c.add(nombre, BorderLayout.CENTER);
        c.add(libelle, BorderLayout.SOUTH);
        return c;
    }

    // Tableau des projets en retard
    private JPanel construireTableRetard() {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setBackground(Theme.PLASTER);
        p.add(Theme.etiquette("Projets en retard (date de fin prévue dépassée)"), BorderLayout.NORTH);

        String[] colonnes = {"ID", "Titre", "Type", "Encadreur", "État", "Fin prévue", "Retard (jours)"};
        DefaultTableModel modele = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int ligne, int colonne) {
                return false;
            }
        };
        try {
            List<ProjetRecherche> liste = projetService.listerEnRetard();
            for (ProjetRecherche pr : liste) {
                modele.addRow(new Object[]{pr.getIdProjet(), pr.getTitre(), pr.getType(),
                    pr.getEncadreur(), pr.getEtat(), pr.getDateFinPrevue(), pr.getTempsDepasse()});
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erreur : " + e.getMessage());
        }
        tableRetard.setModel(modele);
        tableRetard.setFont(Theme.POLICE);
        tableRetard.setForeground(Theme.SOOT);
        tableRetard.setBackground(Theme.PLASTER);
        tableRetard.setRowHeight(28);
        tableRetard.setGridColor(Theme.EUCALYPTUS);
        tableRetard.getTableHeader().setBackground(Theme.MOSS);
        tableRetard.getTableHeader().setForeground(Theme.PLASTER);
        tableRetard.getTableHeader().setFont(Theme.POLICE_GRAS);
        tableRetard.getTableHeader().setPreferredSize(new Dimension(0, 32));
        tableRetard.getColumnModel().getColumn(0).setMaxWidth(60);

        JScrollPane defilement = new JScrollPane(tableRetard);
        defilement.setBorder(Theme.bordureFine());
        defilement.getViewport().setBackground(Theme.PLASTER);
        p.add(defilement, BorderLayout.CENTER);
        return p;
    }

    private void imprimer() {
        try {
            tableRetard.print(JTable.PrintMode.FIT_WIDTH,
                    new java.text.MessageFormat("Projets en retard"),
                    new java.text.MessageFormat("Page {0}"));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Impression impossible : " + e.getMessage());
        }
    }
}