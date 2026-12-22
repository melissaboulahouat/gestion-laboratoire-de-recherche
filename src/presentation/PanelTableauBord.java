package presentation;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import service.ProjetService;

public class PanelTableauBord extends JPanel {

    private final ProjetService projetService = new ProjetService();
    private final Map<String, JPanel> elements = new LinkedHashMap<>();
    private final Map<String, JLabel> compteurs = new LinkedHashMap<>();
    private String actif = "";   // rubrique actuellement affichée

    public PanelTableauBord(FrmPrincipal fenetre) {
        setLayout(new BorderLayout());
        setBackground(Theme.EUCALYPTUS);
        setPreferredSize(new Dimension(230, 0));

        JLabel titre = new JLabel("Tableau de bord");
        titre.setFont(new Font("Serif", Font.BOLD, 18));
        titre.setForeground(Theme.SOOT);
        titre.setBorder(new EmptyBorder(20, 20, 14, 20));

        JPanel liste = new JPanel();
        liste.setLayout(new BoxLayout(liste, BoxLayout.Y_AXIS));
        liste.setOpaque(false);
        liste.add(element("chercheurs", "Chercheurs", () -> fenetre.afficher("chercheurs")));
        liste.add(element("encadreurs", "Encadreurs", () -> fenetre.afficher("encadreurs")));
        liste.add(element("projets", "Projets", () -> fenetre.afficher("projets")));
        liste.add(element("etat", "État de sortie", () -> new FrmEtatSortie(fenetre).setVisible(true)));
        elements.get("etat").setToolTipText("Nombre de projets en retard");

        JPanel haut = new JPanel(new BorderLayout());
        haut.setOpaque(false);
        haut.add(titre, BorderLayout.NORTH);
        haut.add(liste, BorderLayout.CENTER);
        add(haut, BorderLayout.NORTH);

        JButton btnAccueil = Theme.boutonContour("Accueil");
        btnAccueil.addActionListener(e -> fenetre.afficher("accueil"));
        JPanel bas = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 16));
        bas.setOpaque(false);
        bas.add(btnAccueil);
        add(bas, BorderLayout.SOUTH);

        peindre();
    }

    // Une ligne du menu : le nom à gauche, le compteur à droite
    private JPanel element(String cle, String texte, Runnable action) {
        JLabel nom = new JLabel(texte);
        nom.setFont(Theme.POLICE_GRAS);
        nom.setForeground(Theme.SOOT);
        JLabel nombre = new JLabel("0");
        nombre.setFont(Theme.POLICE_GRAS);
        nombre.setForeground(Theme.SOOT);

        JPanel p = new JPanel(new BorderLayout());
        p.add(nom, BorderLayout.WEST);
        p.add(nombre, BorderLayout.EAST);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        p.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                action.run();
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                if (!cle.equals(actif)) {
                    p.setBackground(Theme.MIST);   // survol
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                peindre();
            }
        });
        elements.put(cle, p);
        compteurs.put(cle, nombre);
        return p;
    }

    // Indique la rubrique affichée (elle est mise en évidence)
    public void marquer(String ecran) {
        actif = ecran;
        peindre();
    }

    // Un seul endroit décide de l'apparence : rubrique active ou non
    private void peindre() {
        for (Map.Entry<String, JPanel> e : elements.entrySet()) {
            boolean estActif = e.getKey().equals(actif);
            JPanel p = e.getValue();
            p.setBackground(estActif ? Theme.PLASTER : Theme.EUCALYPTUS);
            p.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 5, 0, 0,
                            estActif ? Theme.MOSS : Theme.EUCALYPTUS),
                    new EmptyBorder(13, 15, 13, 16)));
        }
    }

    // Met à jour les compteurs depuis la base
    public void actualiser() {
        try {
            compteurs.get("chercheurs").setText(String.valueOf(projetService.compterParChercheur().size()));
            compteurs.get("encadreurs").setText(String.valueOf(projetService.compterParEncadreur().size()));
            compteurs.get("projets").setText(String.valueOf(projetService.lister().size()));
            compteurs.get("etat").setText(String.valueOf(projetService.listerEnRetard().size()));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erreur : " + e.getMessage());
        }
    }
}