package presentation;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Image;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;

public class Theme {
    public static final Color EUCALYPTUS = new Color(0x98AA9D);
    public static final Color MIST = new Color(0xB3C9D6);
    public static final Color PLASTER = new Color(0xF2EFE2);
    public static final Color SOOT = new Color(0x2D3536);
    public static final Color MOSS = new Color(0x697C70);
        public static final Color CARTE = new Color(0xFBF9F2);   // NOUVEAU : fond des cartes
            public static final Color TRAIT = new Color(0xD9DFD9);   // NOUVEAU : traits fins, fond de barre

    // NOUVEAU : deux couleurs pour les signaux (retard et alerte), à garder discrètes
    public static final Color BRIQUE = new Color(0xA33B3B);
    public static final Color OCRE = new Color(0xB07D2B);

    public static final Font POLICE = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font POLICE_GRAS = new Font("SansSerif", Font.BOLD, 14);
    public static final Font TITRE = new Font("Serif", Font.BOLD, 26);

    // Look and feel qui respecte les couleurs qu'on définit
    public static void appliquerLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            // on garde le style par défaut
        }
    }

    // Bouton principal : plein, vert mousse
    public static JButton bouton(String texte) {
        JButton b = new JButton(texte);
        b.setBackground(MOSS);
        b.setForeground(PLASTER);
        b.setFont(POLICE_GRAS);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(9, 20, 9, 20));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // NOUVEAU : bouton secondaire, seulement un contour
    public static JButton boutonContour(String texte) {
        return contour(texte, MOSS);
    }

    // NOUVEAU : bouton de suppression, contour brique pour signaler le danger
    public static JButton boutonDanger(String texte) {
        return contour(texte, BRIQUE);
    }

    private static JButton contour(String texte, Color couleur) {
        JButton b = new JButton(texte);
        b.setBackground(PLASTER);
        b.setForeground(couleur);
        b.setFont(POLICE_GRAS);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(couleur, 2),
                new EmptyBorder(7, 18, 7, 18)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JLabel etiquette(String texte) {
        JLabel l = new JLabel(texte);
        l.setFont(POLICE_GRAS);
        l.setForeground(SOOT);
        return l;
    }

    // Ancienne version, conservée pour FrmProjet et FrmEtatSortie
    public static JPanel bandeau(String titre, String sousTitre) {
        return bandeau(titre, new JLabel(sousTitre), null, null);
    }

    // NOUVEAU : bandeau avec logo à gauche et composant optionnel à droite
    // Le sous-titre est un JLabel qu'on garde pour pouvoir changer son texte
    public static JPanel bandeau(String titre, JLabel sousTitre, Icon logo, JComponent droite) {
        JPanel p = new JPanel(new BorderLayout(16, 0));
        p.setBackground(MOSS);
        p.setBorder(new EmptyBorder(14, 26, 14, 26));

        if (logo != null) {
            p.add(new JLabel(logo), BorderLayout.WEST);
        }

        JLabel t = new JLabel(titre);
        t.setFont(TITRE);
        t.setForeground(PLASTER);

        sousTitre.setFont(POLICE);
        sousTitre.setForeground(MIST);

        JPanel textes = new JPanel(new BorderLayout());
        textes.setOpaque(false);
        textes.add(t, BorderLayout.NORTH);
        textes.add(sousTitre, BorderLayout.SOUTH);
        p.add(textes, BorderLayout.CENTER);

        if (droite != null) {
            p.add(droite, BorderLayout.EAST);
        }
        return p;
    }

    public static Border bordureFine() {
        return BorderFactory.createLineBorder(EUCALYPTUS);
    }

    // NOUVEAU : couleur du texte selon la priorité
    public static Color couleurPriorite(String priorite) {
        if ("Haute".equals(priorite)) {
            return BRIQUE;
        }
        if ("Basse".equals(priorite)) {
            return MOSS;
        }
        return SOOT;
    }

    // NOUVEAU : charge /images/logo.png et le réduit ; renvoie null si le fichier n'existe pas
    public static ImageIcon chargerLogo(int taille) {
        java.net.URL url = Theme.class.getResource("/images/logo.png");
        if (url == null) {
            return null;
        }
        Image reduit = new ImageIcon(url).getImage()
                .getScaledInstance(taille, taille, Image.SCALE_SMOOTH);
        return new ImageIcon(reduit);
    }
        // NOUVEAU : carte cliquable avec un grand chiffre (écran « Tableau de bord »)
    public static JPanel carte(String valeur, String libelle, Runnable action) {
        JPanel c = new JPanel(new BorderLayout(0, 4));
        c.setBackground(CARTE);
        c.setBorder(bordureCarte(EUCALYPTUS));
        c.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel nombre = new JLabel(valeur, JLabel.CENTER);
        nombre.setFont(new Font("Serif", Font.BOLD, 38));
        nombre.setForeground(MOSS);
        JLabel texte = new JLabel(libelle, JLabel.CENTER);
        texte.setFont(POLICE_GRAS);
        texte.setForeground(SOOT);
        c.add(nombre, BorderLayout.CENTER);
        c.add(texte, BorderLayout.SOUTH);

        c.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                action.run();
            }

            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                c.setBorder(bordureCarte(MOSS));       // le contour s'assombrit au survol
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                c.setBorder(bordureCarte(EUCALYPTUS));
            }
        });
        return c;
    }

    private static Border bordureCarte(Color couleur) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(couleur, 2),
                new EmptyBorder(18, 18, 18, 18));
    }

    // NOUVEAU : allume ou éteint un bouton de filtre (Tous, Théoriques, Expérimentaux)
    public static void marquerActif(JButton b, boolean actif) {
        b.setBackground(actif ? MOSS : PLASTER);
        b.setForeground(actif ? PLASTER : MOSS);
    }
        // NOUVEAU : style commun à tous les tableaux
    public static void styliserTable(javax.swing.JTable t) {
        t.setFont(POLICE);
        t.setForeground(SOOT);
        t.setBackground(PLASTER);
        t.setRowHeight(32);
        t.setGridColor(TRAIT);
        t.setShowVerticalLines(false);
        t.setSelectionBackground(MIST);
        t.setSelectionForeground(SOOT);
        t.getTableHeader().setBackground(MOSS);
        t.getTableHeader().setForeground(PLASTER);
        t.getTableHeader().setFont(POLICE_GRAS);
        t.getTableHeader().setPreferredSize(new java.awt.Dimension(0, 36));
        t.getTableHeader().setReorderingAllowed(false);
        t.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
    }
}