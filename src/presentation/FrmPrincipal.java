package presentation;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import service.ProjetService;

public class FrmPrincipal extends JFrame {

    private static final String TITRE_APPLICATION = "Laboratoire Universitaire";
    private static final Color SOUS_TITRE = new Color(0xD5DDD7);

    private final ProjetService projetService = new ProjetService();

    private final CardLayout cartes = new CardLayout();
    private final JPanel zoneEcrans = new JPanel(cartes);
    private final JLabel lblLogo = new JLabel();
    private final JLabel lblTitre = new JLabel();
    private final JLabel lblSousTitre = new JLabel();

    private final PanelAccueil accueil;
    private final PanelTableauBord menu;       // le tableau de bord, à gauche
    private final PanelProjets projets;
    private final PanelListeGroupee chercheurs;
    private final PanelListeGroupee encadreurs;

    public FrmPrincipal() {
        setTitle(TITRE_APPLICATION);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1260, 690);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Theme.PLASTER);
        setLayout(new BorderLayout());

        // ----- Bandeau du haut (commun à tous les écrans) -----
        ImageIcon logo = Theme.chargerLogo(64);
        if (logo != null) {
            setIconImage(logo.getImage());
            lblLogo.setIcon(logo);
        }

        lblTitre.setFont(Theme.TITRE);
        lblTitre.setForeground(Theme.PLASTER);
        lblTitre.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblSousTitre.setFont(Theme.POLICE);
        lblSousTitre.setForeground(SOUS_TITRE);
        lblSousTitre.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel textes = new JPanel();
        textes.setLayout(new BoxLayout(textes, BoxLayout.Y_AXIS));
        textes.setOpaque(false);
        textes.add(Box.createVerticalGlue());
        textes.add(lblTitre);
        textes.add(lblSousTitre);
        textes.add(Box.createVerticalGlue());

        JPanel bandeau = new JPanel(new BorderLayout(16, 0));
        bandeau.setBackground(Theme.MOSS);
        bandeau.setBorder(new EmptyBorder(10, 22, 10, 22));
        bandeau.setPreferredSize(new Dimension(0, 84));
        bandeau.add(lblLogo, BorderLayout.WEST);
        bandeau.add(textes, BorderLayout.CENTER);

        // ----- Les écrans -----
        accueil = new PanelAccueil(() -> afficher("projets"));
        menu = new PanelTableauBord(this);
        projets = new PanelProjets(this);
        chercheurs = new PanelListeGroupee("Nom", "Projets",
                () -> projetService.compterParChercheur());
        encadreurs = new PanelListeGroupee("Nom", "Projets encadrés",
                () -> projetService.compterParEncadreur());

        zoneEcrans.setBackground(Theme.PLASTER);
        zoneEcrans.add(accueil, "accueil");
        zoneEcrans.add(projets, "projets");
        zoneEcrans.add(chercheurs, "chercheurs");
        zoneEcrans.add(encadreurs, "encadreurs");

        // Le menu à gauche, l'écran courant au centre
        JPanel corps = new JPanel(new BorderLayout());
        corps.add(menu, BorderLayout.WEST);
        corps.add(zoneEcrans, BorderLayout.CENTER);

        add(bandeau, BorderLayout.NORTH);
        add(corps, BorderLayout.CENTER);

        afficher("accueil");
    }

    // Change d'écran : bandeau, menu, données, puis on montre la carte
    public void afficher(String ecran) {
        menu.setVisible(!"accueil".equals(ecran));   // pas de menu sur l'accueil
        switch (ecran) {
            case "accueil":
                changerEntete(TITRE_APPLICATION, "Gestion des projets de recherche");
                accueil.actualiser();
                break;
            case "projets":
                changerEntete("Projets", "Théoriques et expérimentaux");
                projets.actualiser();
                break;
            case "chercheurs":
                changerEntete("Chercheurs", "Ajoutés avec leurs projets");
                chercheurs.actualiser();
                break;
            case "encadreurs":
                changerEntete("Encadreurs", "Professeurs et docteurs");
                encadreurs.actualiser();
                break;
            default:
                break;
        }
        menu.marquer(ecran);
        menu.actualiser();
        cartes.show(zoneEcrans, ecran);
    }

    private void changerEntete(String titre, String sousTitre) {
        lblTitre.setText(titre);
        lblSousTitre.setText(sousTitre);
    }

    // Appelée après un ajout, une modification ou une suppression
    public void rafraichir() {
        projets.actualiser();
        menu.actualiser();
    }

    public static void main(String[] args) {
        Theme.appliquerLookAndFeel();
        SwingUtilities.invokeLater(() -> new FrmPrincipal().setVisible(true));
    }
}