package presentation;

import dao.EtatAvancement;
import dao.ProjetRecherche;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import service.EtatAvancementService;
import service.ProjetService;

public class PanelProjets extends JPanel {

    private final FrmPrincipal fenetre;
    private final ProjetService projetService = new ProjetService();
    private final EtatAvancementService etatService = new EtatAvancementService();

    private final JTextField txtRecherche = new JTextField(22);
    private final JButton btnRechercher = Theme.bouton("Rechercher");
    private final JButton btnActualiser = Theme.boutonContour("Actualiser");
    private final JButton btnTous = Theme.boutonContour("Tous");
    private final JButton btnTheorique = Theme.boutonContour("Théoriques");
    private final JButton btnExperimental = Theme.boutonContour("Expérimentaux");
    private final JComboBox<Object> comboEtat = new JComboBox<>();
    private final JLabel lblResume = new JLabel(" ");
    private final JTable tableProjets = new JTable();
    private final JButton btnAjouter = Theme.bouton("Ajouter");
    private final JButton btnModifier = Theme.boutonContour("Modifier");
    private final JButton btnSupprimer = Theme.boutonDanger("Supprimer");

    private String motCle = "";           // dernier mot recherché
    private String typeFiltre = null;     // null = tous les types
    private List<ProjetRecherche> projetsAffiches = new ArrayList<>();

    // Colore la priorité et l'échéance (ta version de FrmPrincipal)
    private final DefaultTableCellRenderer rendu = new DefaultTableCellRenderer() {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v,
                boolean sel, boolean foc, int r, int c) {
            super.getTableCellRendererComponent(t, v, sel, foc, r, c);
            ProjetRecherche p = projetsAffiches.get(t.convertRowIndexToModel(r));
            String colonne = t.getColumnName(c);
            setForeground(Theme.SOOT);
            setToolTipText(null);
            if ("Priorité".equals(colonne)) {
                setForeground(Theme.couleurPriorite(p.getPriorite()));
            } else if ("Échéance".equals(colonne)) {
                setToolTipText(p.getRythme());   // NOUVEAU : le rythme apparaît au survol
                if (p.estEnRetard() && !p.estTermine()) {
                    setForeground(Theme.BRIQUE);
                } else if (p.estProcheEcheance()) {
                    setForeground(Theme.OCRE);
                }
            }
            return this;
        }
    };

    public PanelProjets(FrmPrincipal fenetre) {
        this.fenetre = fenetre;
        setLayout(new BorderLayout(0, 10));
        setBackground(Theme.PLASTER);
        setBorder(new EmptyBorder(16, 22, 12, 22));

        // Ligne 1 : recherche
        txtRecherche.setFont(Theme.POLICE);
        txtRecherche.setToolTipText("Titre, chercheur ou encadreur");
        txtRecherche.setBorder(BorderFactory.createCompoundBorder(
                Theme.bordureFine(), new EmptyBorder(6, 10, 6, 10)));
        JPanel boutonsRecherche = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        boutonsRecherche.setOpaque(false);
        boutonsRecherche.add(btnRechercher);
        boutonsRecherche.add(btnActualiser);
        JPanel ligne1 = new JPanel(new BorderLayout(10, 0));
        ligne1.setOpaque(false);
        ligne1.add(Theme.etiquette("Recherche (titre, chercheur, encadreur)"), BorderLayout.WEST);
        ligne1.add(txtRecherche, BorderLayout.CENTER);
        ligne1.add(boutonsRecherche, BorderLayout.EAST);

        // Ligne 2 : boutons de type, état, résumé
        JLabel etiquetteEtat = Theme.etiquette("État");
        etiquetteEtat.setBorder(new EmptyBorder(0, 14, 0, 0));
        comboEtat.setFont(Theme.POLICE);
        JPanel filtres = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filtres.setOpaque(false);
        filtres.add(btnTous);
        filtres.add(btnTheorique);
        filtres.add(btnExperimental);
        filtres.add(etiquetteEtat);
        filtres.add(comboEtat);
        lblResume.setFont(Theme.POLICE);
        lblResume.setForeground(Theme.SOOT);
        JPanel ligne2 = new JPanel(new BorderLayout());
        ligne2.setOpaque(false);
        ligne2.add(filtres, BorderLayout.WEST);
        ligne2.add(lblResume, BorderLayout.EAST);

        JPanel haut = new JPanel(new GridLayout(2, 1, 0, 10));
        haut.setOpaque(false);
        haut.add(ligne1);
        haut.add(ligne2);
        add(haut, BorderLayout.NORTH);

        // Centre : le tableau
        Theme.styliserTable(tableProjets);
        JScrollPane defilement = new JScrollPane(tableProjets);
        defilement.setBorder(Theme.bordureFine());
        defilement.getViewport().setBackground(Theme.PLASTER);
        add(defilement, BorderLayout.CENTER);

        // Bas : actions sur les projets
        JPanel bas = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 4));
        bas.setOpaque(false);
        bas.add(btnAjouter);
        bas.add(btnModifier);
        bas.add(btnSupprimer);
        add(bas, BorderLayout.SOUTH);

        chargerEtats();
        marquerBoutonsType();

        btnRechercher.addActionListener(e -> rechercher());
        txtRecherche.addActionListener(e -> rechercher());   // touche Entrée
        btnActualiser.addActionListener(e -> {
            txtRecherche.setText("");
            motCle = "";
            appliquer();
        });
        btnTous.addActionListener(e -> choisirType(null));
        btnTheorique.addActionListener(e -> choisirType("Théorique"));
        btnExperimental.addActionListener(e -> choisirType("Expérimental"));
        comboEtat.addActionListener(e -> appliquer());
        btnAjouter.addActionListener(e -> new FrmProjet(this.fenetre, null).setVisible(true));
        btnModifier.addActionListener(e -> modifierSelection());
        btnSupprimer.addActionListener(e -> supprimerSelection());
        tableProjets.addMouseListener(new MouseAdapter() {      // NOUVEAU : double-clic = modifier
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tableProjets.getSelectedRow() >= 0) {
                    modifierSelection();
                }
            }
        });
    }

    // Appelée à chaque affichage de l'écran et après un ajout ou une modification
    public void actualiser() {
        appliquer();
    }

    private void chargerEtats() {
        comboEtat.addItem("Tous");
        try {
            for (EtatAvancement e : etatService.lister()) {
                comboEtat.addItem(e);
            }
        } catch (Exception ex) {
            erreur(ex);
        }
    }

    private void choisirType(String type) {
        typeFiltre = type;
        marquerBoutonsType();
        appliquer();
    }

    private void marquerBoutonsType() {
        Theme.marquerActif(btnTous, typeFiltre == null);
        Theme.marquerActif(btnTheorique, "Théorique".equals(typeFiltre));
        Theme.marquerActif(btnExperimental, "Expérimental".equals(typeFiltre));
    }

    private void rechercher() {
        motCle = txtRecherche.getText().trim();
        appliquer();
    }

    // Recherche, type et état s'appliquent ensemble, comme dans la maquette
    private void appliquer() {
        try {
            Integer idEtat = null;
            if (comboEtat.getSelectedIndex() > 0) {
                idEtat = ((EtatAvancement) comboEtat.getSelectedItem()).getIdEtat();
            }
            remplirTable(projetService.filtrer(motCle, typeFiltre, idEtat));
        } catch (Exception e) {
            erreur(e);
        }
    }

    private void remplirTable(List<ProjetRecherche> liste) {
        projetsAffiches = liste;
        String[] colonnes = {"Titre", "Type", "Chercheur", "Encadreur", "Priorité",
            "État", "Avancement", "Échéance"};
        DefaultTableModel modele = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int ligne, int colonne) {
                return false;
            }
        };
        int retard = 0;
        int proches = 0;
        for (ProjetRecherche p : liste) {
            modele.addRow(new Object[]{p.getTitre(), p.getType(), p.getChercheur(),
                p.getEncadreur(), p.getPriorite(), p.getEtat(), p.getAvancement(),
                p.getEcheanceTexte()});
            if (p.estEnRetard() && !p.estTermine()) {
                retard++;
            }
            if (p.estProcheEcheance()) {
                proches++;
            }
        }
        tableProjets.setModel(modele);
        for (int i = 0; i < colonnes.length; i++) {
            tableProjets.getColumnModel().getColumn(i).setCellRenderer(rendu);
        }
        tableProjets.getColumnModel().getColumn(6).setCellRenderer(new RenduAvancement());
        int[] largeurs = {190, 100, 130, 120, 80, 90, 150, 130};
        for (int i = 0; i < largeurs.length; i++) {
            tableProjets.getColumnModel().getColumn(i).setPreferredWidth(largeurs[i]);
        }
        lblResume.setText(liste.size() + " projet(s)   |   En retard : " + retard
                + "   |   Proches de l'échéance : " + proches);
    }

    // Renvoie le projet sélectionné, ou null avec un message
    private ProjetRecherche projetSelectionne() {
        int ligne = tableProjets.getSelectedRow();
        if (ligne < 0) {
            JOptionPane.showMessageDialog(this, "Sélectionne d'abord un projet.");
            return null;
        }
        return projetsAffiches.get(tableProjets.convertRowIndexToModel(ligne));
    }

    private void modifierSelection() {
        ProjetRecherche p = projetSelectionne();
        if (p == null) {
            return;
        }
        try {
            new FrmProjet(fenetre, projetService.trouverParId(p.getIdProjet())).setVisible(true);
        } catch (Exception e) {
            erreur(e);
        }
    }

    private void supprimerSelection() {
        ProjetRecherche p = projetSelectionne();
        if (p == null) {
            return;
        }
        int confirmation = JOptionPane.showConfirmDialog(this,
                "Supprimer le projet « " + p.getTitre() + " » ?",
                "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirmation == JOptionPane.YES_OPTION) {
            try {
                projetService.supprimer(p.getIdProjet());
                                fenetre.rafraichir();
            } catch (Exception e) {
                erreur(e);
            }
        }
    }

    private void erreur(Exception e) {
        JOptionPane.showMessageDialog(this, "Erreur : " + e.getMessage());
    }

    // Dessine la barre d'avancement dans la cellule (comme la maquette)
    private static class RenduAvancement extends JPanel implements TableCellRenderer {

        private int valeur;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v,
                boolean sel, boolean foc, int r, int c) {
            valeur = (v instanceof Number) ? ((Number) v).intValue() : 0;
            setBackground(sel ? Theme.MIST : Theme.PLASTER);
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int marge = 10;
            int largeurTexte = 46;
            int largeur = getWidth() - 2 * marge - largeurTexte;
            int hauteur = 8;
            int y = (getHeight() - hauteur) / 2;

            g2.setColor(Theme.TRAIT);
            g2.fillRoundRect(marge, y, largeur, hauteur, hauteur, hauteur);
            if (valeur > 0) {
                g2.setColor(Theme.MOSS);
                g2.fillRoundRect(marge, y, Math.max(hauteur, largeur * valeur / 100),
                        hauteur, hauteur, hauteur);
            }
            g2.setColor(Theme.SOOT);
            g2.setFont(Theme.POLICE);
            java.awt.FontMetrics fm = g2.getFontMetrics();
            int ty = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(valeur + " %", marge + largeur + 8, ty);
            g2.dispose();
        }
    }
}